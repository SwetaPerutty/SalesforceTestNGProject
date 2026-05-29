package com.automation.test;

import com.automation.base.Base_SFBase;
import com.automation.utils.ConfigReader;
import com.automation.utils.Constants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

public class LeadsTest extends Base_SFBase {

    @Test (enabled = false)
    public void verifyLeadsPageNavigation() {
        logInSalesForceNoAuth();
        WebElement leadsTab = waitForElement(driver.findElement(By.id("Lead_Tab")));
        click(leadsTab,"Leads Tab");
        validatePageTitle("Leads: Home ~ Salesforce - Developer Edition");
    }

    @Test
    public void verifyLeadsViewDropdownOptions() {
        logInSalesForceNoAuth();
        goToLeadsTab();
        WebElement viewDropDownList = waitForElement(driver.findElement(By.name("fcf")));
        click(viewDropDownList, "View Dropdown List");
        List<String> expectedViewDropDown = List.of(
                "All Open Leads",
                "My Unread Leads",
                "Recently Viewed Leads",
                "Today's Leads",
                "View - Custom 1",
                "View - Custom 2"
        );
        List<String> actualViewDropDown = new ArrayList<>();
        Select select = new Select(viewDropDownList);
        List<WebElement> allOptions = select.getOptions();
        for (WebElement option : allOptions) {
            actualViewDropDown.add(option.getText().trim());
        }
        Assert.assertEquals(actualViewDropDown, expectedViewDropDown, "The dropdown options did not match the expected list!");
    }

    @Test
    public void verifyLeadsDefaultViewGoButtonNavigation() {
        // --- SESSION 1 ---
        logInSalesForceNoAuth();
        goToLeadsTab();
        WebElement viewDD = waitForElement(driver.findElement(By.name("fcf")));
        String selectFromDropdown = "My Unread Leads";
        selectFromDropDown(viewDD, selectFromDropdown, "View Dropdown List");
        // Verify it changed successfully before logging out
        WebElement viewDDAfterSelecting = waitForElement(driver.findElement(By.name("fcf")));
        String initialSelection = new Select(viewDDAfterSelecting).getFirstSelectedOption().getText().trim();
        Assert.assertEquals(initialSelection, selectFromDropdown, "Initial selection failed!");
        log.info("Successfully selected View: " + initialSelection);
        // --- LOGOUT ---
        log.info("Logging out ... ");
        logoutFromSalesForce();
        // --- SESSION 2 (Persistence Check) --- //Login back to Salesforce
        log.info("Logging back in to Salesforce");
        WebElement userName = waitForVisibility(By.name("username"));    //username
        String userId = ConfigReader.read(Constants.CONFIG_FILE_PATH,"userName");
        sendText(userName,userId,"Username Field");
        WebElement password = driver.findElement(By.id("password"));    //pass
        String pass = ConfigReader.read(Constants.CONFIG_FILE_PATH,"password");
        sendText(password,pass,"Password Field");
        WebElement loginBtn = driver.findElement(By.id("Login"));       //login
        click(loginBtn,"Login Button");
        validatePageTitle("Salesforce - Developer Edition");
        logInSalesForceNoAuth();
        goToLeadsTab();
        WebElement viewDDAfterLogin = waitForVisibility(By.name("fcf"));
        String actualViewAfterLogin = new Select(viewDDAfterLogin).getFirstSelectedOption().getText().trim();
        // ASSERTION: Did it remember the choice?
        Assert.assertEquals(actualViewAfterLogin, selectFromDropdown, "FAIL: View was not persisted after re-login.");
        log.info("The default view: '" +actualViewAfterLogin+ "' matches correctly to the last selected view.");
        // --- GO BUTTON NAVIGATION ---
        WebElement goBtn = driver.findElement(By.xpath("//input[@title='Go!']"));
        click(goBtn, "Go Button");
        String expectedLeadsPageTitle = "Leads ~ Salesforce - Developer Edition";
        validatePageTitle(expectedLeadsPageTitle);
        log.info("Test Passed: View persisted and Go button navigated correctly.");
    }

    @Test
    public void verifyLeadsTodaysLeadsSelection() {
        logInSalesForceNoAuth();
        goToLeadsTab();
        WebElement viewDD = waitForVisibility(By.name("fcf"));
        String selectFromDropdown = "Today's Leads";
        selectFromDropDown(viewDD, selectFromDropdown, "View Dropdown List");
        //Re-find the element to ensure most updated version, to assert the currently selected option
        WebElement viewDDAfterSelecting = waitForElement(driver.findElement(By.name("fcf")));
        String initialSelection = new Select(viewDDAfterSelecting).getFirstSelectedOption().getText().trim();
        Assert.assertEquals(initialSelection, selectFromDropdown, "Selection failed!");
        log.info("Successfully selected View: " + initialSelection);
        String expectedPageTitle = "Leads ~ Salesforce - Developer Edition";
        validatePageTitle(expectedPageTitle);
        log.info("Pass: Successfully selected and navigated using '" + initialSelection + "' View");
    }

    @Test
    public void testLeadsNewButtonFunctionality() {
        logInSalesForceNoAuth();
        goToLeadsTab();
        WebElement newBtn = waitForElement(driver.findElement(By.name("new")));
        click(newBtn, "New Button");
        String newLeadPageTitle = "Lead Edit: New Lead ~ Salesforce - Developer Edition";
        validatePageTitle(newLeadPageTitle);
        WebElement lastNameField = waitForElement(driver.findElement(By.id("name_lastlea2")));
        String lastnameText = "ABCD";
        sendText(lastNameField, lastnameText, "Last Name Field");
        WebElement companyField = waitForElement(driver.findElement(By.id("lea3")));
        sendText(companyField, "ABCD", "Company Field");
        WebElement saveBtn = waitForElement(driver.findElement(By.name("save")));
        click(saveBtn, "Save Button");
        //new lead should be saved and the newly created lead view page should be opened
        String leadViewPageTitle = "Lead: " + lastnameText + " ~ Salesforce - Developer Edition";
        validatePageTitle(leadViewPageTitle);
    }

}
