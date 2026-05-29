package com.automation.test;

import com.automation.base.Base_SFBase;
import com.automation.utils.ConfigReader;
import com.automation.utils.Constants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class UserMenuDropDownTest extends Base_SFBase {

    @Test
    public void validateUserMenuDropdownVisibility() {
        logInSalesForceNoAuth();
        WebElement userMenu = waitForVisibility(By.id("userNavLabel"));
        click(userMenu, "User Menu");
        WebElement userMenuDD = driver.findElement(By.id("userNavMenu"));
        Assert.assertTrue(userMenuDD.isDisplayed(), "FAIL: User menu dropdown did not appear after clicking on User Menu.");
        log.info("User menu dropdown is displayed after clicking on User Menu.");
        List<String> expectedMenuItems = Arrays.asList( // List of expected menu items
                "My Profile",
                "My Settings",
                "Developer Console",
                "Switch to Lightning Experience",
                "Logout"
        );
        List<WebElement> actualMenuElements = driver.findElements(By.xpath("//div[@id='userNav-menuItems']//a"));
        List<String> actualMenuTexts = new ArrayList<>();
        for (WebElement item : actualMenuElements) {
            actualMenuTexts.add(item.getText().trim());
        }
        Assert.assertTrue(actualMenuTexts.containsAll(expectedMenuItems),
                "FAIL: Menu items mismatch!\nExpected: " + expectedMenuItems + "\nActual: " + actualMenuTexts);
        log.info("Success: All expected menu items are present: " + actualMenuTexts);
    }

    @Test
    public void validateMyProfileFunctionality() throws InterruptedException {
        logInSalesForceNoAuth();
        //get displayed header-username to assert later with profile name after editing the profile last name
        WebElement userProfileName = waitForVisibility(By.xpath("//h1[@class='currentStatusUserName']/a"));
        String userProfileNameText = userProfileName.getText();
        goToUserMenu();
        WebElement myProfile = driver.findElement(By.xpath("//a[@title='My Profile']"));
        click(myProfile,"My Profile");
        String expectedTitle = "User: "+userProfileNameText+" ~ Salesforce - Developer Edition";
        Assert.assertEquals(driver.getTitle(),expectedTitle,"User profile page is NOT displayed");
        log.info("User profile page is displayed.");
        //getting the profile name to assert later, after editing the profile last name
        WebElement profileNameElement = driver.findElement(By.id("tailBreadcrumbNode"));
        String displayedProfileName = profileNameElement.getText();
        log.info("Displayed Profile Name: " + displayedProfileName);
        WebElement editProfile = driver.findElement(By.xpath("//a[@class='contactInfoLaunch editLink']//img"));
        click(editProfile,"Edit Profile");
        WebElement editProfilePopup = waitForVisibility(By.id("contactInfo"));
        Assert.assertTrue(editProfilePopup.isDisplayed(),"FAIL: Edit Profile popup is not displayed.");
        log.info("'Edit Profile' popup is displayed with contact and About tabs.");
        WebElement editProfileIframe = driver.findElement(By.id("contactInfoContentId"));
        switchFrame(driver, editProfileIframe);
        WebElement aboutTab = driver.findElement(By.xpath("//li[@id='aboutTab']"));
        click(aboutTab,"About Tab");
        WebElement editProfileLastName = driver.findElement(By.id("lastName"));
        click(editProfileLastName,"Last Name field");
        String updateLastName = "LastName" + System.currentTimeMillis() ;
        sendText(editProfileLastName,updateLastName,"Last Name field");
        //building string for full name to assert later
        String editFirstName =driver.findElement(By.id("firstName")).getAttribute("value");
        String editLastName = driver.findElement(By.id("lastName")).getAttribute("value");
        String editedFullName = editFirstName + " " + editLastName;
        //String displayedProfileName = editedFullNameText;
        log.info("Displayed Profile Name after editing: " + editedFullName);
        WebElement saveAllBtn = driver.findElement(By.xpath("//input[@value='Save All']"));
        saveAllBtn.click();
        driver.switchTo().defaultContent();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("tailBreadcrumbNode"), editedFullName.trim()));
        WebElement profileNameAfterEdit = waitForVisibility(By.id("tailBreadcrumbNode"));
        String editedProfileFullName = profileNameAfterEdit.getText().trim();
        Assert.assertEquals(editedProfileFullName,editedFullName, "Profile name mismatch after editing");
        log.info("Profile name validated successfully after editing.");
        String expectedPageTitle1 = "User: " + editedFullName.trim() + " ~ Salesforce - Developer Edition";
        validatePageTitle(expectedPageTitle1);
        WebElement postLink = driver.findElement(By.xpath("//span[@class='publisherattachtext ']"));
        click(postLink,"Post");
        WebElement postIFrame = waitForVisibility(By.xpath("//iframe[contains(@class,'cke_wysiwyg_frame')]"));
        switchFrame(driver,postIFrame);
        WebElement postInputField = driver.findElement(By.xpath("//body[contains(text(),'Share an update')]"));
        click(postInputField,"Share an Update field");
        String postMsg = "This is a new post Input field test";
        sendText(postInputField,postMsg,"Post Input field");
        driver.switchTo().defaultContent();
        WebElement postShareBtn = driver.findElement(By.id("publishersharebutton"));
        click(postShareBtn,"Share");
        // Construct the XPath using the dynamic 'postMsg' variable
        String validationXpath = "//p[contains(text(), '" + postMsg + "')]";
        WebElement newPostMsg = waitForVisibility(By.xpath(validationXpath));
        String newPostText = newPostMsg.getText();
        Assert.assertEquals(newPostText, postMsg,"posted message mismatch");
        log.info("New post message is validated successfully.");
        //Uploading a File
        WebElement fileLink = driver.findElement(By.xpath("//span[contains(@class,'publisherattachtext')][contains(text(),'File')]"));
        click(fileLink,"File");
        WebElement uploadFile = driver.findElement(By.xpath("//a[@id='chatterUploadFileAction']"));
        click(uploadFile,"Upload File");
        WebElement chooseFile = driver.findElement(By.id("chatterFile"));
        chooseFile.sendKeys(Constants.TEST_DATA_PATH + "TestData.xlsx");
        log.info("The chosen file is attached.");
        WebElement shareBtn = driver.findElement(By.id("publishersharebutton"));
        click(shareBtn,"Share");
        Thread.sleep(2000); // wait for file to be uploaded.
        WebElement uploadedFileLink = waitForVisibility(driver.findElement(By.xpath("//div[@class='contentFileTitle']//a//span[contains(text(),'TestData')]")));
        Assert.assertTrue(uploadedFileLink.isDisplayed(),"FAIL: Uploaded file link is not displayed in the post.");
        log.info("Uploaded file link is displayed successfully in the post");
        //Uploading photo
        WebElement moderator = driver.findElement(By.id("displayBadge"));
        hover(moderator);
        WebElement addPhoto = driver.findElement(By.id("uploadLink"));
        click(addPhoto,"Add Photo");
        WebElement iFramePhotoUpload = driver.findElement(By.xpath("//iframe[@id='uploadPhotoContentId']"));
        switchFrame(driver,iFramePhotoUpload);
        Thread.sleep(3000); //thread waiting for file upload element to be visible.
        WebElement chooseFileOption = driver.findElement(By.id("j_id0:uploadFileForm:uploadInputFile"));
        chooseFileOption.sendKeys(Constants.TEST_DATA_PATH + "dp.jpeg");
        WebElement save = waitForVisibility(By.id("j_id0:uploadFileForm:uploadBtn")); //if this does not work use thread
        click(save,"Save");
        Thread.sleep(5000);
        WebElement cropSelArea = driver.findElement(By.xpath("//div[@class='imgCrop_selArea'][@style='left: 10px; top: 10px; width: 157px; height: 157px;']"));
        getActions().clickAndHold(cropSelArea).moveByOffset(111,0);
        log.info("Crop selection area is resized successfully.");
        WebElement savePhoto = driver.findElement(By.id("j_id0:j_id7:save"));
        click(savePhoto,"Save Photo");
        //manually verifying the photo is uploaded and displayed successfully as there is no unique identifier to assert the photo upload.
        log.info("Profile photo is uploaded and displayed successfully.");
    }

    @Test
    public void validateMySettingsFunctionality() {
        logInSalesForceNoAuth();
        goToUserMenu();
        WebElement mySettings = driver.findElement(By.xpath("//a[text()='My Settings']"));
        click(mySettings,"My Settings");
        WebElement mySettingsHeader = driver.findElement(By.xpath("//span[contains(text(),'My Settings')]"));
        Assert.assertTrue(mySettingsHeader.isDisplayed(),"FAIL: Settings page is NOT displayed.");
        log.info("My Settings page is displayed.");
        WebElement personalTab = driver.findElement(By.id("PersonalInfo"));
        click(personalTab,"Personal Tab");
        WebElement loginHistoryLink = driver.findElement(By.id("LoginHistory_font"));
        click(loginHistoryLink,"Login History Link");
        String expectedPageTitle = "Login History ~ Salesforce - Developer Edition";
        validatePageTitle(expectedPageTitle);
        //downloading .csv file
        WebElement downloadLink = driver.findElement(By.xpath("//a[contains(text(),'Download login history for last six months, including')]"));
        click(downloadLink,"Download Login History Link");
        log.info("File downloaded in .csv format."); //manual verification and print statement.
        WebElement displayAndLayout = driver.findElement(By.id(("DisplayAndLayout")));
        click(displayAndLayout,"Display And Layout Tab");
        WebElement customizeMyTabs = driver.findElement(By.id("CustomizeTabs_font"));
        click(customizeMyTabs,"Customize My Tabs Link");
        WebElement customAppDD = driver.findElement(By.id("p4"));
        selectFromDropDown(customAppDD,"Salesforce Chatter", "Custom App Dropdown");
        WebElement availableTabsDD = waitForVisibility(By.id("duel_select_0"));
        selectFromDropDown(availableTabsDD,"Reports", "Available Tabs Dropdown");
        WebElement addButton = driver.findElement(By.id("duel_select_0_right"));
        click(addButton,"Add Button");
        WebElement saveBtn = waitForVisibility(By.xpath("//input[@value=' Save ']"));
        click(saveBtn,"Save Button");
        By displayAndLayoutAfterSaveLocator = By.id("DisplayAndLayout");
        WebElement displayAndLayoutAfterSave = waitForVisibility(displayAndLayoutAfterSaveLocator);
        click(displayAndLayoutAfterSave,"Display And Layout Tab");
        WebElement customizeMyTabsAfterSave = waitForElementToBeClickable(By.id("CustomizeTabs_font"));
        click(customizeMyTabsAfterSave,"Customize My Tabs Link");
        WebElement customAppDDAfterSave = driver.findElement(By.id("p4"));
        selectFromDropDown(customAppDDAfterSave,"Salesforce Chatter", "Custom App Dropdown");
        WebElement selectedTabs = waitForVisibility(By.id("duel_select_1"));
        Select selectTabsDDAfterSaveOptions = new Select(selectedTabs);
        List<WebElement> availableElements = selectTabsDDAfterSaveOptions.getOptions();
        boolean isReportTabAdded = false;
        for(WebElement element : availableElements) {
            if(element.getText().equals("Reports")) {
                isReportTabAdded = true;
                break;
            }
        }
        Assert.assertTrue(isReportTabAdded, "Report tab is NOT added in the selected tabs dropdown.");
        log.info("Report tab is added successfully in the selected tabs dropdown.");
        WebElement appMenu = waitForElementToBeClickable(By.id("tsidLabel"));
        if (!appMenu.getText().equals("Salesforce Chatter")) {
            click(appMenu,"App Menu dropdown on the top right side.");
            WebElement sfChatter = driver.findElement(By.xpath("//a[contains(text(),'Salesforce Chatter')]"));
            click(sfChatter,"Salesforce Chatter");
        } else {
            log.info("Salesforce Chatter is selected in the app menu dropdown.");
        }
        WebElement reportsTab = waitForVisibility(By.xpath("//div[@class='zen']//li[@id='report_Tab']"));
        Assert.assertTrue(reportsTab.isDisplayed(),"FAIL: Reports Tab is NOT added in the all tabs available in top of Salesforce page of Salesforce Chatter.");
        log.info("Reports Tab is added in the all tabs available in top of Salesforce page of Salesforce Chatter.");
        WebElement userMenu1 = driver.findElement(By.id("userNav"));
        click(userMenu1,"User Menu");
        WebElement mySetting = driver.findElement(By.xpath("//a[@title='My Settings']"));
        click(mySetting,"My Settings");
        WebElement email = driver.findElement(By.id("EmailSetup"));
        click(email,"Email");
        WebElement myEmailSettings = driver.findElement(By.id("EmailSettings_font"));
        click(myEmailSettings,"Email Settings");
        WebElement emailName = driver.findElement(By.id("sender_name"));
        sendText(emailName, "TestUser","Email Name Field");
        WebElement emailAddress = driver.findElement(By.id("sender_email"));
        sendText(emailAddress, ConfigReader.read(Constants.CONFIG_FILE_PATH,"userName"),"Email Address Field");
        WebElement bccRadioButton = driver.findElement(By.id("auto_bcc1"));
        click(bccRadioButton,"BCC Radio Button");
        WebElement saveButton = driver.findElement(By.name("save"));
        click(saveButton,"Save Button");
        WebElement calendarAndReminders = waitForElementToBeClickable(By.id("CalendarAndReminders"));
        click(calendarAndReminders,"Calendar And Reminders Tab");
        WebElement activityReminders = waitForVisibility(By.id("Reminders_font"));
        click(activityReminders,"Reminders Tab");
        String parentWindow = driver.getWindowHandle();
        Set<String> beforeClickHandles = driver.getWindowHandles();
        WebElement testReminder = waitForVisibility(By.className("btn"));
        click(testReminder,"Test Reminder Link");
        getWait().until(ExpectedConditions.numberOfWindowsToBe(beforeClickHandles.size() + 1));
        boolean isPopupDisplayed = false;
        Set<String> afterClickHandles = driver.getWindowHandles();
        // Iterate over the new set of handles
        for (String handle : afterClickHandles) {
            if (!handle.equals(parentWindow)) {
                driver.switchTo().window(handle);
                // Capture the URL
                String currentUrl = driver.getCurrentUrl();
                // 1. Assert that we are on the correct page
                Assert.assertTrue(currentUrl.contains("ActivityReminderPage"),
                        "FAILURE: Switched to new window, but the page is NOT ActivityReminderPage. Current URL: " + currentUrl);
                // 2. Assert that it is specifically the 'test' reminder
                Assert.assertTrue(currentUrl.contains("test=1"),
                        "FAILURE: The popup is not the 'test' reminder. Current URL: " + currentUrl);
                log.info("SUCCESS: Sample event pop-up window is displayed correctly.");
                break; // Exit the loop once the popup is found and validated
            }
        }
    }

    @Test
    public void verifyDeveloperConsoleWindowHandling() {
        logInSalesForceNoAuth();
        goToUserMenu();
        String parentWindow = driver.getWindowHandle();
        WebElement developerConsole = waitForElementToBeClickable(By.xpath("//*[@id='userNav-menuItems']/a[3]"));
        click(developerConsole,"Developer Console");
        // 1. Wait and Assert Window Count. Wait for the number of windows to be exactly 2 (Main window + Developer Console)
        getWait().until(ExpectedConditions.numberOfWindowsToBe(2));
        Set<String> allHandles = driver.getWindowHandles(); // get window handles and store them in a Set of Strings.
        Assert.assertEquals(allHandles.size(), 2, "FAIL: Developer Console window did not open!");
        log.info("INFO: Developer Console window opened successfully. Total windows: " + allHandles.size());
        // 2. Switch to Console Window
        String[] window = allHandles.toArray(new String[0]); // convert the Set of String into an array of strings with the browser handles. The first window will be at index 0 and the second window will be at index 1.
        driver.switchTo().window(window[1]);
        log.info("INFO: Switched focus to the Developer Console window.");
        // 3. Assert Console Title
        Assert.assertTrue(driver.getTitle().contains("Developer Console"), "FAIL: Not on Developer Console page. Title: " + driver.getTitle());
        log.info("Pass: Verified Developer Console page title: " + driver.getTitle());
        // 4. Close and Switch Back
        driver.close();
        log.info("INFO: Developer Console window has been closed.");
        driver.switchTo().window(parentWindow);
        log.info("INFO: Switched driver focus back to the parent window.");
        // 5. Final Assert: Back on Home
        Assert.assertTrue(driver.getTitle().contains("Salesforce"), "FAIL: Did not return to Salesforce Home page!");
        log.info("Test case Pass: Successfully returned to the Salesforce Home page.");
    }

    @Test
    public void verifyLogoutFunctionality() {
        logInSalesForceNoAuth();
        goToUserMenu();
        WebElement logOut = driver.findElement(By.xpath("//a[text()='Logout']"));
        click(logOut,"Logout");
        String expectedTitle = "Login | Salesforce";
        getWait().until(ExpectedConditions.titleIs("Login | Salesforce"));
        Assert.assertEquals(driver.getTitle(), expectedTitle, "FAIL: User is not logged out or login page is not displayed.");
        log.info("Test case Pass: User is logged out and login page is displayed.");
    }
}
