package com.automation.test;

import com.automation.base.Base_SFBase;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

import static com.automation.utils.PageInitializer.homePage;


public class RandomScenariosTest extends Base_SFBase {
    @Test
    public void validateUserNameDisplay() {
        logInSalesForceNoAuth();
        String expectedPageTitle = "Salesforce - Developer Edition";
        validatePageTitle(expectedPageTitle);
        WebElement homeTab = waitForElementToBeClickable(driver.findElement(By.id("home_Tab")));
        click(homeTab, "Home Tab");
        WebElement firstAndLastNameLink = waitForVisibility(By.xpath("//h1[@class='currentStatusUserName']//a"));
        String firstAndLastNameLinkText = firstAndLastNameLink.getText(); // get the text of the name.
        Assert.assertTrue(firstAndLastNameLink.isDisplayed(), "The User Name link was not displayed on the page!");
        click(firstAndLastNameLink, "First and Last Name Link");
        String userPageTitle = getPageTitle(); // Get User Page Title
        String expectedUserPageTitle = "User: " + firstAndLastNameLinkText + " ~ Salesforce - Developer Edition";
        Assert.assertEquals(userPageTitle, expectedUserPageTitle);
        log.info("Pass: User Page Title correctly shows as: " + userPageTitle);
        WebElement profileTab = waitForElement(driver.findElement(By.xpath("//div[@class='zen']//li[@id='UserProfile_Tab']")));
        String classAttribute = profileTab.getAttribute("class");
        Assert.assertTrue(classAttribute.contains("zen-active"), "The User Profile Tab is NOT selected.");
        log.info("Pass: The User Profile Tab is currently SELECTED indicating the current page is same as current User Page.");
    }
    
    @Test
    public void verifyUpdatedLastName() {
        logInSalesForceNoAuth();
        validatePageTitle("Salesforce - Developer Edition");
        WebElement homeTab = waitForElement(driver.findElement(By.id("home_Tab")),30);
        click(homeTab, "Home Tab");
        String firstAndLastNameLinkText = waitForVisibility(homePage.firstAndLastNameLink).getText();
        Assert.assertTrue(homePage.firstAndLastNameLink.isDisplayed(), "The User Name link was not displayed on the page!");
        click(homePage.firstAndLastNameLink, "First and Last Name Link");
        String userPageTitle = getPageTitle();
        String expectedUserPageTitle = "User: " + firstAndLastNameLinkText + " ~ Salesforce - Developer Edition";
        Assert.assertEquals(userPageTitle, expectedUserPageTitle);
        log.info("Pass: User Page Title correctly shows as: " + userPageTitle);
        WebElement editProfile = driver.findElement(By.xpath("//a[@class='contactInfoLaunch editLink']//img"));
        click(editProfile, "Edit Profile Icon");
        WebElement editProfilePopup = waitForVisibility(By.id("contactInfo"));
        Assert.assertTrue(editProfilePopup.isDisplayed(),"FAIL: Edit Profile popup is not displayed.");
        log.info("'Edit Profile' popup is displayed with contact and About tabs.");
        WebElement profileIframe = waitForVisibility(By.id("contactInfoContentId"));
        switchFrame(driver,profileIframe);
        WebElement contactTab = driver.findElement(By.id("contactTab"));
        String tabClass = contactTab.getAttribute("class");
        Assert.assertTrue(tabClass.contains("zen-current"), "The User Profile Tab is NOT selected.");
        log.info("Pass: Contact Tab is currently selected as expected.");
        WebElement aboutTab = driver.findElement(By.id("aboutTab"));
        click(aboutTab, "About Tab");
        WebElement lastNameField = driver.findElement(By.id("lastName"));
        String updatedLastName = "LastName";
        sendText(lastNameField, updatedLastName, "Last Name Field");
        WebElement saveAllButton = driver.findElement(By.xpath("//input[@value='Save All']"));
        click(saveAllButton, "Save All Button");
        boolean isClosed = getWait().until(ExpectedConditions.invisibilityOf(editProfilePopup));
        Assert.assertTrue(isClosed, "The Edit Profile popup did not close after clicking Save All!");
        log.info("The Edit Profile popup closed successfully after clicking Save All.");
        driver.switchTo().defaultContent();
        driver.navigate().refresh();
        getWait().until(ExpectedConditions.textToBePresentInElementLocated(
                By.id("tailBreadcrumbNode"), updatedLastName));
        WebElement profileHeaderName = waitForVisibility(By.id("tailBreadcrumbNode"));
        String actualFullName = profileHeaderName.getText().trim();
        Assert.assertTrue(actualFullName.contains(updatedLastName),"Fail: The main page header did NOT update with the new Last Name! Found: " + actualFullName);
        log.info("Pass: The main page header updated with the new Last Name: " + actualFullName);
        By userNavLabel = By.id("userNavLabel"); // User Menu Dropdown
        getWait().until(ExpectedConditions.textToBePresentInElementLocated(userNavLabel, updatedLastName));
        String actualUserMenuText = driver.findElement(userNavLabel).getText().trim();
        Assert.assertTrue(actualUserMenuText.contains(updatedLastName), "FAIL: Top-right User Menu mismatch! Expected: " + updatedLastName + " Found: " + actualUserMenuText);
        log.info("Pass: Top-right User Menu correctly updated with the new Last Name: " + actualUserMenuText);
        By mainPageHeaderLocator = By.id("tailBreadcrumbNode");
        getWait().until(ExpectedConditions.visibilityOfElementLocated(mainPageHeaderLocator));
        WebElement mainPageHeader = driver.findElement(mainPageHeaderLocator);
        String finalHeaderText = mainPageHeader.getText().trim();
        Assert.assertTrue(finalHeaderText.contains(updatedLastName), "FAIL: The main page header 'User: FirstName LastName' did not update! " + "Expected to find: " + updatedLastName + " but found: " + finalHeaderText);
        log.info("Pass: The main page header updated with the new Last Name: " + finalHeaderText);
        String finalTabTitle = getPageTitle(); // Get User Page Title
        Assert.assertTrue(finalTabTitle.contains(updatedLastName), "FAIL: The Browser Tab Title did not update! Found: " + finalTabTitle);
        log.info("Pass: The Browser Tab Title updated with the new Last Name: " + finalTabTitle);
    }

