package com.shop.tests;

import com.shop.pages.*;
import com.shop.utilities.CsvReader;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class CartTest extends BaseTest {
    private CartPage add(int... ids) {
        for (int id : ids) {
            open("/product?id=" + id);
            new ProductPage(driver).addToCart();
        }
        return new CartPage(driver);
    }

    @Test(description = "TC_CRT_01 Add products and verify total")
    public void addProducts() {
        CartPage cart = add(1, 2);
        assertEquals(cart.itemCount(), 2);
        assertEquals(cart.total(), 599 + 2499);
    }

    @Test(description = "TC_CRT_02 Update quantity recalculates total")
    public void updateQuantity() {
        CartPage cart = add(1);
        cart.update(1, "3");
        assertEquals(cart.total(), 1797);
    }

    @Test(description = "TC_CRT_03 Remove product")
    public void removeProduct() {
        CartPage cart = add(1);
        cart.remove(1);
        assertEquals(cart.text("empty-cart"), "Your cart is empty");
    }

    @DataProvider
    public Object[][] badQuantities() {
        return new Object[][] {{"0", "Quantity must be a whole number of at least 1"},
                {"-2", "Quantity must be a whole number of at least 1"}, {"999", "Only 25 in stock"}};
    }

    @Test(dataProvider = "badQuantities", description = "TC_CRT_04-06 Invalid quantity leaves total unchanged")
    public void invalidQuantity(String quantity, String expected) {
        CartPage cart = add(1);
        cart.update(1, quantity);
        assertEquals(cart.error(), expected);
        assertEquals(cart.total(), 599);
    }
}
