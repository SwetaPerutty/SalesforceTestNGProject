package com.automation.test;

import com.automation.base.Base_SFBase;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CreateAccountTest extends Base_SFBase {

    @Test
    public void validateNewAccountCreation(){
        logInSalesForceNoAuth();
        WebElement userMenu = waitForVisibility((By.id("userNavLabel")));
        Assert.assertTrue(userMenu.isDisplayed(), "User Menu is not Displayed");
        log.info("User Menu is Displayed upon successful login.");
        goToAccountsTab();
        WebElement newBtn = driver.findElement(By.xpath("//input[@name='new']"));
        click(newBtn,"New Button");
        String expectedNewAccPage = "Account Edit: New Account ~ Salesforce - Developer Edition";
        validatePageTitle(expectedNewAccPage);
        WebElement accName = waitForVisibility(By.id("acc2"));
        sendText(accName,"TestAccount","Account Name");
        String accNameText = accName.getDomProperty("value"); //getAttribute("value") is deprecated and replaced by getDomProperty("value")
        WebElement selectType = waitForVisibility(By.id("acc6"));
        selectFromDDByValue(selectType, "Technology Partner", "Type");
        WebElement customPriority = waitForVisibility(By.id("00NgK00002KaKWt"));
        selectFromDDByValue(customPriority, "High", "Custom Priority");
        WebElement saveBtn = waitForVisibility(By.xpath("//input[@value=' Save ' and @tabindex='36']"));
        click(saveBtn,"Save Button");
        String expectedPage = "Account: " + accNameText + " ~ Salesforce - Developer Edition";
        getWait().until(driver -> driver.getTitle().equals(expectedPage));
        Assert.assertEquals(driver.getTitle(), expectedPage, "New account page is not displayed with account details.");
        log.info("New account page is displayed with account details.");
    }

    @Test
    public void verifyAccountsCreateNewView(){
        logInSalesForceNoAuth();
        WebElement userMenu = waitForVisibility((By.id("userNavLabel")));
        Assert.assertTrue(userMenu.isDisplayed(), "User Menu is not Displayed");
        log.info("User Menu is Displayed upon successful login.");
        goToAccountsTab();
        WebElement createNewView = waitForVisibility(By.xpath("//a[contains(text(),'Create New View')]"));
        click(createNewView,"Create New View Link");
        WebElement viewName = driver.findElement(By.id("fname"));
        String viewNameText = "TestView" + System.currentTimeMillis();
        sendText(viewName,viewNameText,"View Name");
        viewName.sendKeys("\t");
        WebElement viewUniqueName = driver.findElement(By.id("devname"));
        //viewUniqueName.clear();
        //sendText(viewUniqueName,viewNameText,"View Unique Name");
        WebElement saveBtn = driver.findElement(By.xpath("//input[@data-uidsfdc='4']"));
        click(saveBtn,"Save Button");
        validatePageTitle("Accounts ~ Salesforce - Developer Edition");
        WebElement viewList = driver.findElement(By.name("fcf"));
        Select viewSelect = new Select(viewList);
        String viewListText = viewSelect.getFirstSelectedOption().getText();
        Assert.assertEquals(viewListText, viewNameText, "Created view is not displayed in the view list dropdown");
        log.info("Test case pass: Created view is displayed in the view list dropdown");
    }

    @Test
    public void verifyAccountsEditViewFunctionality(){
        logInSalesForceNoAuth();
        WebElement userMenu = waitForVisibility((By.id("userNavLabel")));
        Assert.assertTrue(userMenu.isDisplayed(), "User Menu is not Displayed");
        log.info("User Menu is Displayed upon successful login.");
        goToAccountsTab();
        WebElement view = waitForElement(driver.findElement(By.name("fcf")));
        Select dropDown = new Select(view);
        WebElement selectedViewName = dropDown.getFirstSelectedOption();
        log.info("Currently selected view: " + selectedViewName.getText());
        WebElement edit = driver.findElement(By.xpath("//a[contains(text(),'Edit')]"));
        click(edit,"'Edit' Link");
        String editViewPage = "Accounts: Edit View ~ Salesforce - Developer Edition";
        validatePageTitle(editViewPage);
        WebElement viewName = waitForElement(driver.findElement(By.id("fname")));
        viewName.clear();
        String viewNameText = "newViewName_" + System.currentTimeMillis();
        sendText(viewName,viewNameText,"View Name field");
        WebElement field = driver.findElement(By.id("fcol1"));
        selectFromDropDown(field,"Account Name", "Fields dropdown");
        WebElement operator = driver.findElement(By.id("fop1"));
        selectFromDropDown(operator,"equals","Operator Dropdown Field");
        WebElement value = driver.findElement(By.id("fval1"));
        value.clear();
        sendText(value,"<a>","Value Field");
        WebElement selectedFields = driver.findElement(By.id("colselector_select_1"));
        Select select = new Select(selectedFields);
        List<WebElement> selectedOptions = select.getOptions();
        boolean isLastActivitySelected = false;
        for (WebElement option : selectedOptions) {
            if (option.getText().trim().equals("Last Activity")) {
                isLastActivitySelected = true;
                break;
            }
        }
        if (!isLastActivitySelected) {
            log.info("'Last Activity' not found in the Selected Field. Adding it now...");
            WebElement availableFields = driver.findElement(By.id("colselector_select_0"));
            selectFromDropDown(availableFields,"Last Activity", "Available Fields");
            WebElement add = driver.findElement(By.id("colselector_select_0_right"));
            click(add,"Add Button");
        } else {
            log.info("'Last Activity' is already in the selected list. Skipping add.");
        }
        WebElement save = driver.findElement(By.xpath("//input[@name='save' and @data-uidsfdc='5']"));
        click(save,"Save Button");
        WebElement viewList = waitForVisibility(By.name("fcf"));
        Select viewSelect = new Select(viewList);
        String currentView = viewSelect.getFirstSelectedOption().getText();
        Assert.assertEquals(currentView, viewNameText, "Created view is not displayed in the view list");
        log.info("Test Case Passed: View edited and verified.");
    }

    @Test
    public void verifyMergeAccountsFunctionality(){
        logInSalesForceNoAuth();
        goToAccountsTab();
        WebElement mergeAcc = driver.findElement(By.xpath("//a[contains(text(),'Merge Accounts')]"));
        click(mergeAcc,"Merge Accounts Link");
        WebElement findAccField = driver.findElement(By.id("srch"));
        sendText(findAccField,"ABCAccount","Find Accounts Field");
        WebElement findAccBtn = driver.findElement(By.name("srchbutton"));
        click(findAccBtn,"Find Accounts Button");
        waitForVisibility(By.className("bRelatedList"));
        List<WebElement> accountsList = driver.findElements(By.xpath("//table[@class='list']/tbody/tr[td]"));
        int selectionCount = 0;
        final int MAX_SELECTIONS = 2;
        for (WebElement acc : accountsList) {
            if (selectionCount >= MAX_SELECTIONS) {
                break; // Exit the loop immediately
            }
            WebElement checkbox = acc.findElement(By.xpath(".//input[@type='checkbox']"));
            if (checkbox.isSelected()) {
                selectionCount++;
                log.info("Accounts to merge were already selected. Count: " + selectionCount);
            } else {
                checkbox.click();
                selectionCount++;
            }
        }
        log.info("Selected " + selectionCount + " accounts for merging.");
        WebElement nextBtn = driver.findElement(By.xpath("//div[@class='pbBottomButtons']//input[@title='Next']"));
        click(nextBtn,"Next");
        String mergeMyAccPage = "Merge My Accounts ~ Salesforce - Developer Edition";
        validatePageTitle(mergeMyAccPage);
        WebElement mergeBtn = driver.findElement(By.xpath("//div[@class='pbBottomButtons']//input[@value=' Merge ']"));
        click(mergeBtn,"Merge");
        Assert.assertTrue(isAlertPresent(), "The Merge confirmation alert did not appear");
        driver.switchTo().alert().accept();
        log.info("Merge account confirmation was displayed and accepted successfully.");
        validatePageTitle("Accounts: Home ~ Salesforce - Developer Edition");
        log.info("Testcase Passed: Accounts merged successfully.");
    }

    @Test
    public void verifyAccountsReportsFunctionality(){
        logInSalesForceNoAuth();
        goToAccountsTab();
        WebElement lastActivity = driver.findElement(By.xpath("//a[contains(text(),'Accounts with last activity > 30 days')]"));
        click(lastActivity,"Accounts with last activity > 30 days link ");
        String expectedReportPage = "Unsaved Report ~ Salesforce - Developer Edition";
        validatePageTitle(expectedReportPage);
        WebElement dateField = waitForElementToBeClickable(driver.findElement(By.id("ext-gen20")));
        click(dateField,"Date Field");
        WebElement createdDate = driver.findElement(By.xpath("//div[contains(text(),'Created Date')]"));
        click(createdDate,"Create Date Field");
        // --- Dynamic Date Generation for testing ---
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy"); // 1. Define the required date format (Salesforce typically uses MM/dd/yyyy)
        LocalDate today = LocalDate.now(); // 2. Get today's date
        String todayDateString = today.format(formatter); // 3. Format today's date into the required string format
        WebElement startDate =  driver.findElement(By.name("startDate"));
        sendText(startDate,todayDateString,"Start Date");
        WebElement endDate = driver.findElement(By.name("endDate"));
        sendText(endDate,todayDateString,"End Date");
        WebElement save = driver.findElement(By.id("ext-gen50"));
        click(save,"Save Button");
        WebElement reportName =  driver.findElement(By.name("reportName"));
        String reportNameText = "ReportName" + System.currentTimeMillis();
        sendText(reportName,reportNameText,"Report Name");
        WebElement reportUniName =  waitForElement(driver.findElement(By.name("reportDevName")));
        reportUniName.clear();
        sendText(reportUniName,"","Report Unique Name");
        reportUniName.sendKeys(Keys.TAB); // Press Tab to move focus
        applySmallPause(1000); // Small pause to allow any dynamic changes to occur after tabbing out of the field
        WebElement saveAndRun = waitForElementToBeClickable(driver.findElement(By.id("dlgSaveAndRun")));
        click(saveAndRun,"Save and Run Button");
        By stateCountryPopUp = By.id("stateCountryPicklistWarningX");
        if (isElementPresent(stateCountryPopUp, 5)) { // 5 second quick check
            WebElement popUp = waitForElementToBeClickable(stateCountryPopUp);
            click(popUp, "State/Country Picklist Warning Popup");
            log.info("Handled State/Country Picklist Warning popup.");
        } else {
            log.warn("No State/Country Picklist Warning popup appeared.");
        }
        Assert.assertTrue(waitForTitleToContain(reportNameText), "FAIL: Report page failed to load!");
        log.info("Successfully navigated to report page");
        String expectedFinalPage = reportNameText + " ~ Salesforce - Developer Edition";
        validatePageTitle(expectedFinalPage);
    }
}
