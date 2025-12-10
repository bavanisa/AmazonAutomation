package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.SearchResultsPage;

import java.util.List;

public class TC_SearchFilter extends BaseTest {

    @Test
    public void verifySamsungMobilesFilter() {
        HomePage home = new HomePage(driver);
        home.searchProduct("Mobiles");

        SearchResultsPage sr = new SearchResultsPage(driver);
        sr.applyBrandFilter("Samsung");
        sr.sortBy("Price: High to Low"); // exact visible text used on Amazon

        // small wait to ensure results loaded
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}

        List<String> names = sr.getAllProductNames();
        List<Integer> prices = sr.getAllProductPrices();

        // sanity checks
        Assert.assertTrue(names.size() > 0, "No products found after filtering");
        Assert.assertTrue(prices.size() > 0, "No prices found");

        // Validations
        Assert.assertTrue(sr.verifyAllProductsAreSamsung(names), "Not all products contain Samsung in title");
        Assert.assertTrue(sr.verifyPricesDescending(prices), "Prices are not in descending order");

        // Optional: print first 10 products + prices
        for (int i = 0; i < Math.min(10, names.size()); i++) {
            System.out.println((i+1) + " : " + names.get(i) + " --> " + (i < prices.size() ? prices.get(i) : "NA"));
        }
    }
}
