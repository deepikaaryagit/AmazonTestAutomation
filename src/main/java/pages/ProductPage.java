package pages;

import com.microsoft.playwright.Page;

public class ProductPage extends BasePage {

    private String productTitle = ".title";
    private String addToCartBtn = "#add-to-cart-sauce-labs-backpack";
    private String cartIcon = ".shopping_cart_link";

    public ProductPage(Page page) {
        super(page);
    }

    public String getPageTitle() {
        return page.textContent(productTitle);
    }

    public void addProductToCart() {
        page.click(addToCartBtn);
    }

    public void goToCart() {
        page.click(cartIcon);
    }
}