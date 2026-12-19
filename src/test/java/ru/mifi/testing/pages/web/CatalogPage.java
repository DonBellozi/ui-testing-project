package ru.mifi.testing.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CatalogPage {
    private static final By HEADING = By.cssSelector(".page-header h1");
    private static final By BOOKS = By.cssSelector("article.product_pod h3 a");
    private static final By CURRENT_PAGE = By.cssSelector(".pager .current");
    private static final By NEXT_PAGE = By.cssSelector(".pager .next a");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CatalogPage(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl);
    }

    public String heading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(HEADING)).getText();
    }

    public int bookCount() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(BOOKS)).size();
    }

    public String firstBookTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(BOOKS)).getDomAttribute("title");
    }

    public void chooseCategory(String category) {
        By link = By.linkText(category);
        wait.until(ExpectedConditions.elementToBeClickable(link)).click();
    }

    public void openFirstBook() {
        wait.until(ExpectedConditions.elementToBeClickable(BOOKS)).click();
    }

    public String pageIndicator() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(CURRENT_PAGE))
                .getText().replaceAll("\\s+", " ").trim();
    }

    public void goToNextPage() {
        var oldPage = wait.until(ExpectedConditions.visibilityOfElementLocated(CURRENT_PAGE));
        wait.until(ExpectedConditions.elementToBeClickable(NEXT_PAGE)).click();
        wait.until(ExpectedConditions.stalenessOf(oldPage));
    }
}
