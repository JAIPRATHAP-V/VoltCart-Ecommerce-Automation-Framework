package com.shop.tests;

import com.shop.pages.*;
import com.shop.utilities.CsvReader;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class CheckoutTest extends BaseTest {
    private CheckoutPage toCheckout() {
        open("/login");
        new LoginPage(driver).login("demo@shop.test", "Demo@123");
        open("/product?id=3");
        new ProductPage(driver).addToCart();
        new CartPage(driver).checkout();
        return new CheckoutPage(driver);
    }

    @DataProvider
    public Object[][] invalid() { return CsvReader.read("checkout_invalid.csv"); }

    @Test(dataProvider = "invalid", description = "TC_CHK_01-05 Mandatory fields and address validation")
    public void invalidAddress(String id, String name, String address, String city, String pin, String expected) {
        CheckoutPage page = toCheckout();
        page.placeOrder(name, address, city, pin);
        assertEquals(page.error(), expected, id);
        assertEquals(page.heading(), "Checkout", id);
    }

    @Test(description = "TC_CHK_06 Order summary and confirmation")
    public void placeOrder() {
        CheckoutPage page = toCheckout();
        assertEquals(page.text("total"), "1299");
        page.placeOrder("Asha", "12 Beach Road", "Chennai", "600001");
        assertTrue(page.text("order-id").matches("ORD-\\d+"));
    }

    @Test(description = "TC_CHK_07 Guest is redirected to login")
    public void guestCannotCheckout() {
        open("/checkout");
        assertEquals(new LoginPage(driver).heading(), "Login");
    }
}
