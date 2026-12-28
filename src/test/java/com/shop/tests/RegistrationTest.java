package com.shop.tests;

import com.shop.pages.*;
import com.shop.utilities.CsvReader;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class RegistrationTest extends BaseTest {
    @Test(description = "TC_REG_01 Valid registration, then login with the new account")
    public void validRegistration() {
        open("/register");
        String email = "user" + System.nanoTime() + "@shop.test";
        new RegisterPage(driver).register("Asha", email, "Passw0rd!");
        assertTrue(new RegisterPage(driver).text("success").contains("Registration successful"));
        new LoginPage(driver).login(email, "Passw0rd!");
        assertEquals(new LoginPage(driver).text("user"), email);
    }

    @DataProvider
    public Object[][] invalid() { return CsvReader.read("registration_invalid.csv"); }

    @Test(dataProvider = "invalid", description = "TC_REG_02-07 Invalid, duplicate and mandatory field checks")
    public void invalidRegistration(String id, String name, String email, String password, String expected) {
        open("/register");
        RegisterPage page = new RegisterPage(driver);
        page.register(name, email, password);
        assertEquals(page.error(), expected, id);
    }
}
