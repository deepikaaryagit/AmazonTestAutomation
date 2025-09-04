package tests;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import com.microsoft.playwright.Page;
import pages.LoginPage;
import pages.ProductPage;
import utils.DriverFactory;

public class ProductTest {
    private Page page;
    private LoginPage loginPage;
    private ProductPage productPage;

    @BeforeClass
    public void setup() {
        page = DriverFactory.getPage();
        loginPage = new LoginPage(page);
        productPage = new ProductPage(page);
        loginPage.navigateToLogin();
        loginPage.login("standard_user", "secret_sauce");
    }

    @Test
    public void addProductToCartTest() {
        productPage.addProductToCart();
        productPage.goToCart();
        Assert.assertTrue(page.isVisible(".cart_item"));
    }

    @AfterClass
    public void tearDown() {
        DriverFactory.close();
    }
}