    @Test
    public void verifyAllTabsCustomizationFunctionality() {
        logInSalesForceNoAuth();
        validatePageTitle("Salesforce - Developer Edition");
        // Additional --  Baseline: Get a list of displayed tabs in the tab bar to validate later.
        List<WebElement> tabs = driver.findElements(By.xpath("//ul[@id='tabBar']//li"));
        List<String> tabNames = tabs.stream()
                .map(tab -> tab.getText().trim())// Convert to text and trim spaces
                .filter(name -> !name.isBlank())// ONLY keep strings that are NOT empty OR just spaces
                .toList();
        WebElement allTabs = waitForElementToBeClickable(driver.findElement(By.id("AllTab_Tab"))); // Click on All Tabs icon
        click(allTabs, "All Tabs");
        String allTabsPageTitle = "All Tabs ~ Salesforce - Developer Edition"; // All Tabs Page Title
        validatePageTitle(allTabsPageTitle); // Validating All Tabs Page Title
        WebElement customizeMyTabs = waitForElementToBeClickable(driver.findElement(By.name("customize")));
        click(customizeMyTabs, "Customize My Tabs");
        String customizeMyTabsPageTitle = "Customize My Tabs ~ Salesforce - Developer Edition"; // Customize My Tabs Page Title
        validatePageTitle(customizeMyTabsPageTitle); // Validating Customize My Tabs Page Title
        WebElement selectedTabs = waitForElementToBeClickable(driver.findElement(By.id("duel_select_1")));
        String removedTab = selectFromDDByInt(selectedTabs,1,"Selected tabs"); // Capture the name of the tab at index 1 BEFORE selecting/removing it
        // Additional -- Verify the tab to be removed was actually present in the Baseline (main Tab Bar).
        boolean isTabInMainBar = tabNames.stream().anyMatch(name -> name.contains(removedTab));
        Assert.assertTrue(isTabInMainBar,
                "FAIL: The tab '" + removedTab + "' to be removed was NOT in the original tab list");
        WebElement removeBtn = waitForElementToBeClickable(driver.findElement(By.id("duel_select_0_left")));
        click(removeBtn, "Remove button"); // Click on the remove button to remove the selected tab
        //verify the tab is removed from Selected tabs section
        Select reSelect = new Select(waitForElement(driver.findElement(By.id("duel_select_1"))));
        boolean isTabRemoved = reSelect.getOptions().stream()
                .noneMatch(option -> option.getText().equals(removedTab));
        Assert.assertTrue(isTabRemoved, "FAIL: The tab '" + removedTab + "' was NOT removed from the selected list!");
        log.info("Pass: The tab '" + removedTab + "' was successfully removed from the selected list.");
        //Assert the removed tab is in the Available tabs section.
        WebElement availableTabs = waitForElement(driver.findElement(By.id("duel_select_0")));
        Select availableSelect = new Select(availableTabs);
        boolean isTabInAvailable = availableSelect.getOptions().stream()
                .anyMatch(option -> option.getText().equals(removedTab));
        Assert.assertTrue(isTabInAvailable,
                "FAIL: The tab '" + removedTab + "' was not found in the 'Available Tabs' list after removal!");
        log.info("Pass: The tab '" + removedTab + "' was found in the 'Available Tabs' list after removal.");
        WebElement saveBtn = waitForElementToBeClickable(driver.findElement(By.name("save")));
        click(saveBtn, "Save button"); // Click on Save button
        validatePageTitle(allTabsPageTitle); // Validating All Tabs Page Title after removing a tab.
        //validate the removed tab is not present in the main tab bar
        List<WebElement> tabsAfterRemoval = driver.findElements(By.xpath("//ul[@id='tabBar']//li"));
        boolean isTabPresent = tabsAfterRemoval.stream()
                .anyMatch(tab -> tab.getText().trim().contains(removedTab));
        Assert.assertFalse(isTabPresent,
                "FAIL: The removed tab '"+removedTab+"' is still exists in the main Tab Bar!");
        log.info("PASS: Verified that '"+removedTab+"' no longer reflects in the Tab Bar.");
        logoutFromSalesForce();
        loginToSalesForce();
        //validate the removed tab is not displayed in the tab bar after re-login
        List<WebElement> tabsAfterReLogin = driver.findElements(By.xpath("//ul[@id='tabBar']//li"));
        boolean isTabGone = tabsAfterReLogin.stream()
                .noneMatch(tab -> tab.getText().trim().contains(removedTab));
        Assert.assertTrue(isTabGone,
                "FAIL: The removed tab '"+removedTab+"' reappeared after Logout/Login! Persistence check failed.");
        log.info("PASS: The removed tab '"+removedTab+"' did NOT reappear in the Tab Bar after Logout/Login, confirming the change is persistent.");
    }

