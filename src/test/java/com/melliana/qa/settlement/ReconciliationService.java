package com.melliana.qa.settlement;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Compares a source-of-truth dataset against what the app shows, per transaction id. */
public final class ReconciliationService {

  public record Trx(String id, BigDecimal amount, String bucket) {}

  public record Report(List<String> missing, List<String> amountMismatches,
                       List<String> bucketMismatches, boolean totalsMatch) {
    public boolean clean() {
      return missing.isEmpty() && amountMismatches.isEmpty() && bucketMismatches.isEmpty();
    }
  }

  private ReconciliationService() {}

  public static Report reconcile(List<Trx> source, List<Trx> app) {
    Map<String, Trx> appById = app.stream().collect(Collectors.toMap(Trx::id, Function.identity()));
    List<String> missing = new ArrayList<>();
    List<String> amountMismatches = new ArrayList<>();
    List<String> bucketMismatches = new ArrayList<>();

    for (Trx s : source) {
      Trx a = appById.get(s.id());
      if (a == null) {
        missing.add(s.id());
        continue;
      }
      if (s.amount().compareTo(a.amount()) != 0) {
        amountMismatches.add(s.id());
      }
      if (!s.bucket().equals(a.bucket())) {
        bucketMismatches.add(s.id());
      }
    }
    BigDecimal sourceTotal = source.stream().map(Trx::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    BigDecimal appTotal = app.stream().map(Trx::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    return new Report(missing, amountMismatches, bucketMismatches, sourceTotal.compareTo(appTotal) == 0);
  }
}
