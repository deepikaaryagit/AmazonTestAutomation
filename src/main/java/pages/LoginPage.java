package pages;

import com.microsoft.playwright.Page;
import utils.LocatorHealer;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class LoginPage extends BasePage {

    // Locators
    private String usernameInput = "#user-name-broken";
    private String passwordInput = "#password-broken";
    private String loginButton = "#login-button-broken";
    private String errorMessage = "[data-test='error']";
    private LocatorHealer healer;

    // Selector map for healing strategies
    private Map<String, List<String>> selectorMap = Map.of(
        "username", Arrays.asList("#user-name-broken"),
        "password", Arrays.asList("#password-broken"),
        "loginButton", Arrays.asList("#login-button-broken"),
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
        fillWithHealing(selectorMap.get("username"), username, "username input");
        fillWithHealing(selectorMap.get("password"), password, "password input");
        clickWithHealing(selectorMap.get("loginButton"), "login button");
    }

    public String getErrorMessage() {
        return getTextWithHealing(selectorMap.get("errorMessage"), "error message");
    }

    private void fillWithHealing(List<String> selectors, String value, String elementDescription) {
        for (String selector : selectors) {
            var locator = healer.heal(selector, Arrays.asList("id", "text"));
            if (locator != null && locator.count() > 0) {
                locator.fill(value);
                return;
            }
        }
//        // Generic healing: try to find any input with a likely attribute if all known selectors fail
//        List<String> genericSelectors = Arrays.asList(
//            "input[placeholder*='user' i]",
//            "input[aria-label*='user' i]",
//            "input[name*='user' i]",
//            "input[type='text']"
//        );
//        if (elementDescription.toLowerCase().contains("password")) {
//            genericSelectors = Arrays.asList(
//                "input[placeholder*='pass' i]",
//                "input[aria-label*='pass' i]",
//                "input[name*='pass' i]",
//                "input[type='password']"
//            );
//        }
//        for (String genericSelector : genericSelectors) {
//            var genericLocator = healer.heal(genericSelector, Arrays.asList("id", "text"));
//            if (genericLocator != null && genericLocator.count() > 0) {
//                genericLocator.fill(value);
//                return;
//            }
//        }
        // ML model fallback
        String predictedSelector = utils.MLModel.predictSelector(page.content(), elementDescription);
        if (predictedSelector != null && !predictedSelector.isEmpty()) {
            var mlLocator = healer.heal(predictedSelector, Arrays.asList("id", "text"));
            if (mlLocator != null && mlLocator.count() > 0) {
                mlLocator.fill(value);
                return;
            } else {
                System.out.println("[MLModel] Selector returned but no element found: " + predictedSelector);
            }
        } else {
            System.out.println("[MLModel] No selector returned from ML model for: " + elementDescription);
        }
        throw new RuntimeException("Field not found by healing strategies (including ML): " + selectors);
    }

    private void clickWithHealing(List<String> selectors, String elementDescription) {
        for (String selector : selectors) {
            var locator = healer.heal(selector, Arrays.asList("id", "text"));
            if (locator != null && locator.count() > 0) {
                locator.click();
                return;
            }
        }
        // Generic healing for button
        List<String> genericSelectors = Arrays.asList(
            "button",
            "input[type='submit']",
            "[role='button']",
            "text=Login"
        );
        for (String genericSelector : genericSelectors) {
            var genericLocator = healer.heal(genericSelector, Arrays.asList("id", "text"));
            if (genericLocator != null && genericLocator.count() > 0) {
                genericLocator.click();
                return;
            }
        }
        // ML model fallback
        String predictedSelector = utils.MLModel.predictSelector(page.content(), elementDescription);
        if (predictedSelector != null && !predictedSelector.isEmpty()) {
            var mlLocator = healer.heal(predictedSelector, Arrays.asList("id", "text"));
            if (mlLocator != null && mlLocator.count() > 0) {
                mlLocator.click();
                return;
            } else {
                System.out.println("[MLModel] Selector returned but no element found: " + predictedSelector);
            }
        } else {
            System.out.println("[MLModel] No selector returned from ML model for: " + elementDescription);
        }
        throw new RuntimeException("Button not found by healing strategies (including ML): " + selectors);
    }

    private String getTextWithHealing(List<String> selectors, String elementDescription) {
        for (String selector : selectors) {
            var locator = healer.heal(selector, Arrays.asList("id", "text"));
            if (locator != null && locator.count() > 0) {
                return locator.textContent();
            }
        }
        // ML model fallback for error message
        String predictedSelector = utils.MLModel.predictSelector(page.content(), elementDescription);
        if (predictedSelector != null && !predictedSelector.isEmpty()) {
            var mlLocator = healer.heal(predictedSelector, Arrays.asList("id", "text"));
            if (mlLocator != null && mlLocator.count() > 0) {
                return mlLocator.textContent();
            } else {
                System.out.println("[MLModel] Selector returned but no element found: " + predictedSelector);
            }
        } else {
            System.out.println("[MLModel] No selector returned from ML model for error message");
        }
        return "Error message not found";
    }
}
