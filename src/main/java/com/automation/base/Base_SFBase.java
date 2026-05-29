package com.automation.base;

import com.automation.utils.ConfigReader;
import com.automation.utils.Constants;
import com.automation.utils.TestUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

import static com.automation.utils.PageInitializer.homePage;
import static com.automation.utils.PageInitializer.loginPage;

public class Base_SFBase extends TestUtils {

    private static final Logger sflog = LogManager.getLogger(Base_SFBase.class);

    /**
     * Navigates to the Salesforce URL and validates the landing page.
     * This is used in @BeforeMethod of your tests.
     */
    public static void launchSalesforce() {
        String appUrl = ConfigReader.read(Constants.CONFIG_FILE_PATH, "url");
        driver.get(appUrl);
        sflog.info("Navigated to: " + appUrl);
        validatePageTitle("Login | Salesforce");
    }

    /**
     * Performs a standard login using credentials from config.properties.
     */
    public static void loginToSalesForce(){
        //String appUrl = ConfigReader.read(Constants.CONFIG_FILE_PATH, "url");
        String username = ConfigReader.read(Constants.CONFIG_FILE_PATH, "sf_username");
        String password = ConfigReader.read(Constants.CONFIG_FILE_PATH, "sf_password");
        try {
            sendText(loginPage.userNameField, username, "Username field");
            sendText(loginPage.passwordField, password, "Password field");
            click(loginPage.loginButton, "Login Button");
        } catch (Exception e) {
            sflog.error("Login Failed: " + e.getMessage());
            takeScreenshot("Login_Failure");
            throw e;
        }
    }

    public static void logInSalesForceNoAuth(){
        // 1. Fetch the URL (ConfigReader handles file errors internally)
        String appUrl = ConfigReader.read(Constants.CONFIG_FILE_PATH, "sf_url");

        try {
            // 2. Navigate
            driver.get(appUrl);
            sflog.info("Logged in to Salesforce - Developer Edition");
        } catch (Exception e) {
            // 3. Catch general Automation/Browser errors (e.g. WebDriver timeout)
            sflog.error("Automation Error during Login: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Shared logout logic to be used in @AfterMethod or at the end of a test.
     */
    public static void logoutFromSalesForce() {
        try {
            click(homePage.userMenu, "User Menu");
            click(homePage.logout, "Logout");
            validatePageTitle("Login | Salesforce");
            sflog.info("Logged out of Salesforce successfully.");
        } catch (Exception e) {
            sflog.error("Logout failed: " + e.getMessage());
        }
    }

    public static void goToLeadsTab(){
        click(homePage.leadsTab,"Leads Tab");
        String leadsPageTitle = "Leads: Home ~ Salesforce - Developer Edition";
        validatePageTitle(leadsPageTitle);
    }

    public static void goToOpportunitiesTab(){
        click(homePage.opportunitiesTab,"Opportunities Tab");
        String opportunitiesPageTitle = "Opportunities: Home ~ Salesforce - Developer Edition";
        validatePageTitle(opportunitiesPageTitle);
    }

    public static void goToAccountsTab(){
        click(homePage.accountsTab,"Accounts Tab");
        String accountsPageTitle = "Accounts: Home ~ Salesforce - Developer Edition";
        validatePageTitle(accountsPageTitle);
    }

    public static void goToContactsTab() {
        click(homePage.contactsTab, "Contacts Tab");
        String contactsPageTitle = "Contacts: Home ~ Salesforce - Developer Edition";
        validatePageTitle(contactsPageTitle);
    }

    public static void goToUserMenu() {
        click(homePage.userMenu, "User Menu");
        Assert.assertTrue(homePage.userMenuDropdown.isDisplayed(), "FAIL: User menu dropdown did not appear after clicking on User Menu.");
        sflog.info("User menu dropdown is displayed.");
    }
}
