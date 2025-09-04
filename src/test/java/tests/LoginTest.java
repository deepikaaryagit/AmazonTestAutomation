package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.ProductPage;
import java.util.Arrays;

public class LoginTest extends BaseTest {
    private LoginPage loginPage;
    private ProductPage productPage;

    @BeforeClass
    public void setup() {
        loginPage = new LoginPage(page);
        productPage = new ProductPage(page);
    }

    @Test
    public void validLoginTest() {
        loginPage.navigateToLogin();
        loginPage.login("standard_user", "secret_sauce");
        Assert.assertEquals(productPage.getPageTitle(), "Products");
    }

    @Test
    public void invalidLoginTest() {
        loginPage.navigateToLogin();
        loginPage.login("wrong_user", "wrong_pass");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Username and password do not match"));
    }
}
