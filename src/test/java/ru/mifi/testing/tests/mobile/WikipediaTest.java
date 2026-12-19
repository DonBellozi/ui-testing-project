package ru.mifi.testing.tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import ru.mifi.testing.pages.mobile.WikipediaArticle;
import ru.mifi.testing.pages.mobile.WikipediaSearch;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Test(groups = "mobile")
public class WikipediaTest {
    private static final Duration WAIT = Duration.ofSeconds(30);

    private AndroidDriver driver;
    private WikipediaSearch search;

    @BeforeMethod
    public void startWikipedia() throws Exception {
        var options = new UiAutomator2Options();
        options.setDeviceName("Android");
        options.setAppPackage("org.wikipedia");
        options.setAppActivity(".main.MainActivity");
        options.setNoReset(true);
        options.setCapability("appium:forceAppLaunch", true);
        options.setCapability("appium:shouldTerminateApp", true);

        String udid = System.getProperty("android.udid", "").trim();
        if (!udid.isEmpty()) {
            options.setUdid(udid);
        }

        String server = System.getProperty("appium.url", "http://127.0.0.1:4723");
        driver = new AndroidDriver(URI.create(server).toURL(), options);
        search = new WikipediaSearch(driver, WAIT);
    }

    @AfterMethod(alwaysRun = true)
    public void closeWikipedia(ITestResult result) {
        if (driver == null) {
            return;
        }
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                Path ui = Path.of("target", "mobile-ui", result.getName() + ".xml");
                Files.createDirectories(ui.getParent());
                Files.writeString(ui, driver.getPageSource());
            }
        } catch (IOException | WebDriverException exception) {
            if (result.getThrowable() != null) {
                result.getThrowable().addSuppressed(exception);
            }
        } finally {
            driver.quit();
            driver = null;
        }
    }

    @Test
    public void findsArticleByKeyword() {
        search.searchFor("Ada Love");
        assertEquals(search.resultTitle("Ada Lovelace"), "Ada Lovelace");
    }

    @Test
    public void opensArticleAndDisplaysItsTitle() {
        String title = "Mount Everest";
        search.searchFor(title);
        search.openResult(title);

        var article = new WikipediaArticle(driver, WAIT);
        assertEquals(article.displayedTitle(title), title);
    }

    @Test
    public void clearsSearchAndFindsDifferentArticle() {
        search.searchFor("Albert Einstein");
        assertEquals(search.resultTitle("Albert Einstein"), "Albert Einstein");

        search.clearQuery();
        assertTrue(search.waitUntilResultIsGone("Albert Einstein"),
                "После очистки запроса остался результат предыдущего поиска");

        search.searchFor("Marie Curie");
        assertEquals(search.resultTitle("Marie Curie"), "Marie Curie");
    }
}
