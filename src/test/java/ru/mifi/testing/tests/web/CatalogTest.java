package ru.mifi.testing.tests.web;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import ru.mifi.testing.pages.web.BookPage;
import ru.mifi.testing.pages.web.CatalogPage;

import java.time.Duration;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

@Test(groups = "web")
public class CatalogTest {
    private static final Duration WAIT = Duration.ofSeconds(15);

    private WebDriver driver;
    private CatalogPage catalog;

    @BeforeMethod
    public void openCatalog() {
        var options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000");
        if (Boolean.getBoolean("web.headless")) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(40));
        catalog = new CatalogPage(driver, WAIT);
        catalog.open(System.getProperty("web.url", "https://books.toscrape.com/"));
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Test
    public void displaysCatalogOnHomePage() {
        assertEquals(catalog.heading(), "All products");
        assertEquals(catalog.bookCount(), 20);
    }

    @Test
    public void showsBooksFromSelectedCategory() {
        catalog.chooseCategory("Travel");
        assertEquals(catalog.heading(), "Travel");
        assertEquals(catalog.bookCount(), 11);
        assertEquals(catalog.firstBookTitle(), "It's Only the Himalayas");
    }

    @Test
    public void opensBookWithItsTitlePriceAndAvailability() {
        String selectedTitle = catalog.firstBookTitle();
        catalog.openFirstBook();

        var book = new BookPage(driver, WAIT);
        assertEquals(book.title(), selectedTitle);
        assertEquals(book.price(), "£51.77");
        assertTrue(book.availability().contains("In stock"), book.availability());
    }

    @Test
    public void loadsDifferentBooksOnNextPage() {
        String firstTitle = catalog.firstBookTitle();
        assertTrue(catalog.pageIndicator().startsWith("Page 1 of "));

        catalog.goToNextPage();

        assertTrue(catalog.pageIndicator().startsWith("Page 2 of "));
        assertEquals(catalog.bookCount(), 20);
        assertNotEquals(catalog.firstBookTitle(), firstTitle);
    }
}
