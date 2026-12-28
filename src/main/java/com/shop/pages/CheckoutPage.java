package com.shop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutPage extends BasePage {
    public CheckoutPage(WebDriver driver) { super(driver); }

    public void placeOrder(String name, String address, String city, String pincode) {
    type(By.id("fullName"), name);
    type(By.id("address"), address);
    type(By.id("city"), city);
    type(By.id("pincode"), pincode);
    visible(By.id("place-order")).click();
}
}
