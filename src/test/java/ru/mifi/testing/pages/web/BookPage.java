package ru.mifi.testing.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BookPage {
    private static final By TITLE = By.cssSelector(".product_main h1");
    private static final By PRICE = By.cssSelector(".product_main .price_color");
    private static final By AVAILABILITY = By.cssSelector(".product_main .availability");

    private final WebDriverWait wait;

    public BookPage(WebDriver driver, Duration timeout) {
        this.wait = new WebDriverWait(driver, timeout);
    }

    public String title() {
        return textOf(TITLE);
    }

    public String price() {
        return textOf(PRICE);
    }

    public String availability() {
        return textOf(AVAILABILITY);
    }

    private String textOf(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }
}
