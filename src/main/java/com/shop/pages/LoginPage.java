package com.shop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    public LoginPage(WebDriver driver) { super(driver); }

    public void login(String email, String password) {
        type(By.id("email"), email);
        type(By.id("password"), password);
        clickAndLoad(By.id("login-button"));
    }
    public void logout() { clickAndLoad(By.id("logout")); }
}
