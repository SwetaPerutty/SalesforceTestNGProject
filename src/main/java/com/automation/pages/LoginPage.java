package com.automation.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import static com.automation.base.GlobalBase.driver;
import static com.automation.utils.TestUtils.*;

public class LoginPage {

    public LoginPage() {
        PageFactory.initElements(driver, this);
    }

    @FindBy(id = "username")
    public WebElement userNameField;

    @FindBy(id = "password")
    public WebElement passwordField;

    @FindBy(id = "Login")
    public WebElement loginButton;

    @FindBy(xpath = "//div[contains(text(),'Error: Please enter your password')]")
    public WebElement emptyPasswordError;

    public String getEmptyPasswordErrorText() {
        return emptyPasswordError.getText();
    }

    @FindBy(xpath = "//span[@id='idcard-identity']")
    public WebElement userNameInputField;

    @FindBy(id = "rememberUn")
    public WebElement rememberMe;

    @FindBy(id = "forgot_password_link")
    public WebElement forgotPasswordLink;

    @FindBy(id = "un")
    public WebElement enterForgotUserNameField;

    @FindBy(id = "continue")
    public WebElement continueButton;

    @FindBy(id = "error")
    public WebElement wrongPasswordError;

    public String getWrongPasswordErrorText() {
        return waitForVisibility(wrongPasswordError).getText();
    }
}
