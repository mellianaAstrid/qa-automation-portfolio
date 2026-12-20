@mobile
Feature: Android smoke test with Appium
  Runs only locally against an emulator with an Appium server (excluded from CI).

  Scenario: Settings app launches
    When the Android Settings app is launched
    Then the foreground app is "com.android.settings"
