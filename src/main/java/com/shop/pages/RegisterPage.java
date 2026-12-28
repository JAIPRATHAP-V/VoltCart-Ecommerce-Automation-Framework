package com.shop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {
    public RegisterPage(WebDriver driver) { super(driver); }

    public void register(String name, String email, String password) {
        type(By.id("name"), name);
        type(By.id("email"), email);
        type(By.id("password"), password);
        clickAndLoad(By.id("register-button"));
    }
}
