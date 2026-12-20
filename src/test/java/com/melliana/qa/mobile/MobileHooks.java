package com.melliana.qa.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import java.net.MalformedURLException;
import java.net.URL;

public class MobileHooks {

  @Before("@mobile")
  public void startDriver() throws MalformedURLException {
    UiAutomator2Options options = new UiAutomator2Options()
        .setAppPackage("com.android.settings")
        .setAppActivity("com.android.settings.Settings")
        .setNoReset(true);
    String url = System.getProperty("appium.url", "http://127.0.0.1:4723");
    DriverManager.set(new AndroidDriver(new URL(url), options));
  }

  @After("@mobile")
  public void stopDriver() {
    DriverManager.quit();
  }
}
