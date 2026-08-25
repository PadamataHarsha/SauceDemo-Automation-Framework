package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductsPage {

    private WebDriver driver;

    private By pageTitle = By.cssSelector("[data-test='title']");

    private By backpack = By.id("add-to-cart-sauce-labs-backpack");
    private By bikeLight = By.id("add-to-cart-sauce-labs-bike-light");
    private By boltTshirt = By.id("add-to-cart-sauce-labs-bolt-t-shirt");

    private By cartIcon = By.cssSelector("[data-test='shopping-cart-link']");
    private By cartBadge = By.cssSelector("[data-test='shopping-cart-badge']");

    public ProductsPage(WebDriver driver) {
        this.driver = driver;
    }

    public String getPageTitle() {
        return driver.findElement(pageTitle).getText();
    }

    public void addBackpack() {
        driver.findElement(backpack).click();
    }

    public void addBikeLight() {
        driver.findElement(bikeLight).click();
    }

    public void addBoltTshirt() {
        driver.findElement(boltTshirt).click();
    }

    public String getCartCount() {

        if (driver.findElements(cartBadge).isEmpty()) {
            return "0";
        }

        return driver.findElement(cartBadge).getText();
    }

    public void openCart() {
        driver.findElement(cartIcon).click();
    }
}