    @Test
    public void validateBlockingCalenderEventFunctionality(){
        logInSalesForceNoAuth();
        validatePageTitle("Salesforce - Developer Edition");
        WebElement homeTab = waitForVisibility(By.id("home_Tab"));
        click(homeTab,"Home Tab");
        validatePageTitle("Salesforce - Developer Edition");
        WebElement nameLink = waitForVisibility(By.xpath("//h1[@class='currentStatusUserName']/a"));
        String displayedNameLink = nameLink.getText().trim(); // Get the logged user's name
        Assert.assertFalse(displayedNameLink.isEmpty(), "User name link is empty!");
        log.info("User name '" + displayedNameLink + "' is displayed as a link on the Home page!");
        Assert.assertNotNull(homePage.dateLink.getAttribute("href"), "The date is NOT a clickable link!");
        log.info("The date is displayed as a clickable link on the Home page!");
        String dateText = homePage.dateLink.getText().trim(); // Get the date text from the UI
        //Generate Today's Date/expected date in the specific format: EEEE MMMM d, yyyy
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE MMMM d, yyyy", Locale.ENGLISH);
        String expectedDateText = LocalDate.now().format(formatter); // Get today's date in the expected format
        Assert.assertEquals(dateText,expectedDateText,"The date displayed on the Home page is incorrect!");
        log.info("Current date is correctly displayed on the Home page in the expected format: " + dateText);
        click(homePage.dateLink,"Date Link");
        String expectedCalendarPageTitle = "Calendar for " + displayedNameLink + " ~ Salesforce - Developer Edition"; // Calendar Page Title
        validatePageTitle(expectedCalendarPageTitle); // Validating Calendar Page Title
        WebElement link8PM = waitForVisibility(By.xpath("//a[contains(text(),'8:00 PM')]"));
        click(link8PM,"8PM Link"); // Click on 8:00 PM link
        String newEventPageTitle = "Calendar: New Event ~ Salesforce - Developer Edition"; // New Event Page Title
        validatePageTitle(newEventPageTitle); // Validating New Event Page Title
        //The cursor should be at the Subject field.
        WebElement subjectField = waitForVisibility(By.id("evt5"));
        // Get the element that currently has the cursor focus
        WebElement activeElement = driver.switchTo().activeElement();
        // Compare the two
        Assert.assertEquals(activeElement, subjectField, "The cursor is NOT in the Subject field by default!");
        log.info("The 'Calendar: New Event' page is displayed with the cursor in the Subject field by default!");
        //Before clicking on the Subject combo icon, get the current window handle
        String parentWindow = driver.getWindowHandle();
        WebElement subjectComboIcon = waitForVisibility(By.className("comboboxIcon"));
        click(subjectComboIcon,"Subject Combo icon"); // Click on the Subject combo icon
        // Wait for the pop-iup(new window) to appear and switch to it
        getWait().until(d->d.getWindowHandles().size()>1); // Wait until there are 2 windows
        // Switch to the new window that opened
        for (String windowHandle : driver.getWindowHandles()) {
            if (!windowHandle.equals(parentWindow)) {
                driver.switchTo().window(windowHandle);
                break;
            }
        }
        getWait().until(ExpectedConditions.titleContains("ComboBox")); // Wait until the title contains 'ComboBox'
        //Now the driver is in the new window
        Assert.assertTrue(driver.getTitle().contains("ComboBox"),"The ComboBox pop-up did not open!");
        log.info("The Subject combo box pop-up is displayed successfully in a new window!");
        // In the new window, select 'Other' as the Subject
        WebElement others = waitForVisibility(By.xpath("//a[text()='Other']"));
        click(others,"Others");
        // Verify the popup is closed by waiting for the window count to return to 1
        getWait().until(d->d.getWindowHandles().size()==1); // Wait until only 1 window is present (the pop-up is closed)
        log.info("The Subject combo box pop-up is closed after selecting 'Other'!");
        // Switch back to the parent window
        driver.switchTo().window(parentWindow);
        // Verify the 'Other' value was successfully passed back to the Subject field
        String subjectValue = subjectField.getAttribute("value").trim();
        Assert.assertEquals(subjectValue,"Other","The Subject field was not populated with 'Other'!");
        log.info("The Subject field is populated with 'Other' after selecting it from the combo box pop-up!");
        WebElement endtimeField = waitForVisibility(By.id("EndDateTime_time"));
        String defaultEndTimeValue = endtimeField.getAttribute("value").trim();
        click(endtimeField,"End Time field"); // Click on End Time field to open the dropdown
        //Drop down should be displayed with time starting from 9:00 PM till 11:30 PM.
        WebElement endTimeDD = waitForVisibility(By.id("simpleTimePicker")); // Wait for the dropdown container to be visible
        Assert.assertTrue(endTimeDD.isDisplayed(),"The End Time dropdown is not displayed!");
        log.info("The End Time dropdown is displayed successfully after clicking on the End Time field!");
        // Capture all individual time entries
        List<WebElement> timeOptions = driver.findElements(By.xpath("//div[@id='simpleTimePicker']//div[contains(@class, 'simpleHour')]"));
        //Convert WebElements to Strings
        List<String> availableTimes = timeOptions.stream()
                .map(WebElement::getText)
                .map(String::trim)
                .filter(t -> !t.isBlank())
                .toList();
        // Filter the list starting from the Default End Time value (9:00 PM)
        List<String> filteredTimes = availableTimes.stream()
                .dropWhile(time -> !time.equals(defaultEndTimeValue))
                .toList();
        // Validate the START of the list. The first element of our filtered list should be the default
        Assert.assertEquals(filteredTimes.get(0), defaultEndTimeValue,
                "The dropdown should start with the default time: " + defaultEndTimeValue);
        // Validate the END of the list
        String lastTime = availableTimes.get(availableTimes.size() - 1);
        Assert.assertEquals(lastTime, "11:30 PM", "The dropdown should end at 11:30 PM!");
        // Click the 9:00 PM option to select it
        WebElement link9PM = waitForVisibility(By.xpath("//div[@class='hourPicker']//div[text()='9:00 PM']"));
        click(link9PM,"9PM Link");
        // Verify 9:00 PM is now populated in the End Time field
        String selectedEndTime = endtimeField.getAttribute("value").trim();
        Assert.assertEquals(selectedEndTime, "9:00 PM", "The End Time field was not populated with '9:00 PM'!");
        log.info("The End Time field is populated with '9:00 PM' after selecting it from the dropdown!");
        WebElement saveBtn = waitForVisibility(By.name("save"));
        click(saveBtn,"Save Button"); // Click on Save button
        validatePageTitle(expectedCalendarPageTitle); //'Calendar for FirstName LastName' page should be displayed
        WebElement eventLink = waitForVisibility(By.xpath("//div[@class='eventBlockDnD']//a[contains(.,'Other')]"));
        Assert.assertTrue(eventLink.isDisplayed(), "The 'Other' event link is not displayed!");
        // Verify it's a link (check for href)
        String href = eventLink.getAttribute("href");
        Assert.assertTrue(href !=null && !href.isEmpty() , "The 'Other' event is not displayed as a clickable link!");
        Assert.assertTrue(eventLink.isDisplayed(),"The event 'Other' was not created successfully!");
        log.info("Test case PASS: The event 'Other' was created and displayed as a link on the calendar!");
        //------ Cleanup: delete the created event to maintain test data integrity -----
        eventLink.click();
        waitForVisibility(By.name("del")).click(); // Click on Delete button
        boolean exists = !driver.findElements(By.xpath("//div[@class='eventBlockDnD']//a[contains(.,'Other')]")).isEmpty();
        Assert.assertFalse(exists, "CleanUp: The 'Other' event was NOT deleted successfully!");
        //log.info("CleanUp: The event 'Other' was deleted successfully!");
        //------ Cleanup end -----
    }

