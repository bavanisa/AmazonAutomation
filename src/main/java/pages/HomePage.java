package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import utils.WaitUtils;

public class HomePage {
    private WebDriver driver;
    private By searchBox = By.id("twotabsearchtextbox");
    private By searchSubmit = By.id("nav-search-submit-button");
    private By cookieDismiss = By.id("nav-main"); // sometimes cookie overlay exists; adapt if needed

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    public void acceptCookiesIfPresent() {
        // implement if Amazon shows cookie dialog; simple try-catch
        try {
            // placeholder — adapt per actual popup
        } catch (Exception ignored) {}
    }

    public void searchProduct(String keyword) {
        WaitUtils.waitForVisibility(searchBox).clear();
        driver.findElement(searchBox).sendKeys(keyword);
        driver.findElement(searchBox).sendKeys(Keys.ENTER);
    }
}
