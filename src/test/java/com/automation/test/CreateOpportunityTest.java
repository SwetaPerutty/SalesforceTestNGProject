package com.automation.test;

import com.automation.base.Base_SFBase;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

public class CreateOpportunityTest extends Base_SFBase {

    @Test
    public void validateOpportunitiesDropdown() {
        logInSalesForceNoAuth();
        goToOpportunitiesTab();
        //list of expected dropdown options
        List<String> expectedViewDD = List.of(
                "All Opportunities",
                "Closing Next Month",
                "Closing This Month",
                "My Opportunities",
                "New Last Week",
                "New This Week",
                "Opportunity Pipeline",
                "Private",
                "Recently Viewed Opportunities",
                "Won"
        );
        List<String> actualViewDD = new ArrayList<>(); // creating empty list to hold actualDropDown items.
        WebElement viewDD = driver.findElement(By.name("fcf")); //Locate the dropdown
        Select select = new Select(viewDD);
        List<WebElement> allOptions = select.getOptions(); // get all the options from the dropdown and store them in a List of WebElements. The getOptions() method returns a list of all options available in the dropdown.
        for (WebElement option : allOptions) { // looping through each element in the list of WebElements
            String item = option.getText().trim(); // get the text of each option using the getText() method. The trim() method is used to remove any leading or trailing whitespace from the text, ensuring that we are comparing the actual content of the option without any extra spaces.
            if (!item.isEmpty()) { // isEmpty() method checks if the resulting string is not empty
                //log.info("Dropdown option: " + option.getText()); // print the text
                actualViewDD.add(item); // add the string item to the actualViewDropDown list.
            }
        }
        Assert.assertEquals(actualViewDD, expectedViewDD,"Dropdown options do not match expected values");
        log.info("Test Case Passed: Dropdown options match expected values");
    }

    @Test
    public void testOpportunitiesNewButtonFunctionality() {
        logInSalesForceNoAuth();
        goToOpportunitiesTab();
        WebElement newBtn = waitForElementToBeClickable(driver.findElement(By.name("new")));
        click(newBtn,"New Button");
        String OptyEditPageTitle = "Opportunity Edit: New Opportunity ~ Salesforce - Developer Edition";
        validatePageTitle(OptyEditPageTitle);
        WebElement optyName = driver.findElement(By.id("opp3"));
        String name = "ABCD" + System.currentTimeMillis();
        sendText(optyName,name,"Opportunity Name Field");
        WebElement accName = driver.findElement(By.id("opp4"));
        String accNameValue = "NewTestAccount";
        sendText(accName,accNameValue,"Account Name Field");
        WebElement closeDate = driver.findElement(By.id("opp9"));
        sendText(closeDate,"12/31/2026","Close Date Field");
        WebElement stageDropdown = driver.findElement(By.id("opp11"));
        selectFromDropDown(stageDropdown,"Prospecting", "Stage Dropdown");
        WebElement probability = driver.findElement(By.id("opp12"));
        sendText(probability,"10","Probability Field");
        WebElement leadSourceDropdown = driver.findElement(By.id("opp6"));
        selectFromDropDown(leadSourceDropdown,"Web",  "Lead Source Dropdown");
        WebElement primaryCampaignSource = driver.findElement(By.id("opp17"));
        sendText(primaryCampaignSource,"user","Primary Campaign Source Field");
        WebElement saveBtn = driver.findElement(By.xpath("//td[@id='bottomButtonRow']//input[@name='save']"));
        click(saveBtn,"Save Button");
        String OptyDetailPageTitle = "Opportunity: "+name+" ~ Salesforce - Developer Edition";
        validatePageTitle(OptyDetailPageTitle);
    }

    @Test
    public void testOpportunitiesPipelineReport() {
        logInSalesForceNoAuth();
        goToOpportunitiesTab();
        WebElement opptyPipelineLink = driver.findElement(By.xpath("//a[contains(text(),'Opportunity Pipeline')]"));
        click(opptyPipelineLink,"Opportunity Pipeline Link");
        String optyPipelinePageTitle = "Opportunity Pipeline ~ Salesforce - Developer Edition";
        validatePageTitle(optyPipelinePageTitle);
        WebElement reportArea = driver.findElement(By.id("fchArea"));
        Assert.assertTrue(reportArea.isDisplayed(),"Report Area is not displayed");
        log.info("Test Case Passed: Report Area is displayed");
    }

    @Test
    public void testStuckOpportunitiesReport() {
        logInSalesForceNoAuth();
        goToOpportunitiesTab();
        WebElement stuckOpportunity = driver.findElement(By.xpath("//a[contains(text(),'Stuck Opportunities')]"));
        click(stuckOpportunity,"Stuck Opportunities Link");
        String pageTitle = "Stuck Opportunities ~ Salesforce - Developer Edition";
        validatePageTitle(pageTitle);
    }

    @Test
    public void testQuarterlySummaryReport() {
        logInSalesForceNoAuth();
        goToOpportunitiesTab();
        WebElement qSummary = driver.findElement(By.xpath("//*[contains(text(),'Quarterly Summary')]"));
        Assert.assertTrue(qSummary.isDisplayed(),"Quarterly Summary is not displayed");
        log.info("Quarterly Summary is displayed");
        WebElement interval = driver.findElement(By.id("quarter_q"));
        selectFromDropDown(interval, "Current and Next FQ", "Interval");
        WebElement include = driver.findElement(By.id("open"));
        selectFromDropDown(include, "Open Opportunities", "Include");
        WebElement runReportBtn = driver.findElement(By.xpath("//input[@title='Run Report']"));
        click(runReportBtn,"Run Report Button");
        String reportPageTitle = "Opportunity Report ~ Salesforce - Developer Edition";
        validatePageTitle(reportPageTitle);
    }
}
