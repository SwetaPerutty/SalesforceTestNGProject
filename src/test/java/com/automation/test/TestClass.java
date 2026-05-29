package com.automation.test;

import com.automation.base.Base_SFBase;
import com.automation.utils.ConfigReader;
import com.automation.utils.Constants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;
//replacing all webElements with the POM with the help the below static import.
import static com.automation.utils.PageInitializer.loginPage;

public class TestClass extends Base_SFBase {

    @Test
     public void testMethod() {
        launchSalesforce();
        String username = ConfigReader.read(Constants.CONFIG_FILE_PATH, "sf_username");
        //WebElement userNameField = driver.findElement(By.id("username"));
        sendText(loginPage.userNameField, username, "Username field");
        WebElement passwordField = driver.findElement(By.id("password"));
        //passwordField.clear();
       loginPage.passwordField.clear();
        log.info("Password field cleared to simulate empty password input.");
        //WebElement loginButton = driver.findElement(By.id("Login"));
        click(loginPage.loginButton, "Login Button");
        //WebElement errorMessage = waitForVisibility(By.xpath("//div[contains(text(),'Error: Please enter your password')]"));
       String displayedError = loginPage.emptyPasswordError.getText().trim();
        String expectedError = "Error: Please enter your password.";
        Assert.assertEquals(displayedError, expectedError, "Error message does not match expected value.");
        log.info("Test case passed: error message matches expected value");
     }
}
