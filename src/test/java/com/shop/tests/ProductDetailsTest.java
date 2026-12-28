package com.shop.tests;

import com.shop.pages.*;
import com.shop.utilities.CsvReader;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class ProductDetailsTest extends BaseTest {
    @Test(description = "TC_PRD_01 Name, price, description and availability")
    public void detailsOfAvailableProduct() {
        open("/product?id=1");
        ProductPage page = new ProductPage(driver);
        assertEquals(page.text("name"), "Wireless Mouse");
        assertEquals(page.text("price"), "599");
        assertEquals(page.text("description"), "2.4 GHz optical mouse");
        assertEquals(page.text("availability"), "In stock");
        assertTrue(page.canAdd());
    }

    @Test(description = "TC_PRD_02 Out of stock product cannot be added")
    public void outOfStockProduct() {
        open("/product?id=4");
        ProductPage page = new ProductPage(driver);
        assertEquals(page.text("availability"), "Out of stock");
        assertFalse(page.canAdd());
    }
}
