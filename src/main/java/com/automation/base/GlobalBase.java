package com.automation.base;

import com.automation.utils.ConfigReader;
import com.automation.utils.Constants;
import com.automation.utils.PageInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;


public class GlobalBase {
    protected Logger log;
    public static WebDriver driver;

    /// open browser method
    @BeforeMethod(alwaysRun = true)
    public void setup() {
        log = LogManager.getLogger(this.getClass());
        log.info("Starting test execution: " + this.getClass().getSimpleName());
            String browser = ConfigReader.read(Constants.CONFIG_FILE_PATH, "browser");
            openBrowser(browser);
    }
    /// open browser method (overloaded to allow direct browser name input)
    public void openBrowser(String browserName) {
        if (driver == null) {
            switch (browserName.toLowerCase()) {
                case "chrome":
                    driver = new ChromeDriver();
                    break;
                case "firefox":
                    driver = new FirefoxDriver();
                    break;
                case "edge":
                    driver = new EdgeDriver();
                    break;
                case "safari":
                    driver = new SafariDriver();
                    break;
                default:
                    log.error("FATAL: The browser name provided ('{}') is not supported.", browserName);
                    throw new RuntimeException("Invalid Browser : " + browserName);
            }
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            log.info("{} browser launched successfully.", browserName);
            PageInitializer.initializePageObjects();
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() { // The standard hook name
        closeBrowser();
    }
    /// close browser methods
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
            log.info("Browser closed successfully.");
        }
    }
}
