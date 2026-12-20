@api
Feature: Booking API lifecycle
  As a QA engineer I verify the create, read, update, delete lifecycle
  and the access control of a public demo REST API (restful-booker).

  Background:
    Given I am authenticated as admin

  Scenario: Create and read back a booking
    When I create a booking for "Melliana" "Astrid" with total price 150
    Then the response status is 200
    And fetching the booking returns "Melliana" "Astrid" with total price 150

  Scenario: Update total price of an existing booking
    Given I create a booking for "Melliana" "Astrid" with total price 150
    When I update the total price to 275
    Then the response status is 200
    And fetching the booking returns "Melliana" "Astrid" with total price 275

  Scenario: Delete a booking
    Given I create a booking for "Melliana" "Astrid" with total price 150
    When I delete the booking
    Then the response status is 201
    And fetching the booking returns status 404

  Scenario: Delete without a token is rejected
    Given I create a booking for "Melliana" "Astrid" with total price 150
    When I delete the booking without a token
    Then the response status is 403
