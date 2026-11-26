
package com.opencart.base;

import java.time.Duration;

import org.openqa.selenium.WebDriver;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Parameters;
import org.testng.annotations.Optional;

import com.opencart.factory.DriverFactory;
import com.opencart.utils.ConfigReader;

public class BaseTest {

    @Parameters("browser")
    @BeforeMethod(alwaysRun = true)
    public void setup(
            @Optional("") String browser) {

        if (browser.isBlank()) {

            browser = ConfigReader.getProperty("browser");
        }

        DriverFactory.initDriver(browser);

        getDriver().manage().timeouts().pageLoadTimeout(
            Duration.ofSeconds(
                ConfigReader.getIntProperty("pageLoadTimeout")
            )
        );

        getDriver().get(
            ConfigReader.getProperty("baseUrl")
        );

        System.out.println(
            "Browser launched: " + browser
        );
    }

    protected WebDriver getDriver() {

        return DriverFactory.getDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        DriverFactory.quitDriver();

        System.out.println(
            "Browser closed successfully"
        );
    }
}
