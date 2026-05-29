package com.automation.utils;

import com.automation.base.GlobalBase;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestUtils extends GlobalBase {

    private static final Logger logger = LogManager.getLogger(TestUtils.class);

    // --- ELEMENT INTERACTION METHODS ---
    public static void sendText(WebElement element, String text, String fieldName) {
        try {
            waitForElement(element);
            element.clear();
            element.sendKeys(text);
            logger.info("Data entered into: " + fieldName);
        } catch (Exception e) {
            logger.error("Failed to enter data into: " + fieldName);
        }
    }

    public static void sendTextAndVerify(WebElement element, String text, String fieldName) {
        waitForElementToBeClickable(element); // 1. Ensure element is ready
        element.sendKeys(Keys.chord(Keys.COMMAND, "a"), Keys.BACK_SPACE); // 2. Clear using a more robust method (Control/Command + A -> Backspace). This works better on Mac than simple .clear()
        sendText(element, text, fieldName); // 3. send text using the send text method.
        // 4. Verification Sync - Wait for the 'value' attribute to match the text we sent. This is more reliable than getText() for input fields.
        try {
            getWait().until(ExpectedConditions.attributeToBe(element, "value", text));
            logger.info("Verified Data entered into: " + fieldName);
        } catch (TimeoutException e) {
            logger.error("Note: Could not verify 'value' attribute for " + fieldName);
        }
    }

    public static void click(WebElement element, String elementName) {
        try {
            waitForElementToBeClickable(element);
            element.click();
            logger.info("Clicked on: " + elementName);
        } catch (Exception e) {
            logger.error("Failed to click on: " + elementName);
        }
    }

    // --- DROPDOWN METHODS ---
    public static void selectFromDropDown(WebElement element, String visibleText, String fieldName) {
        Select sel = new Select(element);
        sel.selectByVisibleText(visibleText);
        logger.info("Selected: '" + visibleText + "' from " + fieldName);
    }

    public static String selectFromDDByInt(WebElement element, int indexNumber, String fieldName) {
        Select sel = new Select(element);
        sel.selectByIndex(indexNumber);
        String selectedText = sel.getFirstSelectedOption().getText();
        //log.info("Selected from dropdown at index: " + indexNumber);
        logger.info("Selected : '" + selectedText  + "' from " + fieldName);
        return selectedText;
    }

    public static void selectFromDDByValue(WebElement element, String value, String fieldName) {
        Select sel = new Select(element);
        sel.selectByValue(value);
        logger.info("Selected: '" + value + "' from " + fieldName);
    }

    // --- Checkbox & radio button methods ---
    public static void selectCheckBox(WebElement element, String elementName) {
        if (!element.isSelected()) {
            element.click();
            logger.info("Selected checkbox: " + elementName);
        } else {
            logger.info("Checkbox already selected: " + elementName);
        }
    }

    //Switch to iframe using webElement
    public static void switchFrame(WebDriver driver, WebElement obj) {
        if(obj.isDisplayed()) {
            driver.switchTo().frame(obj);
            logger.info("Switch to iframe");
        } else {
            logger.error("Failed to switch iframe");
        }
    }

    // switch to iframe using id or name
    public static void switchFrameId( WebDriver driver,String obj) {
        driver.switchTo().frame(obj);
        logger.info("Pass: we can switch to the "+obj+ " frame");
    }

    // Alert check method
    public static boolean isAlertPresent() {
        try {
            driver.switchTo().alert();
            logger.info("Alert detected on the page.");
            return true;
        } catch (NoAlertPresentException e) {
            return false;
        }
    }

    //Element present check method
    /**
     * Checks if an element exists in the DOM and is visible within a specific timeout.
     * @param locator The By locator of the element.
     * @param timeout The maximum time to wait in seconds.
     * @return true if element is found and visible, false otherwise.
     */
    public static boolean isElementPresent(By locator, int timeout) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
            wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            logger.info("Element found: " + locator.toString());
            return true;
        } catch (TimeoutException | NoSuchElementException e) {
            // Element didn't show up, but we don't want to crash the test
            logger.debug("Element not present within {} seconds: {}", timeout, locator.toString());
            return false;
        }
    }
    /**
     * Overloaded method using the default EXPLICIT_WAIT constant.
     */
    public static boolean isElementPresent(By locator) {
        return isElementPresent(locator, Constants.EXPLICIT_WAIT);
    }

    //Thread.Sleep in a method to apply a small pause when needed without throwing InterruptedException every time we use it.
    /**
     * A "Quiet" sleep utility to handle small synchronization gaps.
     * @param milliseconds Time to pause in ms.
     */
    public static void applySmallPause(int milliseconds) {
        try {
            logger.debug("Applying a pause of {} ms for synchronization.", milliseconds);
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            logger.warn("Thread sleep was interrupted!");
            Thread.currentThread().interrupt();
        }
    }

    // --- WAIT METHODS ---
    // 1. Base Wait/The Core Wait (This is the one that does the actual waiting work, the others will call this one)
    public static WebDriverWait getWait(int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }
    // 2. Overloaded Base Wait - The Shortcut
    public static WebDriverWait getWait() {
        return getWait(Constants.EXPLICIT_WAIT); // Calls the method above with a default of 20
    }
    // 3. Standard Visibility Wait

    /**
     * Waits for an element to be visible on the page using the default timeout.
     * @param element
     * @return The WebElement once it becomes visible.
     */
    public static WebElement waitForElement(WebElement element) {
        return waitForElement(element, Constants.EXPLICIT_WAIT); // Calls the custom wait method with default time of 20 seconds
    }
    // 4. Custom Visibility Wait - For the slow elements
    /**
     * Waits for an element to be visible with a custom timeout.
     * Use this for extra-slow pages or reports.
     * @param element The WebElement to wait for.
     * @param time The maximum time to wait in seconds.
     * @return The WebElement once it becomes visible.
     */
    public static WebElement waitForElement(WebElement element, int time) {
        return getWait(time).until(ExpectedConditions.visibilityOf(element)); // Calls the base wait method with the custom time and waits for the element to be visible
    }
    // 5. Clickable Wait
    /**
     * Checks if an element is ready to be clicked.
     * * @param element The WebElement to check.
     * @return The WebElement once it is clickable.
     */
    public static WebElement waitForElementToBeClickable(WebElement element) {
        return getWait().until(ExpectedConditions.elementToBeClickable(element)); // Calls the base wait method and waits for the element to be clickable
    }

    /**
     * Overloaded method to handle 'By' locators.
     * This is safer for elements that might not be in the DOM yet.
     */
    public static WebElement waitForElementToBeClickable(By locator) {
        return getWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Waits for the browser title to contain a specific string.
     * @param titleSnippet The partial text expected in the title.
     * @return true if the title contains the snippet within the timeout.
     */
    public static boolean waitForTitleToContain(String titleSnippet) {
        try {
            return getWait().until(ExpectedConditions.titleContains(titleSnippet));
        } catch (TimeoutException e) {
            logger.error("Timeout: Title did not contain '{}' within {} seconds.", titleSnippet, Constants.EXPLICIT_WAIT);
            return false;
        }
    }

    // wait for visibility of
    // Version 1: For when you have the 'By' address
    public static WebElement waitForVisibility(By locator) {
        return getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // Version 2: For when you already have the 'WebElement' object
    public static WebElement waitForVisibility(WebElement element) {
        return getWait().until(ExpectedConditions.visibilityOf(element));
    }

    //Fluent wait method
    /**
     * A highly flexible Fluent Wait that ignores common Selenium exceptions
     * and checks the DOM at a specific polling interval.
     * @param time The maximum timeout in seconds.
     * @param polling The frequency to check the element in milliseconds.
     * @return A configured Wait object.
     */
    public static Wait<WebDriver> getFluentWait(int time, int polling) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(time))
                .pollingEvery(Duration.ofMillis(polling))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .ignoring(ElementNotInteractableException.class);
    }

    /**
     * Overloaded Fluent Wait using default constants.
     */
    public static Wait<WebDriver> getFluentWait() {
        return getFluentWait(Constants.EXPLICIT_WAIT, 500); // 500ms is a standard "safe" polling
    }

    // --- GENERIC UTILITY METHODS ---

    public static String getTimeStamp(String pattern) {
        // 1. Get the current date and time
        LocalDateTime now = LocalDateTime.now();
        // 2. Create the formatter object
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        // 3. Format and return the string
        return now.format(formatter);
    }

    //Takes a screenshot of the current page and saves it locally to the defined path.
    public static String takeScreenshot(String fileName){
        TakesScreenshot ts = (TakesScreenshot) driver;
        //Get the screenshot data as a temporary File (for saving locally)
        File sourceFile = ts.getScreenshotAs(OutputType.FILE);
        // 1. Create the destination path string first
        String destinationPath = Constants.SCREENSHOT_FILE_PATH +
                fileName + "_" +
                getTimeStamp("yyyy-MM-dd-HH-mm-ss") + ".png";
        try {
            // 2. Copy the file to your Mac's folder
            FileUtils.copyFile(sourceFile, new File(destinationPath));
            logger.info("Screenshot saved successfully: " + destinationPath);
            // 3. Return the path so the Listener can use it for the Report
            return destinationPath;
        } catch (IOException e) {
            logger.error("Error saving screenshot: " + e.getMessage());
            e.printStackTrace();
            return ""; // Return empty string if it fails
        }
    }

    // --- JAVASCRIPT & ACTIONS ---
    public static JavascriptExecutor getJSExecutor() {
        return (JavascriptExecutor) driver;
    }

    public static void jsClick(WebElement element, String elementName) {
        try {
        getJSExecutor().executeScript("arguments[0].click();", element);
            logger.info("Clicked on: " + elementName + " using JavaScript.");
        } catch (Exception e) {
            logger.error("Failed to click on: " + elementName + " using JavaScript. Attempting regular click as fallback.");
            click(element, elementName); // Fallback to regular click
        }
    }

    public static Actions getActions() {
        return new Actions(driver);
    }
    public static void mouseHover(WebElement element) {
        logger.info("Hovering over: " + element.getText());
        getActions().moveToElement(element).perform();
    }

    //hover action
    public static void hover(WebElement element) {
        // Use the method to get a valid Actions object
        getActions().moveToElement(element).perform();
    }

    // GENERIC METHOD TO RETRIEVE PAGE TITLE
    /**
     * Retrieves the text from the non-visible <title> tag for any page.
     * @return The page title as a String.
     */
    public static String getPageTitle() {
        if (driver == null) {
            logger.error("FATAL: WebDriver is null. Cannot retrieve page title.");
            throw new IllegalStateException("WebDriver is not initialized. Cannot get title.");
        }
        getWait().until(driver -> driver.getTitle() != null && !driver.getTitle().isEmpty());
        return driver.getTitle().trim();
    }
    /**
     * Retrieves the current page title and asserts that it matches the expected title.
     * If titles do not match, the test will fail immediately.
     * @param expectedTitle The title string expected to be displayed on the browser tab.
     */
    public static void validatePageTitle(String expectedTitle){
        //getWait().until(ExpectedConditions.titleIs(expectedTitle));// titleIs(): (Strict) used when providing exact match of String expected title to the actual page title
        getWait().until(ExpectedConditions.titleContains(expectedTitle));
        String actualTitle = getPageTitle();
        // If this FAILS, the method stops here and the Listener takes over.
        Assert.assertTrue(actualTitle.contains(expectedTitle),
                "Expected title to contain [" + expectedTitle + "] but found [" + actualTitle + "]");
        // This line ONLY runs if the assertion above PASSED.
        logger.info("Page title successfully verified as: " + actualTitle);
    }

}

