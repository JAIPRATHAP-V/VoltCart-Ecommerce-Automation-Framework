package com.shop.tests;

import com.shop.app.DemoShop;
import com.shop.utilities.Config;
import com.shop.utilities.DriverFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;

public abstract class BaseTest {
    private static DemoShop shop;
    protected static String baseUrl;
    protected WebDriver driver;

    @BeforeSuite(alwaysRun = true)
    public void startApp() throws IOException {
        baseUrl = Config.get("base.url", "");
        if (baseUrl.isEmpty()) {
            shop = new DemoShop();
            baseUrl = "http://127.0.0.1:" + shop.start(0);
        }
    }

    @AfterSuite(alwaysRun = true)
    public void stopApp() { if (shop != null) shop.stop(); }

    @BeforeMethod(alwaysRun = true)
    public void openBrowser() { driver = DriverFactory.create(); }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult result) {
        if (driver == null) return;
        try {
            if (result.getStatus() == ITestResult.FAILURE) screenshot(result);
        } finally {
            driver.quit();
            driver = null;
        }
    }

    private void screenshot(ITestResult r) {
        try {
            Files.createDirectories(Path.of("screenshots"));
            String name = r.getMethod().getMethodName() + "_" + Math.abs(Arrays.hashCode(r.getParameters())) + ".png";
            Files.copy(((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath(),
                    Path.of("screenshots", name), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException e) {
            System.err.println("Screenshot failed: " + e.getMessage());
        }
    }

    protected void open(String path) { driver.get(baseUrl + path); }
}
