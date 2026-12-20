package com.melliana.qa.mobile;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class MobileSteps {

  @When("the Android Settings app is launched")
  public void settingsLaunched() {
    assertThat(DriverManager.get()).isNotNull();
  }

  @Then("the foreground app is {string}")
  public void foregroundApp(String expectedPackage) {
    assertThat(DriverManager.get().getCurrentPackage()).isEqualTo(expectedPackage);
  }
}
