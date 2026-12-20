
package com.opencart.pages.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.opencart.pages.BasePage;

public class AdminCategoryFormPage extends BasePage {

    private final By categoryName =
            By.cssSelector(
                "#tab-general input[name$='[name]']"
            );

    private final By metaTitle =
            By.cssSelector(
                "#tab-general input[name$='[meta_title]']"
            );

    private final By saveButton =
            By.cssSelector(
                ".page-header button[form='form-category']"
            );

    private final By nameError =
            By.cssSelector(
                "#tab-general input[name$='[name]']"
                + " ~ .text-danger"
            );

    public AdminCategoryFormPage(WebDriver driver) {

        super(driver);
    }

    public void waitForCategoryForm() {

        waitForElementVisible(categoryName);
    }

    public void enterCategoryName(
            String name) {

        enterText(categoryName, name);
    }

    public void enterMetaTitle(
            String title) {

        enterText(metaTitle, title);
    }

    public void fillCategoryForm(
            String name,
            String title) {

        enterCategoryName(name);

        enterMetaTitle(title);
    }

    public void saveCategory() {

        clickElement(saveButton);
    }

    public String getCategoryNameError() {

        return getElementText(nameError);
    }
}
