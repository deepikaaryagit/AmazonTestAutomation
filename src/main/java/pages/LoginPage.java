package pages;

import com.microsoft.playwright.Page;
import utils.LocatorHealer;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class LoginPage extends BasePage {

    // Locators
    private String usernameInput = "#user-name-broken";
    private String passwordInput = "#password";
    private String loginButton = "#login-button";
    private String errorMessage = "[data-test='error']";
    private LocatorHealer healer;

    // Selector map for healing strategies
    private Map<String, List<String>> selectorMap = Map.of(
        "username", Arrays.asList("#user-name-broken", "input[placeholder='Username']", "#user-name"),
        "password", Arrays.asList("#password", "input[placeholder='Password']"),
        "loginButton", Arrays.asList("#login-button", "text=Login"),
        "errorMessage", Arrays.asList("[data-test='error']", "text=Username and password do not match")
    );

    public LoginPage(Page page) {
        super(page);
        healer = new LocatorHealer(page);
    }

    public void navigateToLogin() {
        page.navigate("https://www.saucedemo.com/");
    }

    public void login(String username, String password) {
        fillWithHealing(selectorMap.get("username"), username);
        fillWithHealing(selectorMap.get("password"), password);
        clickWithHealing(selectorMap.get("loginButton"));
    }

    public String getErrorMessage() {
        return getTextWithHealing(selectorMap.get("errorMessage"));
    }

    private void fillWithHealing(List<String> selectors, String value) {
        for (String selector : selectors) {
            var locator = healer.heal(selector, Arrays.asList("id", "text"));
            if (locator != null && locator.count() > 0) {
                locator.fill(value);
                return;
            }
        }
        // Generic healing: try to find any input with a likely username attribute if all known selectors fail
        List<String> genericSelectors = Arrays.asList(
            "input[placeholder*='user' i]",
            "input[aria-label*='user' i]",
            "input[name*='user' i]",
            "input[type='text']"
        );
        for (String genericSelector : genericSelectors) {
            var genericLocator = healer.heal(genericSelector, Arrays.asList("id", "text"));
            if (genericLocator != null && genericLocator.count() > 0) {
                genericLocator.fill(value);
                return;
            }
        }
        throw new RuntimeException("Field not found by healing strategies: " + selectors);
    }

    private void clickWithHealing(List<String> selectors) {
        for (String selector : selectors) {
            var locator = healer.heal(selector, Arrays.asList("id", "text"));
            if (locator != null && locator.count() > 0) {
                locator.click();
                return;
            }
        }
        throw new RuntimeException("Button not found by healing strategies: " + selectors);
    }

    private String getTextWithHealing(List<String> selectors) {
        for (String selector : selectors) {
            var locator = healer.heal(selector, Arrays.asList("id", "text"));
            if (locator != null && locator.count() > 0) {
                return locator.textContent();
            }
        }
        return "Error message not found";
    }
}
