package com.shop.pages;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage {
    protected final WebDriver driver;
    private final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement visible(By by) { return wait.until(ExpectedConditions.visibilityOfElementLocated(by)); }
    protected void type(By by, String text) { WebElement e = visible(by); e.clear(); e.sendKeys(text); }

    /** Clicks, then waits for the old page to be replaced so assertions never read stale content. */
    protected void clickAndLoad(By by) {
        WebElement target = wait.until(ExpectedConditions.elementToBeClickable(by));
        WebElement oldPage = driver.findElement(By.tagName("html"));
        target.click();
        wait.until(ExpectedConditions.stalenessOf(oldPage));
        visible(By.tagName("h1"));
    }

    public String text(String id) { return visible(By.id(id)).getText(); }
    public boolean has(String id) { List<WebElement> l = driver.findElements(By.id(id)); return !l.isEmpty(); }
    public String heading() { return visible(By.tagName("h1")).getText(); }
    public String error() { return text("error"); }
}
