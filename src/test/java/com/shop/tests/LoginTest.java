package com.shop.tests;

import com.shop.pages.*;
import com.shop.utilities.CsvReader;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class LoginTest extends BaseTest {
    @Test(description = "TC_LOG_01 Valid login")
    public void validLogin() {
        open("/login");
        LoginPage page = new LoginPage(driver);
        page.login("demo@shop.test", "Demo@123");
        assertEquals(page.text("user"), "demo@shop.test");
    }

    @DataProvider
    public Object[][] invalid() { return CsvReader.read("login_invalid.csv"); }

    @Test(dataProvider = "invalid", description = "TC_LOG_02-05 Invalid and empty credentials")
    public void invalidLogin(String id, String email, String password, String expected) {
        open("/login");
        LoginPage page = new LoginPage(driver);
        page.login(email, password);
        assertEquals(page.error(), expected, id);
        assertFalse(page.has("logout"), id);
    }

    @Test(description = "TC_LOG_06 Logout ends the session")
    public void logout() {
        open("/login");
        LoginPage page = new LoginPage(driver);
        page.login("demo@shop.test", "Demo@123");
        page.logout();
        assertEquals(page.heading(), "Login");
        open("/checkout");
        assertEquals(page.heading(), "Login");
    }
}
