package com.automation.utils;

public class Constants {

    // --- File Paths ---
    public static final String USER_DIR = System.getProperty("user.dir");
    public static final String CONFIG_FILE_PATH = USER_DIR + "/src/test/resources/config/config.properties";
    public static final String SCREENSHOT_FILE_PATH = USER_DIR + "/screenshots/";
    public static final String TEST_DATA_PATH = USER_DIR + "/src/test/resources/testData/";
    public static final String SPARKS_HTML_REPORT_PATH = USER_DIR + "/Reports/ExtentReports/SparkReport.html";


    // --- Timeouts ---
    public static final int EXPLICIT_WAIT = 20;
    public static final int IMPLICIT_WAIT = 10;
    public static final int PAGE_LOAD_TIMEOUT = 30;

    // --- Salesforce Details --- (below are just for demo for future ref)
    public static final String SF_PRODUCTION_URL = "https://login.salesforce.com";
    public static final String SF_SANDBOX_URL = "https://test.salesforce.com";
}
