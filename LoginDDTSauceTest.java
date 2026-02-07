package tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.*;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;

import utils.ExcelReader;

import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoginDDTSauceTest {

    private static final String SITE_URL = "https://practicetestautomation.com/practice-test-login/";
    private WebDriver driver;
    private WebDriverWait wait;

    private static String sauceEndpoint() {
        String user = System.getenv("SAUCE_USERNAME");
        String key = System.getenv("SAUCE_ACCESS_KEY");
        if (user == null || key == null) {
            throw new RuntimeException("Environment variables not set: SAUCE_USERNAME / SAUCE_ACCESS_KEY");
        }
        return "https://" + user + ":" + key + "@ondemand.eu-central-1.saucelabs.com/wd/hub";
    }

    @BeforeEach
    void setUp() throws Exception {
        String browser = System.getProperty("BROWSER", "chrome"); // chrome or edge

        Map<String, Object> sauceOptions = new HashMap<>();
        sauceOptions.put("name", "Assignment6_DDT_" + browser);
        sauceOptions.put("build", "Assignment6_Sauce_Build");

        if (browser.equalsIgnoreCase("edge")) {
            EdgeOptions options = new EdgeOptions();
            options.setCapability("browserVersion", "latest");
            options.setCapability("platformName", "Windows 10");
            options.setCapability("sauce:options", sauceOptions);
            driver = new RemoteWebDriver(new URL(sauceEndpoint()), options);
        } else {
            ChromeOptions options = new ChromeOptions();
            options.setCapability("browserVersion", "latest");
            options.setCapability("platformName", "Windows 10");
            options.setCapability("sauce:options", sauceOptions);
            driver = new RemoteWebDriver(new URL(sauceEndpoint()), options);
        }

        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    @Test
    void ddtLoginSauce() {
        List<ExcelReader.TestRow> data = ExcelReader.read("testdata.xlsx");

        for (ExcelReader.TestRow row : data) {
            driver.get(SITE_URL);

            driver.findElement(By.id("username")).clear();
            driver.findElement(By.id("username")).sendKeys(row.username);

            driver.findElement(By.id("password")).clear();
            driver.findElement(By.id("password")).sendKeys(row.password);

            driver.findElement(By.id("submit")).click();

            String actual;
            if (row.expected.equalsIgnoreCase("Success")) {
                try {
                    WebElement title = wait.until(ExpectedConditions.presenceOfElementLocated(By.className("post-title")));
                    actual = title.getText().contains("Logged In Successfully") ? "Success" : "Failure";
                } catch (TimeoutException e) {
                    actual = "Failure";
                }
            } else {
                try {
                    WebElement err = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("error")));
                    actual = err.getText().toLowerCase().contains("invalid") ? "Failure" : "Success";
                } catch (TimeoutException e) {
                    actual = "Success";
                }
            }

            Assertions.assertEquals(row.expected, actual, "Failed: " + row.testId);
        }

        ((JavascriptExecutor) driver).executeScript("sauce:job-result=passed");
    }
}
