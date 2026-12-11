package MobileAutomation.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.net.URI;
import java.time.Duration;

public class BaseTest {

    private static final String SERVER_URL = "http://127.0.0.1:4723";
    private static final String PHONE_NUMBER = "8106461682";
    private static final String OTP = "123456";

    // Update these locators if your app uses different labels (check in Appium Inspector)
    private static final By INPUT_FIELD = AppiumBy.className("android.widget.EditText");
    private static final By SEND_OTP_BUTTON = buttonWithLabel("otp", "continue", "login");
    private static final By VERIFY_BUTTON = buttonWithLabel("verify", "submit", "login", "continue");

    @Test
    public void loginTest() throws Exception {
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName("F5617U040097")
                .setUdid("F5617U040097")
                .setAppPackage("com.example.fast_rider")
                .setAppActivity("com.example.fast_rider.MainActivity")
                .setNoReset(true);

        AndroidDriver driver = new AndroidDriver(URI.create(SERVER_URL).toURL(), options);

        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

            // Step 1: enter mobile number
            WebElement phoneField = wait.until(ExpectedConditions.elementToBeClickable(INPUT_FIELD));
            phoneField.click();
            phoneField.sendKeys(PHONE_NUMBER);
            hideKeyboardIfShown(driver);

            // Step 2: request OTP
            wait.until(ExpectedConditions.elementToBeClickable(SEND_OTP_BUTTON)).click();

            // Step 3: wait for the OTP screen (the phone field goes away)
            wait.until(ExpectedConditions.stalenessOf(phoneField));
            wait.until(ExpectedConditions.elementToBeClickable(INPUT_FIELD)).click();

            // Step 4: type OTP as key presses (works for one field or 6 auto-focus boxes)
            for (char digit : OTP.toCharArray()) {
                driver.pressKey(new KeyEvent(AndroidKey.valueOf("DIGIT_" + digit)));
            }
            hideKeyboardIfShown(driver);

            // Step 5: verify (skipped if the app submits automatically)
            if (!driver.findElements(VERIFY_BUTTON).isEmpty()) {
                driver.findElement(VERIFY_BUTTON).click();
            }

            // Step 6: confirm we left the OTP screen
            wait.until(ExpectedConditions.invisibilityOfElementLocated(INPUT_FIELD));
            System.out.println("Login successful");
        } finally {
            driver.quit();
        }
    }

    private static void hideKeyboardIfShown(AndroidDriver driver) {
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }
    }

    // Case-insensitive match on a clickable element's text or content-desc
    private static By buttonWithLabel(String... labels) {
        String lower = "translate(concat(@text,' ',@content-desc),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')";
        StringBuilder condition = new StringBuilder();
        for (String label : labels) {
            if (condition.length() > 0) {
                condition.append(" or ");
            }
            condition.append("contains(").append(lower).append(",'").append(label).append("')");
        }
        return AppiumBy.xpath("//*[@clickable='true' and (" + condition + ")]");
    }
}