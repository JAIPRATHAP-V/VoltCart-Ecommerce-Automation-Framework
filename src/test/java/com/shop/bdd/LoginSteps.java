package com.shop.bdd;

import com.shop.app.DemoShop;
import com.shop.pages.LoginPage;
import com.shop.utilities.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.*;
import java.io.IOException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import static org.testng.Assert.assertEquals;

public class LoginSteps {
    private DemoShop shop;
    private WebDriver driver;
    private String url;

    @Before
    public void setUp() throws IOException {
        shop = new DemoShop();
        url = "http://127.0.0.1:" + shop.start(0);
        driver = DriverFactory.create();
    }

    @After
    public void tearDown(Scenario s) {
        if (driver != null) {
            if (s.isFailed()) s.attach(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES), "image/png", "failure");
            driver.quit();
        }
        if (shop != null) shop.stop();
    }

    @Given("the user is on the login page")
    public void onLoginPage() { driver.get(url + "/login"); }

    @When("the user logs in with {string} and {string}")
    public void logIn(String email, String password) { new LoginPage(driver).login(email, password); }

    @Then("the signed in user is {string}")
    public void signedIn(String email) { assertEquals(new LoginPage(driver).text("user"), email); }

    @Then("the login error is {string}")
    public void loginError(String message) { assertEquals(new LoginPage(driver).error(), message); }
}
