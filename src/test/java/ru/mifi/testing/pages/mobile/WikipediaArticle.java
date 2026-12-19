package ru.mifi.testing.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Objects;

public class WikipediaArticle {
    private static final By BODY = By.className("android.webkit.WebView");
    private static final By NATIVE_TITLE = By.id("org.wikipedia:id/view_page_title_text");
    private static final By WEB_TEXT = By.xpath(".//*[@text or @content-desc]");

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public WikipediaArticle(AndroidDriver driver, Duration timeout) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout);
    }

    public String displayedTitle(String expectedTitle) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(BODY));
        return wait.until(ignored -> {
            for (WebElement title : driver.findElements(NATIVE_TITLE)) {
                if (title.isDisplayed() && expectedTitle.equals(title.getText())) {
                    return title.getText();
                }
            }
            for (WebElement node : driver.findElement(BODY).findElements(WEB_TEXT)) {
                if (!node.isDisplayed()) {
                    continue;
                }
                if (expectedTitle.equals(node.getText())) {
                    return node.getText();
                }
                String label = Objects.toString(node.getAttribute("content-desc"), "");
                if (expectedTitle.equals(label)) {
                    return label;
                }
            }
            return null;
        });
    }
}
