package com.shop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {
    public CartPage(WebDriver driver) { super(driver); }

    public void update(int id, String quantity) {
        type(By.id("qty-" + id), quantity);
        clickAndLoad(By.id("update-" + id));
    }
    public void remove(int id) { clickAndLoad(By.id("remove-" + id)); }
    public int total() { return Integer.parseInt(text("total")); }
    public int itemCount() { return driver.findElements(By.xpath("//tr[@class='item']")).size(); }
    public void checkout() { clickAndLoad(By.id("checkout")); }
}
