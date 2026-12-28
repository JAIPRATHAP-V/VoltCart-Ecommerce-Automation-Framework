package com.shop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductPage extends BasePage {
    public ProductPage(WebDriver driver) { super(driver); }

    public void addToCart() { clickAndLoad(By.id("add-to-cart")); }
    public boolean canAdd() { return visible(By.id("add-to-cart")).isEnabled(); }
}
