package com.melliana.qa.settlement;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** Maps trade date and settlement date to a T+N bucket (business days, weekends skipped). */
public final class SettlementBucketService {

  private SettlementBucketService() {}

  public static String bucketFor(LocalDate tradeDate, LocalDate settlementDate) {
    if (settlementDate.isBefore(tradeDate)) {
      throw new IllegalArgumentException("Settlement date is before trade date");
    }
    int businessDays = 0;
    LocalDate cursor = tradeDate;
    while (cursor.isBefore(settlementDate)) {
      cursor = cursor.plusDays(1);
      if (cursor.getDayOfWeek() != DayOfWeek.SATURDAY && cursor.getDayOfWeek() != DayOfWeek.SUNDAY) {
        businessDays++;
      }
    }
    return "T" + businessDays;
  }
}
