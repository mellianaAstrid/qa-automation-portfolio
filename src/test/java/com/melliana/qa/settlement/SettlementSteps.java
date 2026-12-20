package com.melliana.qa.settlement;

import static org.assertj.core.api.Assertions.assertThat;

import com.melliana.qa.settlement.ReconciliationService.Report;
import com.melliana.qa.settlement.ReconciliationService.Trx;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SettlementSteps {

  private String bucket;
  private List<Trx> source;
  private List<Trx> app;
  private Report report;

  private static List<Trx> toTrx(List<Map<String, String>> rows) {
    return rows.stream()
        .map(r -> new Trx(r.get("trx_id"), new BigDecimal(r.get("amount")), r.get("bucket")))
        .collect(Collectors.toList());
  }

  @When("a trade on {string} settles on {string}")
  public void tradeSettles(String trade, String settle) {
    bucket = SettlementBucketService.bucketFor(LocalDate.parse(trade), LocalDate.parse(settle));
  }

  @Then("the settlement bucket is {string}")
  public void bucketIs(String expected) {
    assertThat(bucket).isEqualTo(expected);
  }

  @Given("the source system holds these transactions:")
  public void sourceHolds(List<Map<String, String>> rows) {
    source = toTrx(rows);
  }

  @Given("the app shows these transactions:")
  public void appShows(List<Map<String, String>> rows) {
    app = toTrx(rows);
  }

  @When("I reconcile the two datasets")
  public void reconcile() {
    report = ReconciliationService.reconcile(source, app);
  }

  @Then("the reconciliation is clean")
  public void clean() {
    assertThat(report.clean()).isTrue();
  }

  @Then("the totals match")
  public void totalsMatch() {
    assertThat(report.totalsMatch()).isTrue();
  }

  @Then("the bucket mismatches are {string}")
  public void bucketMismatches(String ids) {
    assertThat(report.bucketMismatches()).containsExactly(ids.split(","));
  }

  @Then("there are no amount mismatches")
  public void noAmountMismatches() {
    assertThat(report.amountMismatches()).isEmpty();
  }
}
