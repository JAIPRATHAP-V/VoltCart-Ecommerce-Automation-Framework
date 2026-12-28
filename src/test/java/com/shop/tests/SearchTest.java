package com.shop.tests;

import com.shop.pages.*;
import com.shop.utilities.CsvReader;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class SearchTest extends BaseTest {
    @DataProvider
    public Object[][] terms() { return CsvReader.read("search.csv"); }

    @Test(dataProvider = "terms", description = "TC_SRH_01-03 Search results")
    public void search(String id, String term, String expected) {
        open("/products");
        ProductsPage page = new ProductsPage(driver);
        page.search(term);
        if (expected.isEmpty()) {
            assertTrue(page.resultNames().isEmpty(), id);
            assertEquals(page.text("no-results"), "No products found", id);
        } else {
            assertEquals(page.resultNames(), java.util.List.of(expected), id);
        }
    }
}
