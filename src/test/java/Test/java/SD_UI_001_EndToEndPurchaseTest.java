package Test.java;

import org.testng.Assert;
import org.testng.annotations.Test;

import Base.BaseTest;
import Pages.CartPage;
import Pages.CheckoutCompletePage;
import Pages.CheckoutInformationPage;
import Pages.CheckoutOverviewPage;
import Pages.LoginPage;
import Pages.ProductsPage;

public class SD_UI_001_EndToEndPurchaseTest extends BaseTest {

    @Test
    public void endToEndPurchaseTest() {
        System.out.println("CLASS = " + this.getClass().getSimpleName() + " THREAD = " + Thread.currentThread().getName());

        LoginPage loginPage = new LoginPage(getDriver());
        ProductsPage productsPage = new ProductsPage(getDriver());
        CartPage cartPage = new CartPage(getDriver());
        CheckoutInformationPage checkoutInfo = new CheckoutInformationPage(getDriver());
        CheckoutOverviewPage checkoutOverview = new CheckoutOverviewPage(getDriver());
        CheckoutCompletePage checkoutComplete = new CheckoutCompletePage(getDriver());

        loginPage.login("standard_user", "secret_sauce");

        Assert.assertEquals(productsPage.getPageTitle(), "Products");

        productsPage.addBackpack();

        Assert.assertEquals(productsPage.getCartCount(), "1");

        productsPage.openCart();

        Assert.assertEquals(cartPage.getProductName(), "Sauce Labs Backpack");

        cartPage.checkout();

        checkoutInfo.enterFirstName("Harsha");
        checkoutInfo.enterLastName("Kumar");
        checkoutInfo.enterPostalCode("600001");
        checkoutInfo.clickContinue();

        checkoutOverview.clickFinish();

        Assert.assertEquals(
                checkoutComplete.getSuccessMessage(),
                "Thank you for your order!"
        );
    }
}