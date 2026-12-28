package com.shop.tests;

import com.shop.utilities.Config;
import java.sql.*;
import org.testng.SkipException;
import org.testng.annotations.*;
import static org.testng.Assert.*;

/** Runs against the schema in sql/. Skipped unless -Ddb.url is given. */
public class DatabaseTest {
    private Connection db;

    @BeforeClass(alwaysRun = true)
    public void connect() throws SQLException {
        String url = Config.get("db.url", "");
        if (url.isEmpty()) throw new SkipException("db.url not set");
        db = DriverManager.getConnection(url, Config.get("db.user", "root"), Config.get("db.password", ""));
    }

    @AfterClass(alwaysRun = true)
    public void close() throws SQLException { if (db != null) db.close(); }

    private int count(String sql) throws SQLException {
        try (Statement s = db.createStatement(); ResultSet r = s.executeQuery(sql)) {
            r.next();
            return r.getInt(1);
        }
    }

    @Test(description = "TC_DB_01 Seed products exist")
    public void seedData() throws SQLException { assertEquals(count("SELECT COUNT(*) FROM products"), 4); }

    @Test(description = "TC_DB_02 Order totals match their items")
    public void orderTotals() throws SQLException {
        assertEquals(count("SELECT COUNT(*) FROM orders o WHERE o.total <> (SELECT COALESCE(SUM(quantity*unit_price),0) FROM order_items i WHERE i.order_id=o.id)"), 0);
    }

    @Test(description = "TC_DB_03 Duplicate email is rejected", expectedExceptions = SQLIntegrityConstraintViolationException.class)
    public void uniqueEmail() throws SQLException {
        try (Statement s = db.createStatement()) {
            s.executeUpdate("INSERT INTO users(name,email,password_hash) VALUES('X','demo@shop.test','x')");
        }
    }

    @Test(description = "TC_DB_04 Negative stock is rejected", expectedExceptions = SQLException.class)
    public void noNegativeStock() throws SQLException {
        try (Statement s = db.createStatement()) { s.executeUpdate("UPDATE products SET stock=-1 WHERE id=1"); }
    }
}