    @Test
    public void validateBlockCalenderEventWeeklyRecurrence(){
        logInSalesForceNoAuth();
        String homePageTitle = "Salesforce - Developer Edition";
        validatePageTitle(homePageTitle);
        WebElement homeTab = waitForVisibility(By.id("home_Tab"));
        click(homeTab,"Home Tab");
         //Home Page Title
        validatePageTitle(homePageTitle);
        WebElement nameLink = waitForVisibility(By.xpath("//h1[@class='currentStatusUserName']/a"));
        String displayedNameLink = nameLink.getText().trim(); // Get the logged user's name
        Assert.assertFalse(displayedNameLink.isEmpty(), "User name link is empty!");
        log.info("User name '" + displayedNameLink + "' is displayed as a link on the Home page!");
        Assert.assertNotNull(homePage.dateLink.getAttribute("href"), "The date is not a clickable link!");
        log.info("The date is displayed as a clickable link on the Home page!");
        String dateText = homePage.dateLink.getText().trim(); // Get the date text from the UI
        //Generate Today's Date/expected date in the specific format: EEEE MMMM d, yyyy
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE MMMM d, yyyy", Locale.ENGLISH);
        String expectedDateText = LocalDate.now().format(formatter); // Get today's date in the expected format
        Assert.assertEquals(dateText,expectedDateText,"The date displayed on the Home page is incorrect!");
        log.info("Current date is correctly displayed on the Home page in the expected format: " + dateText);
        click(homePage.dateLink,"Date Link");
        String expectedCalendarPageTitle = "Calendar for " + displayedNameLink + " ~ Salesforce - Developer Edition"; // Calendar Page Title
        validatePageTitle(expectedCalendarPageTitle); // Validating Calendar Page Title
        WebElement link4PM = waitForVisibility(By.xpath("//a[contains(text(),'4:00 PM')]")); // Click on 4:00 PM link
        click(link4PM,"4PM Link"); // click on 4PM link
        String newEventPageTitle = "Calendar: New Event ~ Salesforce - Developer Edition"; // New Event Page Title
        validatePageTitle(newEventPageTitle); // Validating New Event Page Title
        //The cursor should be at the Subject field.
        WebElement subjectField = waitForVisibility(By.id("evt5"));
        // Get the element that currently has the cursor focus
        WebElement activeElement = driver.switchTo().activeElement();
        // Compare the two
        Assert.assertEquals(activeElement, subjectField, "The cursor is NOT in the Subject field by default!");
        log.info("The 'Calendar: New Event' page is displayed with the cursor in the Subject field by default!");
        //get the current window handle before clicking on the Subject combo icon,
        String parentWindow = driver.getWindowHandle();
        WebElement subjectComboIcon = waitForVisibility(By.className("comboboxIcon"));
        click(subjectComboIcon,"Subject Combo icon"); // Click on the Subject combo icon
        // Wait for the pop-iup(new window) to appear and switch to it
        getWait().until(d->d.getWindowHandles().size()>1); // Wait until there are 2 windows
        // Switch to the new window that opened
        for (String windowHandle : driver.getWindowHandles()) {
            if (!windowHandle.equals(parentWindow)) {
                driver.switchTo().window(windowHandle);
                break;
            }
        }
        getWait().until(ExpectedConditions.titleContains("ComboBox")); // Wait until the title contains 'ComboBox'
        //Now the driver is in the new window
        Assert.assertTrue(driver.getTitle().contains("ComboBox"),"The ComboBox pop-up did not open!");
        log.info("The Subject combo box pop-up is displayed successfully in a new window!");
        // In the new window, select 'Other' as the Subject
        WebElement others = waitForVisibility(By.xpath("//a[text()='Other']"));
        click(others,"Others");
        // Verify the popup is closed by waiting for the window count to return to 1
        getWait().until(d->d.getWindowHandles().size()==1); // Wait until only 1 window is present (the pop-up is closed)
        log.info("The Subject combo box pop-up is successfully closed after selecting 'Other'!");
        // Switch back to the parent window
        driver.switchTo().window(parentWindow);
        // Verify the 'Other' value was successfully passed back to the Subject field
        String subjectValue = subjectField.getAttribute("value").trim();
        Assert.assertEquals(subjectValue,"Other","The Subject field was NOT populated with 'Other'!");
        log.info("The Subject field is populated with 'Other' after selecting it from the combo box pop-up!");
        WebElement endtimeField = waitForVisibility(By.id("EndDateTime_time"));
        click(endtimeField,"End Time field"); // Click on End Time field to open the dropdown
        //Drop down should be displayed with time starting from 12:00 AM  till 11:30 PM.
        waitForVisibility(By.id("simpleTimePicker")); // Wait for the dropdown container to be visible
        // Capture all individual time entries
        List<WebElement> timeOptions = driver.findElements(By.xpath("//div[@id='simpleTimePicker']//div[contains(@class, 'simpleHour')]"));
        //Convert WebElements to Strings
        List<String> availableTimes = timeOptions.stream()
                .map(WebElement::getText)
                .map(String::trim)
                .filter(t -> !t.isBlank())
                .toList();
        // Verify the full 24-hour range exists in the dropdown
        String firstSlot = availableTimes.get(0);
        String lastSlot = availableTimes.get(availableTimes.size() - 1);
        Assert.assertEquals(firstSlot, "12:00 AM", "Dropdown range start mismatch!");
        Assert.assertEquals(lastSlot, "11:30 PM", "Dropdown range end mismatch!");
        Assert.assertEquals(availableTimes.size(), 48, "The dropdown should contain all 48 half-hour slots!"); // optional additional check to ensure all expected slots are present
        log.info("The End Time dropdown contains the full 24-hour range in half-hour increments, starting from " + firstSlot + " to " + lastSlot);
        // Select the desired end time (7:00 PM)
        // Note: We use the 'dot' in XPath for maximum compatibility with nested spans
        WebElement link7PM = waitForVisibility(By.xpath("//div[@class='hourPicker']//div[contains(.,'7:00 PM')]"));
        click(link7PM,"7PM link");// Click on the '7:00 PM' option in the dropdown
        // Verify the selection was successful
        String selectedEndTime = endtimeField.getAttribute("value").trim();
        Assert.assertEquals(selectedEndTime, "7:00 PM", "The End Time field did not update!");
        log.info("The End Time field is updated to '7:00 PM' after selecting it from the dropdown!");
        WebElement recurrenceCheckbox = waitForVisibility(By.name("IsRecurrence"));
        if (!recurrenceCheckbox.isSelected()) {
            recurrenceCheckbox.click(); // Check the Recurrence checkbox
        }
        // Verify the Recurrence fields is checked.
        Assert.assertTrue(recurrenceCheckbox.isSelected(), "The Recurrence checkbox is NOT selected!");
        log.info("The Recurrence checkbox is selected successfully!");
        // Verify 'Frequency', 'Start Date', 'End Date' sections should be displayed.
        Assert.assertTrue(waitForVisibility(By.className("recurrenceTable")).isDisplayed(), "The 'Frequency' section is NOT displayed!");
        Assert.assertTrue(waitForVisibility(By.id("RecurrenceStartDateTime")).isDisplayed(), "The 'Start Date' section is NOT displayed!");
        Assert.assertTrue(waitForVisibility(By.id("RecurrenceEndDateOnly")).isDisplayed(), "The 'End Date' section is NOT displayed!");
        log.info("'Frequency', 'Start Date', and 'End Date' sections are displayed successfully after checking the Recurrence checkbox!");
        WebElement weekly = driver.findElement(By.id("rectypeftw")); // Select 'Weekly' option
        click(weekly,"Weekly radio button");
        // Verify the 'Weekly' option is selected.
        Assert.assertTrue(weekly.isSelected(), "The 'Weekly' option is NOT selected!");
        log.info("The 'Weekly' option is selected successfully!");
        // Verify 'Recur every 1 week(s)' is set by default
        WebElement recurEvery = driver.findElement(By.id("wi"));
        Assert.assertEquals(recurEvery.getAttribute("value"), "1", "The default 'Recur every' value should be 1!");
        log.info("The default 'Recurs every' value is set to 1 successfully!");
        // Current day of the week should be checked by default. Ex:Thursday
        String today = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL,Locale.ENGLISH); // Get today's day of the week (e.g., "Tuesday")
        String dayCBXpath = "//label[text()='"+ today + "']/preceding-sibling::input[1]"; // (** Notes at the end.) Construct the XPath to locate the checkbox for the current day of the week (e.g., "//label[text()='Tuesday']")
        WebElement dayCheckbox = driver.findElement(By.xpath(dayCBXpath)); // Locate the checkbox for the current day
        Assert.assertTrue(dayCheckbox.isSelected(), "The 'Day' option is NOT selected!"); // Verify the checkbox for the current day of the week is selected
        log.info("The checkbox for the current day of the week (" + today + ") is selected by default!");
        //Click on the 'End Date' field and select 2 weeks from then.
        String recurrenceEndDate = LocalDate.now().plusWeeks(2).format(DateTimeFormatter.ofPattern("M/d/yyyy")); // Calculate the date 2 weeks from now and format it as M/d/yyyy
        WebElement endDateField = driver.findElement(By.id("RecurrenceEndDateOnly"));
        click(endDateField,"End Date field");
        sendText(endDateField,recurrenceEndDate,"End Date field"); // Enter the calculated end date into the 'End Date' field
        endDateField.sendKeys(Keys.TAB); // Press TAB to close the date picker popup and "commit" the change
        // Verify the selected date is populated in the 'End Date' field and the date picker popup is closed.
        String selectedEndDate = endDateField.getAttribute("value").trim();
        Assert.assertEquals(selectedEndDate, recurrenceEndDate, "The 'End Date' field did not update with the selected date!");
        log.info("The 'End Date' field is updated to '" + selectedEndDate + "' after entering the date.");
        WebElement saveBtn = waitForVisibility(By.name("save"));
        click(saveBtn,"Save Button"); // Click on Save button to save the event
        //The 'Calendar for FirstName LastName' page should be displayed with 'Other' event in the time slot 4:00PM to 7:00PM, as a link.
        validatePageTitle(expectedCalendarPageTitle); // Validating Calendar Page Title after saving the event
        By eventLocator = By.xpath("//tbody[@id='calTableBody']//td[@class='fixedTable']//a[contains(text(),'4:00')]/ancestor::td/following-sibling::td//a[contains(.,'Other')]");
        WebElement eventLink = waitForVisibility(eventLocator);
        String href = eventLink.getAttribute("href");
        Assert.assertTrue(eventLink.isDisplayed(), "The 'Other' event link is not displayed in the 4:00 PM slot!");
        Assert.assertNotNull(href, "The 'Other' event is not a clickable link!");
        log.info("The 'Other' event is displayed as a clickable link in the 4:00 PM slot on the calendar!");
        // Verify the event is displayed in the Month view.
        WebElement monthView = waitForVisibility(By.xpath("//a[@title='Month View']/img"));
        click(monthView,"Month View");
        //The 'Calendar for FirstName LastName - Month View' page should be displayed.
        String mothViewPageTitle = "Calendar for " + displayedNameLink + " - Month View ~ Salesforce - Developer Edition"; // Month View Calendar Page Title
        validatePageTitle(mothViewPageTitle); // Validating Month View Calendar Page Title
        //Current date and a week from current date should have the 'Other' event blocked as a link.
        // 1. Calculate the day of the month for Today and 7 days from now
        String dayToday = String.valueOf(LocalDate.now().getDayOfMonth());
        String dayOneWeekOut = String.valueOf(LocalDate.now().plusWeeks(1).getDayOfMonth());
        String dayTwoWeeksOut = String.valueOf(LocalDate.now().plusWeeks(2).getDayOfMonth());
        log.info("dayToday: " + dayToday);
        log.info("dayOneWeekOut: " + dayOneWeekOut);
        log.info("dayTwoWeeksOut: " + dayTwoWeeksOut);
        //Current date and a week from current date should have the 'Other' event blocked as a link.
        //String[] daysToVerify = {dayToday, dayOneWeekOut, dayTwoWeeksOut};
        String[] daysToVerify = {dayToday, dayOneWeekOut}; // Since the calendar may not show the 2-weeks-out date if it's in the next month, we will verify only Today and 1 week out dates to ensure the test is robust across different months.
        for (String day : daysToVerify) {
            By monthViewEventLocator = By.xpath("//table[@class='calendarMonthView secondaryPalette']//td[.//a[text()='" + day + "']]//a[contains(.,'Other')]");
            WebElement monthEvent = waitForVisibility(monthViewEventLocator);
            Assert.assertTrue(monthEvent.isDisplayed(), "The 'Other' event link is not displayed in the Month view for day: " + day);
            Assert.assertNotNull(monthEvent.getAttribute("href"), "Event on Day " + day + " is not a clickable link!");
        }
        log.info("Testcase PASS: The event 'Other' was created and displayed as a link on the calendar!");
        //------ Cleanup: delete the created event to maintain test data integrity -----
        By todayEvent = By.xpath("//table[@class='calendarMonthView secondaryPalette']//td[.//a[text()='" + dayToday + "']]//a[contains(.,'Other')]");
        waitForVisibility(todayEvent).click();
        waitForVisibility(By.xpath("//div[@class='miniTab secondaryPalette']//a[text()='View Series']")).click();
        //waitForElementToBeClickable(By.xpath("//div[@class='pbHeader']//td[@id='topButtonRow']//input[@name='del']")).click();
        waitForVisibility(By.xpath("//td[@id='topButtonRow']//input[@value='Delete Series']")).click();
        getWait().until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept();
        boolean isClean = driver.findElements(todayEvent).isEmpty();
        Assert.assertTrue(isClean, "Cleanup failed! The 'Other' event still exists on the calendar.");
        //log.info("CleanUp: The event 'Other' was deleted successfully!");
        //------ Cleanup end -----*/
    }
}
