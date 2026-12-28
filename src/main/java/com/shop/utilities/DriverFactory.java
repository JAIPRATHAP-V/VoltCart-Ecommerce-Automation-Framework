package com.shop.utilities;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

public final class DriverFactory {
    private DriverFactory() {}

    /** -Dbrowser=chrome|firefox, -Dheadless=true|false, -Dfirefox.binary=path (optional). */
    public static WebDriver create() {
        boolean headless = Boolean.parseBoolean(Config.get("headless", "true"));
        String browser = Config.get("browser", "chrome").toLowerCase();
        switch (browser) {
            case "firefox": {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) o.addArguments("-headless");
                String binary = Config.get("firefox.binary", "");
                if (!binary.isEmpty()) o.setBinary(binary);
                return new FirefoxDriver(o);
            }
            case "chrome": {
                ChromeOptions o = new ChromeOptions();
                if (headless) o.addArguments("--headless=new");
                o.addArguments("--window-size=1366,900");
                return new ChromeDriver(o);
            }
            default: throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
    }
}
