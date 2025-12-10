package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import java.util.*;
import java.util.stream.Collectors;
import utils.WaitUtils;
import base.DriverFactory;

public class SearchResultsPage {
    private WebDriver driver;
    public SearchResultsPage(WebDriver driver) { this.driver = driver; }

    // Locator examples (may need small tweaks if Amazon DOM changes)
    private By searchResultContainer = By.cssSelector("div.s-main-slot.s-result-list");
    private By productTitles = By.cssSelector("div.s-main-slot.s-result-list h2 a span");
    private By productPricesWhole = By.cssSelector("span.a-price-whole");
    private By brandFilter(String brand) {
        // Locate checkbox by visible label text in sidebar filters
        return By.xpath("//span[text()='" + brand + "']/preceding::div[1]//input[@type='checkbox']");
    }
    private By sortDropdown = By.id("a-autoid-0-announce"); // often the sort dropdown id - may vary
    private By sortOption(String visibleText) {
        return By.xpath("//a[contains(text(),'" + visibleText + "')]");
    }

    public void applyBrandFilter(String brand) {
        // scroll to sidebar and click filter - try label-based click if checkbox hidden
        try {
            By filterLocator = By.xpath("//span[text()='" + brand + "']");
            WebElement el = WaitUtils.waitForVisibility(filterLocator);
            ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView(true);", el);
            el.click();
            // wait for results to refresh
            WaitUtils.waitForVisibility(searchResultContainer);
        } catch (TimeoutException e) {
            throw new RuntimeException("Brand filter not found for: " + brand);
        }
    }

    public void sortBy(String optionVisibleText) {
        try {
            // open dropdown
            WaitUtils.waitForVisibility(sortDropdown).click();
            WaitUtils.waitForClickable(sortOption(optionVisibleText));
            driver.findElement(sortOption(optionVisibleText)).click();
            WaitUtils.waitForVisibility(searchResultContainer);
        } catch (Exception e) {
            // alternative: use select on sort select element if present
        }
    }

    public List<String> getAllProductNames() {
        List<WebElement> els = driver.findElements(productTitles);
        return els.stream().map(WebElement::getText)
                   .filter(s -> !s.isEmpty())
                   .collect(Collectors.toList());
    }

    public List<Integer> getAllProductPrices() {
        List<WebElement> els = driver.findElements(productPricesWhole);
        List<Integer> prices = new ArrayList<>();
        for (WebElement e : els) {
            String text = e.getText().replaceAll("[^0-9]", "");
            if (!text.isEmpty()) {
                try { prices.add(Integer.parseInt(text)); } catch (NumberFormatException ignored) {}
            }
        }
        return prices;
    }

    public boolean verifyAllProductsAreSamsung(List<String> names) {
        for (String n : names) {
            if (!n.toLowerCase().contains("samsung")) return false;
        }
        return true;
    }

    public boolean verifyPricesDescending(List<Integer> prices) {
        if (prices.size() <= 1) return true;
        for (int i = 0; i < prices.size() - 1; i++) {
            if (prices.get(i) < prices.get(i + 1)) return false; // not descending
        }
        return true;
    }
}
