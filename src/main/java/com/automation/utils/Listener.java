package com.automation.utils;

/**
 * TestNG listener implementation to manage the lifecycle of Extent Reports.
 */
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.*;
import org.testng.ITestContext;
import org.testng.ITestResult;

public class Listener implements ITestListener {

    private static final Logger log = LogManager.getLogger(Listener.class);
    private static ExtentReports extent = ExtentManager.getInstance();
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    public void onStart(ITestContext context) {
        log.info("*** Test Suite " + context.getName() + " started ***");
    }

    public void onFinish(ITestContext context) {
        log.info(("*** Test Suite " + context.getName() + " ending ***"));
        extent.flush();
    }

    public void onTestStart(ITestResult result) {
        log.info(("*** Starting Test, Running test method " + result.getMethod().getMethodName() + "..."));
        ExtentTest extentTest = extent.createTest(result.getMethod().getMethodName()); // Create the test entry in the report
        test.set(extentTest);
    }

    public void onTestSuccess(ITestResult result) {
        log.info("*** Executed " + result.getMethod().getMethodName() + " test successfully...");
        test.get().pass("Test Passed Successfully");
    }

    public void onTestFailure(ITestResult result) {
        // 1. Log the failure to your Log4j2 Console
        log.error("*** Test execution " + result.getMethod().getMethodName() + " failed...");
        if (result.getThrowable() != null) {
            log.error("REASON: " + result.getThrowable().getMessage());
        }
        // 2. Log the actual exception/stacktrace to the Spark Report
        test.get().fail(result.getThrowable()); // Log the Java error
        // 3. Capture the screenshot and get its file path
        String path = TestUtils.takeScreenshot("failed_" + result.getName());
        // 4. If the path exists, embed the image into the HTML report
        if(path != null && !path.isEmpty()) {
            try {
                test.get().addScreenCaptureFromPath(path);
            } catch (Exception e) {
                log.warn("Failed to attach screenshot to Extent Report: " + e.getMessage());
            }
        }
    }

    public void onTestSkipped(ITestResult result) {
        log.warn("*** Test " + result.getMethod().getMethodName() + " skipped...");
        test.get().skip("Test Skipped");
    }

    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        log.info("*** Test failed but within percentage % " + result.getMethod().getMethodName());
    }
}