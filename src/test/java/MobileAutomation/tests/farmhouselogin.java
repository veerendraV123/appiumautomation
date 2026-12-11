package MobileAutomation.tests;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class farmhouselogin {

    // Welcome screens: "Next" on the first pages, "Get Started" on the last
    private final By onboardingButton = By.xpath(
            "//*[contains(@content-desc,'Next') or contains(@content-desc,'Get Started')"
            + " or @text='Next' or @text='Get Started']");

    // Login page
    private final By mobileField = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").instance(0)");
    private final By passwordField = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").instance(1)");
    private final By loginButton = AppiumBy.accessibilityId("Log In");

    // Home page (bottom menu)
    private final By exploreTab = By.xpath(
            "//*[contains(@content-desc,'Explore') or @text='Explore']");

    // Logout confirmation popup (only if the app shows one)
    private final By logoutConfirm = By.xpath(
            "//*[@clickable='true' and (@content-desc='Logout' or @content-desc='Log Out'"
            + " or @content-desc='Yes' or @content-desc='Confirm')]");

    // Android permission popups (location, notifications)
    private final By allowButton = By.xpath(
            "//*[contains(@resource-id,'permission_allow_foreground_only_button')"
            + " or contains(@resource-id,'permission_allow_button')"
            + " or @text='While using the app' or @text='Allow']");

    @Test
    public void endToEndTest() throws Exception {

        // 1. Phone and app details
        UiAutomator2Options options = new UiAutomator2Options();
        options.setDeviceName("Android");
        options.setAppPackage("com.farmhouse.farmhouse_app");
        options.setAppActivity("com.example.farmhouse_app.MainActivity");
        options.setNoReset(false);  // clears app data, so the welcome screens show every run
        options.setAutoGrantPermissions(true);

        // 2. Open the app
        AndroidDriver driver = new AndroidDriver(
                URI.create("http://127.0.0.1:4723").toURL(), options);

        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));

            // 3. Tap Next, Next, Next, Get Started until the login page opens
            wait.pollingEvery(Duration.ofMillis(1500))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        if (allowPopup(driver)) return false;
                        if (!driver.findElements(mobileField).isEmpty()) return true;

                        List<WebElement> buttons = driver.findElements(onboardingButton);
                        if (!buttons.isEmpty()) {
                            buttons.get(0).click();
                            System.out.println("Clicked welcome screen button");
                        }
                        return false;
                    });
            System.out.println("Login page displayed");

            // 4. Enter mobile number
            WebElement mobile = wait.until(
                    ExpectedConditions.elementToBeClickable(mobileField));
            mobile.click();
            mobile.sendKeys("9133905401");
            hideKeyboardIfShown(driver);

            // 5. Enter password
            WebElement password = wait.until(
                    ExpectedConditions.elementToBeClickable(passwordField));
            password.click();
            password.sendKeys("Veeru@197");
            hideKeyboardIfShown(driver);

            // 6. Click Log In
            wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();

            // 7. Wait for "Detecting your location..." to finish and the home page to open
            wait.ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        if (allowPopup(driver)) return false;
                        return !driver.findElements(exploreTab).isEmpty();
                    });
            System.out.println("Login successful - home page displayed");

            // 8. Open Wishlist, Bookings and Profile
            openTab(driver, wait, "Wishlist");
            openTab(driver, wait, "Bookings");
            openTab(driver, wait, "Profile");

            // 9. Open each profile page and come back
            openAndComeBack(driver, wait, "My Location");
            openAndComeBack(driver, wait, "Account");
            openAndComeBack(driver, wait, "Notification");

            // 10. Click Logout
            scrollTo(driver, menuItem("Logout")).click();
            System.out.println("Clicked Logout");

            // 11. Confirm if asked, then wait for the login or welcome screen
            wait.ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        if (!driver.findElements(mobileField).isEmpty()
                                || !driver.findElements(onboardingButton).isEmpty()) {
                            return true;
                        }
                        List<WebElement> confirm = driver.findElements(logoutConfirm);
                        if (!confirm.isEmpty()) {
                            confirm.get(confirm.size() - 1).click();
                        }
                        return false;
                    });
            System.out.println("Logout successful");

        } finally {
            // 12. Close the app session
            driver.quit();
        }
    }

    // Taps a bottom menu tab
    private void openTab(AndroidDriver driver, WebDriverWait wait, String name)
            throws InterruptedException {
        By tab = By.xpath("//*[contains(@content-desc,'" + name + "')]");
        wait.ignoring(StaleElementReferenceException.class)
                .until(d -> {
                    if (allowPopup(driver)) return false;
                    List<WebElement> tabs = driver.findElements(tab);
                    if (tabs.isEmpty()) return false;
                    tabs.get(tabs.size() - 1).click();  // bottom menu is the last match
                    return true;
                });
        Thread.sleep(2000);  // lets the page load
        System.out.println("Opened " + name);
    }

    // Opens a profile menu item, then returns to the Profile page
    private void openAndComeBack(AndroidDriver driver, WebDriverWait wait, String name)
            throws InterruptedException {
        scrollTo(driver, menuItem("Logout"));  // brings the whole menu into view
        wait.until(ExpectedConditions.elementToBeClickable(menuItem(name))).click();
        Thread.sleep(3000);  // lets the page load
        allowPopup(driver);

        // If "Logout" is gone, a new page or popup opened, so go back
        if (driver.findElements(menuItem("Logout")).isEmpty()) {
            System.out.println("Opened " + name);
            if (name.equals("My Location")) {
                hideKeyboardIfShown(driver);
                tapBackArrow(driver);        // the < symbol on the page
            } else {
                driver.navigate().back();    // phone back
            }
            wait.until(ExpectedConditions.presenceOfElementLocated(menuItem("Logout")));
        } else {
            throw new AssertionError(name + " did not open");
        }
    }

    // Taps the < symbol: a small clickable item in the top-left corner
    private void tapBackArrow(AndroidDriver driver) {
        Dimension screen = driver.manage().window().getSize();
        for (WebElement item : driver.findElements(By.xpath("//*[@clickable='true']"))) {
            Rectangle box = item.getRect();
            if (box.x < screen.width / 5 && box.y < screen.height / 5
                    && box.width < screen.width / 4 && box.height < screen.height / 8) {
                item.click();
                System.out.println("Clicked the back arrow");
                return;
            }
        }
        throw new AssertionError("Back arrow (<) not found");
    }

    // Exact name match, so "Account" never matches "Delete Account"
    private By menuItem(String name) {
        return By.xpath("//*[@content-desc='" + name + "' or @text='" + name + "']");
    }

    // Swipes up until the element is on the screen
    private WebElement scrollTo(AndroidDriver driver, By locator) throws InterruptedException {
        for (int i = 0; i < 6; i++) {
            List<WebElement> found = driver.findElements(locator);
            if (!found.isEmpty()) return found.get(0);

            Dimension size = driver.manage().window().getSize();
            driver.executeScript("mobile: swipeGesture", Map.of(
                    "left", size.width / 4, "top", size.height / 4,
                    "width", size.width / 2, "height", size.height / 2,
                    "direction", "up", "percent", 0.8));
            Thread.sleep(1000);
        }
        throw new AssertionError("Not found after scrolling: " + locator);
    }

    // Taps "Allow" if a permission popup is on the screen
    private boolean allowPopup(AndroidDriver driver) {
        List<WebElement> allow = driver.findElements(allowButton);
        if (allow.isEmpty()) return false;
        allow.get(0).click();
        return true;
    }

    private void hideKeyboardIfShown(AndroidDriver driver) {
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }
    }
}