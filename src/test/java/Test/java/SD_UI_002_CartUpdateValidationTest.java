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

public class SD_UI_002_CartUpdateValidationTest extends BaseTest {

    @Test
    public void cartUpdateValidationTest() {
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

        // Add Two Products
        productsPage.addBackpack();
        pause(1);

        productsPage.addBikeLight();
        pause(1);

        // Verify Cart Count = 2
        Assert.assertEquals(
                productsPage.getCartCount(),
                "2",
                "Cart count should be 2"
        );

        // Open Cart
        productsPage.openCart();
        pause(1);

        // Remove Backpack
        cartPage.removeBackpack();
        pause(1);

        // Continue Shopping
        cartPage.continueShopping();
        pause(1);

        // Add Backpack Again
        productsPage.addBackpack();
        pause(1);

        // Verify Cart Count
        Assert.assertEquals(
                productsPage.getCartCount(),
                "2",
                "Cart count should be 2 after re-adding product"
        );

        // Checkout
        productsPage.openCart();
        pause(1);

        cartPage.checkout();
        pause(1);

        // Customer Details
        checkoutInfo.enterFirstName("Harsha");
        checkoutInfo.enterLastName("Kumar");
        checkoutInfo.enterPostalCode("600001");
        pause(1);

        checkoutInfo.clickContinue();
        pause(1);

        // Finish Order
        checkoutOverview.clickFinish();
        pause(2);

        // Success Validation
        Assert.assertEquals(
                checkoutComplete.getSuccessMessage(),
                "Thank you for your order!",
                "Order completion message mismatch"
        );
    }
}