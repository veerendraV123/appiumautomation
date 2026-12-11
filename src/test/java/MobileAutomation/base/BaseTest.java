package MobileAutomation.base;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URI;
import java.time.Duration;

public class BaseTest {

    @Test
    public void loginTest() throws Exception {

        // 1. Phone and app details
        UiAutomator2Options options = new UiAutomator2Options();
        options.setUdid("F5617U040097");
        options.setAppPackage("com.example.fast_rider");
        options.setAppActivity("com.example.fast_rider.MainActivity");
        options.setNoReset(true);

        // 2. Open the app (like new ChromeDriver())
        AndroidDriver driver = new AndroidDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));

        // 3. Enter mobile number
        WebElement mobile = driver.findElement(AppiumBy.className("android.widget.EditText"));
        mobile.click();
        mobile.sendKeys("8106461682");
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }

        // 4. Click the send OTP button
        driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().clickable(true).descriptionMatches(\"(?is).*(otp|continue|login).*\")"
        )).click();
        Thread.sleep(5000);

        // 5. Enter OTP 123456, one key at a time
        driver.findElement(AppiumBy.className("android.widget.EditText")).click();
        driver.pressKey(new KeyEvent(AndroidKey.DIGIT_1));
        driver.pressKey(new KeyEvent(AndroidKey.DIGIT_2));
        driver.pressKey(new KeyEvent(AndroidKey.DIGIT_3));
        driver.pressKey(new KeyEvent(AndroidKey.DIGIT_4));
        driver.pressKey(new KeyEvent(AndroidKey.DIGIT_5));
        driver.pressKey(new KeyEvent(AndroidKey.DIGIT_6));
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }

        // 6. Click verify, if the button is there
        var verify = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().clickable(true).descriptionMatches(\"(?is).*(verify|submit|login|continue).*\")"
        ));
        if (!verify.isEmpty()) {
            verify.get(0).click();
        }
        Thread.sleep(5000);

        // 7. Check login: no input box should be left on screen
        Assert.assertTrue(driver.findElements(AppiumBy.className("android.widget.EditText")).isEmpty(), "Login failed");
        System.out.println("Login successful");

        // 8. Close
        driver.quit();
    }
}