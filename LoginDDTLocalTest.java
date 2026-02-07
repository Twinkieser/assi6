package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import utils.ExcelReader;

import java.time.Duration;
import java.util.List;

public class LoginDDTLocalTest {

    private static final String URL = "https://practicetestautomation.com/practice-test-login/";

    @Test
    void ddtLoginLocal() {
        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        List<ExcelReader.TestRow> data = ExcelReader.read("testdata.xlsx");

        try {
            for (ExcelReader.TestRow row : data) {
                driver.get(URL);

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

                Assertions.assertEquals(row.expected, actual, "Test failed: " + row.testId);
                System.out.println("PASSED: " + row.testId);
            }
        } finally {
            driver.quit();
        }
    }
}
