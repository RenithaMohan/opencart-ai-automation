
package com.opencart.factory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

public final class DriverFactory {

    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    private DriverFactory() {
        // Prevent object creation
    }

    
    public static void initDriver(String browser) {
    	 WebDriver newDriver;
    	 
        if (driver.get() != null) {
            throw new IllegalStateException("WebDriver is already initialized for this thread");
        }
        switch (browser.toLowerCase()) {
            case "chrome":
                newDriver = new ChromeDriver();
                break;
            case "firefox":
                newDriver = new FirefoxDriver();
                break;
            case "edge":
                newDriver = new EdgeDriver();
                break;
            default:
                throw new IllegalArgumentException( "Unsupported browser: " + browser);
        }

        driver.set(newDriver);
        newDriver.manage().window().maximize();
    }

    
    public static WebDriver getDriver() {
        WebDriver currentDriver = driver.get();
        if (currentDriver == null) {
            throw new IllegalStateException("WebDriver has not been initialized");
        }
        return currentDriver;
    }
    
    
    public static void quitDriver() {
        WebDriver currentDriver = driver.get();
        try {
            if (currentDriver != null) {
                currentDriver.quit();
            }
        } finally {
            driver.remove();
        }
    }
}
