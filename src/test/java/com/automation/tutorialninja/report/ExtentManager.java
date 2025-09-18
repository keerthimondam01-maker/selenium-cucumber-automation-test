package com.automation.tutorialninja.report;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public final class ExtentManager {
    private static ExtentReports extent;
    private ExtentManager() {}
    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
        	String reportPath = System.getProperty("user.dir") + "/build/extent-reports/index.html";
        	ExtentSparkReporter  html = new ExtentSparkReporter (reportPath);
            html.config().setDocumentTitle("Tutorial Ninja Automation Report");
            html.config().setReportName("Automation Results");
            html.config().setTheme(Theme.STANDARD);
            extent = new ExtentReports();
            extent.attachReporter(html);
        }
        return extent;
    }
}
