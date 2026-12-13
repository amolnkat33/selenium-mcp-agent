package com.example.demo;

import static org.testng.Assert.assertEquals;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.example.demo.pages.DashboardPage;
import com.example.demo.pages.LoginPage;
import java.lang.reflect.Method;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

public class LoginTest {
    private static ExtentReports extentReports;

    private WebDriver driver;
    private ExtentTest extentTest;

    @BeforeSuite
    public void configureExtentReport() {
        ExtentSparkReporter reporter = new ExtentSparkReporter("target/ExtentReport.html");
        reporter.config().setDocumentTitle("OrangeHRM Test Results");
        reporter.config().setReportName("OrangeHRM Login Tests");
        extentReports = new ExtentReports();
        extentReports.attachReporter(reporter);
    }

    @BeforeMethod
    public void setUp(Method testMethod) {
        extentTest = extentReports.createTest(testMethod.getName());
        driver = new ChromeDriver();
        extentTest.info("Started Chrome browser");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.SUCCESS) {
            extentTest.pass("Test passed");
        } else if (result.getStatus() == ITestResult.FAILURE) {
            Throwable failure = result.getThrowable();
            if (failure == null) {
                extentTest.fail("Test failed");
            } else {
                extentTest.fail(failure);
            }
        } else {
            Throwable skip = result.getThrowable();
            extentTest.skip(skip == null ? "Test skipped" : skip.getMessage());
        }

        if (driver != null) {
            driver.quit();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void flushExtentReport() {
        extentReports.flush();
    }

    @Test
    public void adminCanLogIn() {
        extentTest.info("Log in with the OrangeHRM demo administrator account");
        DashboardPage dashboard = new LoginPage(driver)
                .open()
                .loginAs("Admin", "admin123");

        assertEquals(dashboard.getHeaderText(), "Dashboard");
    }
}
