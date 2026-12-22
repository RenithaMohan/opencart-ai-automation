package com.opencart.base;

import org.openqa.selenium.WebDriver;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Parameters;
import org.testng.annotations.Optional;

import com.opencart.utils.ConfigReader;

public class BaseTest {
	
	//  private static final Logger logger =LogManager.getLogger(BaseTest.class);

	//logger.info("message");
    private static final ThreadLocal<WebDriver> DRIVER =
            new ThreadLocal<>();

    public WebDriver getDriver() {
        return DRIVER.get();
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void setUp(
            @Optional("chrome") String browser) {

        WebDriver webDriver =
                BrowserFactory.createDriver(browser);

        DRIVER.set(webDriver);

        webDriver.manage().window().maximize();

        String baseUrl =
                ConfigReader.getProperty("baseUrl");

        webDriver.get(baseUrl);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        WebDriver webDriver = DRIVER.get();

        if (webDriver != null) {
            try {
                webDriver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }
}
