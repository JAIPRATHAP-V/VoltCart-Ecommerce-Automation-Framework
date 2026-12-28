package com.shop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductsPage extends BasePage {
    public ProductsPage(WebDriver driver) { super(driver); }

    public void search(String term) {
        type(By.id("search"), term);
        clickAndLoad(By.id("search-button"));
    }
    public java.util.List<String> resultNames() {
        return driver.findElements(By.cssSelector("#results li.product a")).stream()
                .map(e -> e.getText()).collect(java.util.stream.Collectors.toList());
    }
}
