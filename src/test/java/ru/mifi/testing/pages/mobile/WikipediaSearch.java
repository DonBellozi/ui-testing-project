package ru.mifi.testing.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.android.nativekey.KeyEventMetaModifier;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Map;

public class WikipediaSearch {
    private static final By SEARCH_TAB = By.xpath(
            "//*[@text='Search' or @content-desc='Search']");
    private static final By SEARCH_BOX = By.xpath(
            "//*[@resource-id='org.wikipedia:id/search_container'"
                    + " or @text='Search Wikipedia' or @content-desc='Search Wikipedia']");
    private static final By CLEAR_QUERY = By.xpath(
            "//*[@resource-id='org.wikipedia:id/search_close_btn'"
                    + " or @resource-id='android:id/search_close_btn'"
                    + " or @content-desc='Clear query' or @content-desc='Clear search' or @content-desc='Clear']");

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public WikipediaSearch(AndroidDriver driver, Duration timeout) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout);
    }

    public void searchFor(String text) {
        if (!driver.isKeyboardShown()) {
            WebElement searchBox = firstVisibleEnabled(SEARCH_BOX);
            if (searchBox == null) {
                wait.withMessage("Вкладка Search в Wikipedia")
                        .until(ignored -> firstVisibleEnabled(SEARCH_TAB)).click();
                searchBox = wait.withMessage("Строка Search Wikipedia над историей")
                        .until(ignored -> firstVisibleEnabled(SEARCH_BOX));
            }
            searchBox.click();
        }
        wait.withMessage("Клавиатура поиска Wikipedia").until(ignored -> driver.isKeyboardShown());
        driver.executeScript("mobile: type", Map.of("text", text));
    }

    public String resultTitle(String title) {
        WebElement result = wait.withMessage("Результат поиска " + title)
                .until(ignored -> firstVisibleEnabled(result(title)));
        return result.getText();
    }

    public void openResult(String title) {
        wait.until(ExpectedConditions.elementToBeClickable(result(title))).click();
    }

    public void clearQuery() {
        WebElement clear = firstVisibleEnabled(CLEAR_QUERY);
        if (clear != null) {
            clear.click();
        } else {
            driver.pressKey(new KeyEvent(AndroidKey.A).withMetaModifier(KeyEventMetaModifier.CTRL_ON));
            driver.pressKey(new KeyEvent(AndroidKey.DEL));
        }
    }

    public boolean waitUntilResultIsGone(String title) {
        return wait.until(ignored -> firstVisibleEnabled(result(title)) == null);
    }

    private WebElement firstVisibleEnabled(By locator) {
        return driver.findElements(locator).stream()
                .filter(WebElement::isDisplayed)
                .filter(WebElement::isEnabled)
                .findFirst()
                .orElse(null);
    }

    private By result(String title) {
        return By.xpath("//*[@text=" + xpathLiteral(title)
                + " and (@resource-id='org.wikipedia:id/page_list_item_title'"
                + " or @class='android.widget.TextView' or @class='android.view.View')]");
    }

    private String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        return "concat('" + value.replace("'", "', \"'\", '") + "')";
    }
}
