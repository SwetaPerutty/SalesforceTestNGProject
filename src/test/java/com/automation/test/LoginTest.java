package com.automation.test;

import com.automation.base.Base_SFBase;
import com.automation.utils.ConfigReader;
import com.automation.utils.Constants;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.automation.utils.PageInitializer.homePage;
import static com.automation.utils.PageInitializer.loginPage;

public class LoginTest extends Base_SFBase {

    @Test()
    public void validateEmptyPasswordError() {
        launchSalesforce();
        String username = ConfigReader.read(Constants.CONFIG_FILE_PATH, "sf_username");
        sendText(loginPage.userNameField, username, "Username field");
        loginPage.passwordField.clear();
        log.info("Password field cleared to simulate empty password input.");
        click(loginPage.loginButton, "Login Button");
        String expectedError = "Error: Please enter your password.";
        Assert.assertEquals(loginPage.getEmptyPasswordErrorText(), expectedError, "Error message does not match expected value.");
        log.info("Test case passed: error message matches expected value");
    }

    @Test ()
    public void validateSuccessfulLogin() throws InterruptedException {
        launchSalesforce();
        String username = ConfigReader.read(Constants.CONFIG_FILE_PATH, "sf_username");
        String password = ConfigReader.read(Constants.CONFIG_FILE_PATH, "sf_password");
        sendText(loginPage.userNameField, username, "Username field");
        sendText(loginPage.passwordField, password, "Password field");
        click(loginPage.loginButton, "Login Button");
        Thread.sleep(25000); // Thread sleep added to enter the verification code manually
        String actualTitle = driver.getTitle();
        String expectedTitle = "Salesforce - Developer Edition";
        Assert.assertEquals(actualTitle, expectedTitle, "Title mismatch");
        log.info("Test case passed: login successful.");
    }

    @Test  ()
    public void validateRememberMeFunctionality() throws InterruptedException {
        launchSalesforce();
        String username = ConfigReader.read(Constants.CONFIG_FILE_PATH, "sf_username");
        String password = ConfigReader.read(Constants.CONFIG_FILE_PATH, "sf_password");
        sendText(loginPage.userNameField, username, "Username field");
        sendText(loginPage.passwordField, password, "Password field");
        if (!loginPage.rememberMe.isSelected()) {
            loginPage.rememberMe.click();}
        click(loginPage.loginButton, "Login Button");
        Thread.sleep(25000); // Thread sleep added to enter the verification code manually
        Assert.assertTrue(driver.getTitle().equals("Salesforce - Developer Edition"), "Login Failed: Title mismatch");
        Assert.assertTrue(homePage.dashboardHeader.isDisplayed(), "Login Failed: Dashboard header not found.");
        log.info("Login successful.");
        click(homePage.userMenu,"User Menu");
        click(homePage.logout,"Logout");
        validatePageTitle("Login | Salesforce");
        String actualTitle = loginPage.userNameInputField.getText();
        String expectedTitle = ConfigReader.read(Constants.CONFIG_FILE_PATH, "userName");
        Assert.assertEquals(actualTitle, expectedTitle, "Title mismatch");
        log.info("Username is correctly displayed in the username field after logout.");
        Assert.assertTrue(loginPage.rememberMe.isSelected(), "Remember me checkbox should be selected but it is not.");
        log.info("Pass: Remember me checkbox is selected");
    }

    @Test ()
    public void testForgotPasswordFlow() {
        launchSalesforce();
        click(loginPage.forgotPasswordLink, "Forgot Password Link");
        String expectedTitle = "Reset Your Password | Salesforce";
        Assert.assertEquals(driver.getTitle(), expectedTitle, "Page title mismatch after clicking Forgot Password link.");
        String userId = ConfigReader.read(Constants.CONFIG_FILE_PATH, "userName");
        sendText(loginPage.enterForgotUserNameField, userId, "Username Field");
        click(loginPage.continueButton, "'Continue' Button");
        String expectedTitleAfterContinue = "Check Your Email | Salesforce";
        getWait().until(ExpectedConditions.titleContains(expectedTitleAfterContinue));
        Assert.assertEquals(driver.getTitle(), expectedTitleAfterContinue, "Page title mismatch after clicking Continue button in Forgot Password flow.");
        log.info("Test case passed: Forgot Password flow works as expected.");
    }

    @Test ()
    public void validateLoginErrorWithInvalidCredentials() {
        launchSalesforce();
        String userNameText = "123"; //enter wrong userName
        sendText(loginPage.userNameField, userNameText, "Username field");
        String passwordText = "22131"; //enter wrong password
        sendText(loginPage.passwordField,passwordText, "Password Field");
        click(loginPage.loginButton, "Login Button");
        String expectedErrMsg = "Error: Please check your username and password. If you still can't log in, contact your Salesforce administrator.";
        Assert.assertEquals(loginPage.getWrongPasswordErrorText(), expectedErrMsg, "Error message is NOT displayed as expected.");
        log.info("Test case passed: Error messages displayed as expected.");
    }
}
