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

public class SD_UI_003_CheckoutValidationTest extends BaseTest {

    @Test
    public void checkoutValidationTest() {
        System.out.println("CLASS = " + this.getClass().getSimpleName() + " THREAD = " + Thread.currentThread().getName());

        LoginPage loginPage = new LoginPage(getDriver());
        ProductsPage productsPage = new ProductsPage(getDriver());
        CartPage cartPage = new CartPage(getDriver());
        CheckoutInformationPage checkoutInfo = new CheckoutInformationPage(getDriver());
        CheckoutOverviewPage checkoutOverview = new CheckoutOverviewPage(getDriver());
        CheckoutCompletePage checkoutComplete = new CheckoutCompletePage(getDriver());

        // Login
        loginPage.login("standard_user", "secret_sauce");
        pause(2);

        Assert.assertEquals(
                productsPage.getPageTitle(),
                "Products",
                "Products page not displayed"
        );

        // Add Product
        productsPage.addBackpack();
        pause(1);

        // Open Cart
        productsPage.openCart();
        pause(1);

        // Checkout
        cartPage.checkout();
        pause(1);

        // Leave First Name Empty
        checkoutInfo.enterLastName("Kumar");
        checkoutInfo.enterPostalCode("600001");
        pause(1);

        checkoutInfo.clickContinue();
        pause(1);

        // Verify Validation Error
        Assert.assertTrue(
                checkoutInfo.getErrorMessage()
                        .contains("First Name is required"),
                "Validation error message not displayed"
        );

        // Enter Missing First Name
        checkoutInfo.enterFirstName("Harsha");
        pause(1);

        checkoutInfo.clickContinue();
        pause(1);

        // Finish Checkout
        checkoutOverview.clickFinish();
        pause(2);

        // Verify Success Message
        Assert.assertEquals(
                checkoutComplete.getSuccessMessage(),
                "Thank you for your order!",
                "Order confirmation message mismatch"
        );
    }
}