package com.automation.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class ExtentManager {

    private static ExtentReports extent;

    // Singleton: ensures only one report instance exists
    public static ExtentReports getInstance() {
        if (extent == null) {
            extent = createInstance();
        }
        return extent;
    }

    private static ExtentReports createInstance() {
        // Path optimized for your MacBook Air
        String fileName = System.getProperty("user.dir") + "/ExtentReport/SparkReport.html";
        ExtentSparkReporter spark = new ExtentSparkReporter(fileName);

        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("Salesforce Automation Report");
        spark.config().setReportName("Regression Results");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("OS", "macOS");
        extent.setSystemInfo("QA", "Sweta");
        return extent;
    }
}
