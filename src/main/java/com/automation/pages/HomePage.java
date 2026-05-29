package com.automation.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import static com.automation.base.GlobalBase.driver;

public class HomePage {

    public HomePage() {
        PageFactory.initElements(driver, this);
    }

    @FindBy(id = "AppBodyHeader")
    public WebElement dashboardHeader;

    @FindBy(id = "userNavButton")
    public WebElement userMenu;

    @FindBy(id = "userNavMenu")
    public WebElement userMenuDropdown;

    @FindBy(xpath = "//a[@title='Logout']")
    public WebElement logout;

    @FindBy(id = "Lead_Tab")
    public WebElement leadsTab;

    @FindBy(id = "Opportunity_Tab")
    public WebElement opportunitiesTab;

    @FindBy(id = "Account_Tab")
    public WebElement accountsTab;

    @FindBy(id = "Contact_Tab")
    public WebElement contactsTab;

    @FindBy(xpath = "//h1[@class='currentStatusUserName']//a")
    public WebElement firstAndLastNameLink;

    @FindBy(xpath = "//span[@class='pageDescription']/a")
    public WebElement dateLink;

}
