package com.melliana.qa.api;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.HashMap;
import java.util.Map;

public class BookingSteps {

  private static final String BASE =
      System.getProperty("api.baseUrl", "https://restful-booker.herokuapp.com");

  private String token;
  private int bookingId;
  private Response response;
  private Map<String, Object> payload;

  private RequestSpecification request() {
    return given().baseUri(BASE).contentType(ContentType.JSON).accept(ContentType.JSON);
  }

  private Map<String, Object> bookingBody(String first, String last, int price) {
    Map<String, Object> dates = new HashMap<>();
    dates.put("checkin", "2026-01-10");
    dates.put("checkout", "2026-01-12");
    Map<String, Object> body = new HashMap<>();
    body.put("firstname", first);
    body.put("lastname", last);
    body.put("totalprice", price);
    body.put("depositpaid", true);
    body.put("bookingdates", dates);
    body.put("additionalneeds", "Breakfast");
    return body;
  }

  @Given("I am authenticated as admin")
  public void authenticate() {
    Map<String, String> creds = Map.of("username", "admin", "password", "password123");
    token = request().body(creds).post("/auth").then().statusCode(200).extract().path("token");
    assertThat(token).isNotBlank();
  }

  @Given("I create a booking for {string} {string} with total price {int}")
  @When("I create a booking for {string} {string} with total price {int}")
  public void createBooking(String first, String last, int price) {
    payload = bookingBody(first, last, price);
    response = request().body(payload).post("/booking");
    if (response.statusCode() == 200) {
      bookingId = response.path("bookingid");
    }
  }

  @When("I update the total price to {int}")
  public void updatePrice(int price) {
    payload.put("totalprice", price);
    response = request().cookie("token", token).body(payload).put("/booking/" + bookingId);
  }

  @When("I delete the booking")
  public void deleteBooking() {
    response = request().cookie("token", token).delete("/booking/" + bookingId);
  }

  @When("I delete the booking without a token")
  public void deleteWithoutToken() {
    response = request().delete("/booking/" + bookingId);
  }

  @Then("the response status is {int}")
  public void statusIs(int expected) {
    assertThat(response.statusCode()).isEqualTo(expected);
  }

  @Then("fetching the booking returns {string} {string} with total price {int}")
  public void fetchMatches(String first, String last, int price) {
    Response get = request().get("/booking/" + bookingId);
    assertThat(get.statusCode()).isEqualTo(200);
    assertThat(get.<String>path("firstname")).isEqualTo(first);
    assertThat(get.<String>path("lastname")).isEqualTo(last);
    assertThat(get.<Integer>path("totalprice")).isEqualTo(price);
  }

  @Then("fetching the booking returns status {int}")
  public void fetchStatus(int expected) {
    assertThat(request().get("/booking/" + bookingId).statusCode()).isEqualTo(expected);
  }
}
