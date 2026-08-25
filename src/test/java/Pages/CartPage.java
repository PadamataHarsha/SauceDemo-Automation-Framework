package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage {

    private WebDriver driver;

    private By itemName = By.cssSelector("[data-test='inventory-item-name']");
    private By removeBackpack = By.id("remove-sauce-labs-backpack");
    private By continueShopping = By.id("continue-shopping");
    private By checkoutButton = By.id("checkout");

    public CartPage(WebDriver driver) {
        this.driver = driver;
    }

    public String getProductName() {
        return driver.findElement(itemName).getText();
    }

    public void removeBackpack() {
        driver.findElement(removeBackpack).click();
    }

    public void continueShopping() {
        driver.findElement(continueShopping).click();
    }

    public void checkout() {
        driver.findElement(checkoutButton).click();
    }
}