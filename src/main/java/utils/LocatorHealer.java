package utils;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;
import java.util.List;

public class LocatorHealer {
    private final Page page;

    public LocatorHealer(Page page) {
        this.page = page;
    }

    /**
     * Attempts to find a locator. If not found, tries to heal by searching for similar elements.
     *
     * @param selector          The original selector
     * @param healingStrategies List of strategies ("text", "id", "class", etc.)
     * @return Locator if found, null otherwise
     */
    public Locator heal(String selector, List<String> healingStrategies) {
        Locator locator = page.locator(selector);
        if (locator.count() > 0) {
            return locator;
        }
        // Try healing strategies
        for (String strategy : healingStrategies) {
            Locator healed = tryHeal(strategy, selector);
            if (healed != null && healed.count() > 0) {
                return healed;
            }
        }
        return null;
    }

    private Locator tryHeal(String strategy, String selector) {
        switch (strategy) {
            case "text":
                String text = extractTextFromSelector(selector);
                if (text != null) {
                    Locator byText = page.locator("text=" + text);
                    if (byText.count() > 0) return byText;
                }
                break;
            case "id":
                String id = extractIdFromSelector(selector);
                if (id != null) {
                    Locator byId = page.locator("#" + id);
                    if (byId.count() > 0) return byId;
                }
                break;

        }
        return null;
    }

    private String extractTextFromSelector(String selector) {
        // Simple heuristic: text="..."
        if (selector.contains("text=")) {
            int idx = selector.indexOf("text=");
            return selector.substring(idx + 5).replaceAll("[\"']", "").trim();
        }
        return null;
    }

    private String extractIdFromSelector(String selector) {
        // Simple heuristic: #id or [id="..."]
        if (selector.contains("#")) {
            int idx = selector.indexOf("#");
            return selector.substring(idx + 1).split("[ .\\[]")[0];
        }
        if (selector.contains("id=")) {
            int idx = selector.indexOf("id=");
            String id = selector.substring(idx + 3).replaceAll("[\"'\\]]", "").trim();
            return id;
        }
        return null;
    }


}
