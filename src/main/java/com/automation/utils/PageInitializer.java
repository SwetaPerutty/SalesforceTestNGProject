package com.automation.utils;

import com.automation.pages.HomePage;
import com.automation.pages.LoginPage;

public class PageInitializer {
    public static LoginPage loginPage;
    public static HomePage homePage;

    public static void initializePageObjects() {
        // We pass the static driver from GlobalBase into the LoginPage constructor
        loginPage = new LoginPage();
        homePage = new HomePage();
    }
}
