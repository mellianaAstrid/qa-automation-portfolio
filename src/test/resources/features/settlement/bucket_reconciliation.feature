@settlement
Feature: Settlement bucket allocation and reconciliation
  Transactions must land in the correct T+N bucket and amounts must reconcile
  between the source system and the application.

  Scenario Outline: Settlement bucket is derived from business days
    When a trade on "<trade_date>" settles on "<settlement_date>"
    Then the settlement bucket is "<bucket>"

    Examples:
      | trade_date | settlement_date | bucket |
      | 2025-03-03 | 2025-03-03      | T0     |
      | 2025-03-03 | 2025-03-04      | T1     |
      | 2025-03-03 | 2025-03-05      | T2     |
      | 2025-03-03 | 2025-03-06      | T3     |
      | 2025-03-07 | 2025-03-10      | T1     |

  Scenario: Source and app data reconcile cleanly
    Given the source system holds these transactions:
      | trx_id  | amount  | bucket |
      | TRX-001 | 1000000 | T0     |
      | TRX-002 | 2500000 | T1     |
    And the app shows these transactions:
      | trx_id  | amount  | bucket |
      | TRX-001 | 1000000 | T0     |
      | TRX-002 | 2500000 | T1     |
    When I reconcile the two datasets
    Then the reconciliation is clean
    And the totals match

  Scenario: Right amount but wrong bucket is detected
    Given the source system holds these transactions:
      | trx_id  | amount  | bucket |
      | TRX-001 | 1000000 | T0     |
      | TRX-002 | 2500000 | T1     |
    And the app shows these transactions:
      | trx_id  | amount  | bucket |
      | TRX-001 | 1000000 | T1     |
      | TRX-002 | 2500000 | T1     |
    When I reconcile the two datasets
    Then the totals match
    And the bucket mismatches are "TRX-001"
    And there are no amount mismatches
