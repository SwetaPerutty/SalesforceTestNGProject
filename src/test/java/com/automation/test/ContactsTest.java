package com.automation.test;

import com.automation.base.Base_SFBase;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class ContactsTest extends Base_SFBase {

    @Test
    public void validateNewContactCreation() {
        logInSalesForceNoAuth();
        goToContactsTab();
        WebElement newBtn = waitForElement(driver.findElement(By.name("new")));
        click(newBtn, "'New' Button");
        String newContactPageTitle = "Contact Edit: New Contact ~ Salesforce - Developer Edition";
        validatePageTitle(newContactPageTitle);
        WebElement lastNameField = waitForElement(driver.findElement(By.id("name_lastcon2")));
        String lastName = "LastName" + System.currentTimeMillis();
        sendTextAndVerify(lastNameField, lastName, "Last Name Field");
        WebElement accountNameField = waitForElement(driver.findElement(By.id("con4")));
        sendTextAndVerify(accountNameField, "ABCAccount", "Account Name Field");
        WebElement saveButton = waitForElementToBeClickable(driver.findElement(By.name("save")));
        click(saveButton, "Save Button");
        String contactPageTitle = "Contact: "+ lastName + " ~ Salesforce - Developer Edition";
        validatePageTitle(contactPageTitle);
    }

    @Test
    public void verifyCreateNewContactView() {
        logInSalesForceNoAuth();
        goToContactsTab();
        WebElement newView = waitForElement(driver.findElement(By.xpath("//a[contains(text(),'Create New View')]")));
        click(newView, "'Create New View' Link");
        String newViewPageTitle = "Contacts: Create New View ~ Salesforce - Developer Edition";
        validatePageTitle(newViewPageTitle);
        WebElement viewNameField = waitForElement(driver.findElement(By.id("fname")));
        String viewName = "TestingView_" + System.currentTimeMillis(); // Unique name to avoid conflicts
        sendTextAndVerify(viewNameField, viewName, "'View Name' Field");
        WebElement viewUniqueNameField = waitForElement(driver.findElement(By.id("devname")));
        sendTextAndVerify(viewUniqueNameField, viewName, "'View Unique Name' Field");
        WebElement saveButton = waitForElement(driver.findElement(By.xpath("//div[@class='pbHeader']//input[@name='save']")));
        click(saveButton, "Save Button");
        String contactsHomePageTitle = "Contacts ~ Salesforce - Developer Edition";
        validatePageTitle(contactsHomePageTitle);
        WebElement createdViewDD = waitForVisibility(driver.findElement(By.className("title")));
        Select createdViewSelect = new Select(createdViewDD);
        String actualViewName = createdViewSelect.getFirstSelectedOption().getText().trim();
        Assert.assertEquals(actualViewName, viewName, "FAIL: The created view was not selected by default in the view dropdown list.");
        log.info("Test case passed: New view '" + viewName + "' created and selected by default in the view dropdown list.");
    }

    @Test
    public void verifyRecentlyCreatedContactDisplay() {
        logInSalesForceNoAuth();
        goToContactsTab();
        WebElement recentlyCreated = waitForElementToBeClickable(driver.findElement(By.id("hotlist_mode")));
        selectFromDropDown(recentlyCreated, "Recently Created", "Recently Created Dropdown");
        WebElement recentContacts = driver.findElement(By.className("bRelatedList"));
        Assert.assertTrue(recentContacts.isDisplayed(), "FAIL: 'Recent Contacts' section is not visible on the page");
        log.info("Test case passed: Recent Contacts section is visible on the page");
        List<WebElement> contactRows = driver.findElements(By.xpath("//table[@class='list']//tr[contains(@class, 'dataRow')]"));
        int rowCount = contactRows.size(); //get row count.
        if (rowCount > 0) {
            log.info("There are " + rowCount + " contacts displayed in the list.");
        } else {
            log.warn("The 'Recently Created' list is empty.");
        }
    }

    @Test
    public void checkMyContactsViewFunctionality() {
        logInSalesForceNoAuth();
        goToContactsTab();
        WebElement viewDropdown = waitForElement(driver.findElement(By.name("fcf")));
        selectFromDropDown(viewDropdown, "My Contacts", "View Dropdown List");
        Select select = new Select(waitForElement(driver.findElement(By.name("fcf"))));
        WebElement selectedOption = select.getFirstSelectedOption();
        String actualSelectedText = selectedOption.getText().trim();
        String expectedText = "My Contacts";
        Assert.assertEquals(actualSelectedText, expectedText, "FAIL: Expected '" + expectedText + "' but found '" + actualSelectedText + "'");
        log.info("Test case passed: '" + expectedText + "' is correctly selected as the default view.");
    }

    @Test
    public void verifyContactDetailViewDisplay() {
        logInSalesForceNoAuth();
        goToContactsTab();
        List<WebElement> contactRows = driver.findElements(By.xpath("//table[@class='list']//tr[contains(@class, 'dataRow')]"));
        int rowCount = contactRows.size();
        Assert.assertFalse(contactRows.isEmpty(), "The 'Recent Contacts' list is empty.");
        log.info("There are " + rowCount + " contacts displayed in the 'Recent Contacts' list.");
        WebElement firstContactLink = contactRows.get(0).findElement(By.xpath(".//th/a | .//td[contains(@class, 'Name')]//a"));
        String contactName = firstContactLink.getText().trim();
        click(firstContactLink, "The first contact name under 'Recent Contacts' section.");
        String actualTitle = driver.getTitle();
        Assert.assertTrue(actualTitle.contains(contactName),
                "FAIL: Page title mismatch. Expected name '" + contactName + "' to be in: '" + actualTitle + "'");
        log.info("Test case passed: Verified detail page for " + contactName);
    }

    @Test
    public void verifyCreateNewViewErrorMessage() {
        logInSalesForceNoAuth();
        goToContactsTab();
        WebElement createNewView = waitForElement(driver.findElement(By.xpath("//a[contains(text(),'Create New View')]")));
        click(createNewView, "Create New View");
        String newViewPageTitle = "Contacts: Create New View ~ Salesforce - Developer Edition";
        validatePageTitle(newViewPageTitle);
        WebElement viewUniqueNameField = waitForElement(driver.findElement(By.id("devname")));
        sendText(viewUniqueNameField,"EFGH", "'View Unique Name' Field");
        WebElement saveButton = waitForElementToBeClickable(driver.findElement(By.name("save")));
        click(saveButton, "Save Button");
        waitForVisibility(By.className("pbBody"));
        WebElement errorMsg = driver.findElement(By.xpath("//div[contains(text(),'You must enter a value')]"));
        String actualMsg = errorMsg.getText();
        String expectedErrorMsg = "Error: You must enter a value";
        Assert.assertTrue(errorMsg.isDisplayed() && actualMsg.equals(expectedErrorMsg),
                "FAIL: Expected error message '" + expectedErrorMsg + "' but found '" + actualMsg + "'");
        log.info("Test case passed: The expected error message is displayed when 'View Name' field is left blank.");
    }
    
    @Test
    public void verifyCreateNewViewCancelButtonFunctionality() {
        logInSalesForceNoAuth();
        goToContactsTab();
        WebElement createNewView = waitForElement(driver.findElement(By.xpath("//a[contains(text(),'Create New View')]")));
        click(createNewView, "Create New View");
        String newViewPageTitle = "Contacts: Create New View ~ Salesforce - Developer Edition";
        validatePageTitle(newViewPageTitle);
        WebElement viewNameField = waitForElement(driver.findElement(By.id("fname")));
        String viewName = "ABCD";
        sendText(viewNameField,viewName, "'View Name' Field");
        WebElement viewUniqueNameField = waitForElement(driver.findElement(By.id("devname")));
        String uniqueName = "EFGH";
        viewUniqueNameField.clear();
        sendText(viewUniqueNameField,uniqueName, "'View Unique Name' Field");
        WebElement cancelBtn = driver.findElement(By.name("cancel"));
        click(cancelBtn, "Cancel Button");
        String pageTitle = "Contacts: Home ~ Salesforce - Developer Edition";
        validatePageTitle(pageTitle);
        //validate that the new view is not created and is not showing in the view dropdown
        WebElement viewDropDown = waitForVisibility(By.id("fcf"));
        Select select = new Select(viewDropDown);
        List<WebElement> allOptions = select.getOptions();
        boolean isViewPresent = false;
        for (WebElement option : allOptions) {
            if (option.getText().trim().equals(viewName)) {
                isViewPresent = true;
                break;
            }
        }
        Assert.assertFalse(isViewPresent,
                "FAIL: The view '" + viewName + "' was created and found in the dropdown list even though Cancel was clicked!");
        log.info("PASS | Cancel Logic Verified | View Name: '" + viewName + "' was NOT created.");
    }

    @Test
    public void verifySaveAndNewButtonFunctionality() {
        logInSalesForceNoAuth();
        goToContactsTab();
        WebElement newButton = waitForElementToBeClickable(driver.findElement(By.name("new")));
        click(newButton, "New Button");
        String newContactPageTitle = "Contact Edit: New Contact ~ Salesforce - Developer Edition";
        validatePageTitle(newContactPageTitle);
        WebElement lastNameField = waitForElement(driver.findElement(By.id("name_lastcon2")));
        String lastName = "Indian" + System.currentTimeMillis();
        sendText(lastNameField, lastName, "Last Name Field");
        WebElement accountNameField = waitForElement(driver.findElement(By.id("con4")));
        sendText(accountNameField,"Global Media", "Account Name Field");
        WebElement saveAndNewBtn = waitForElementToBeClickable(driver.findElement(By.name("save_new")));
        click(saveAndNewBtn, "Save & New Button");
        validatePageTitle(newContactPageTitle);
        log.info("Verifying creation of Contact" );
        // To Verify that the created contact is created and displayed in the 'Recent Contacts' in the Contacts home page
        WebElement contactsTabAgain = waitForElementToBeClickable(driver.findElement(By.id("Contact_Tab")));
        click(contactsTabAgain, "Contacts Tab");
        WebElement recentlyCreatedContact = waitForVisibility(By.xpath("//table[@class='list']//tr[2]//th//a"));
        String actualName = recentlyCreatedContact.getText().trim();
        Assert.assertTrue(actualName.contains(lastName), "FAIL: The created contact was not found in Recent Contacts.");
        log.info("Test case passed: Created contact successfully verified in Recent Contacts.");
        // --- CLEANUP  *** optional*** (Delete the created contact so you can run this test again) ---
        recentlyCreatedContact.click();
        WebElement deleteButton = waitForElementToBeClickable(driver.findElement(By.xpath("//input[@value='Delete']")));
        deleteButton.click();
        // Handling the browser confirmation popup
        driver.switchTo().alert().accept();
        //log.info("Cleanup successful: recent created contact deleted.");
        // --- CLEANUP END ---
    }
}
