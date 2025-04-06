package ca.dal.csci3130.g21;

import static androidx.test.espresso.Espresso.openActionBarOverflowOrOptionsMenu;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class MainActivityTest {

    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "ca.dal.csci3130.g21";
    private UiDevice device;

    @Before
    public void setup(){
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(launcherPackage);
        assert intent != null;
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }

    public void loginEmployer() throws UiObjectNotFoundException {
        UiObject loginButton = device.findObject(new UiSelector().text("LOGOUT"));
        if (loginButton.exists()){
            loginButton.click();
            loginButton = device.findObject(new UiSelector().text("LOGIN"));
            assert loginButton.exists();
            loginButton.clickAndWaitForNewWindow();
            UiObject loginEmailField = device.findObject(new UiSelector().text("Email"));
            loginEmailField.setText("autumnemployer@dal.ca");
            UiObject loginPasswordField = device.findObject(new UiSelector().text("Password"));
            loginPasswordField.setText("password");
            UiObject loginSubmitButton = device.findObject(new UiSelector().text("LOGIN"));
            loginSubmitButton.clickAndWaitForNewWindow();
        }
        else {
            loginButton = device.findObject(new UiSelector().text("LOGIN"));
            assert loginButton.exists();
            loginButton.clickAndWaitForNewWindow();
            UiObject loginEmailField = device.findObject(new UiSelector().text("Email"));
            loginEmailField.setText("autumnemployer@dal.ca");
            UiObject loginPasswordField = device.findObject(new UiSelector().text("Password"));
            loginPasswordField.setText("password");
            UiObject loginSubmitButton = device.findObject(new UiSelector().text("LOGIN"));
            loginSubmitButton.clickAndWaitForNewWindow();
        }
    }

    @Test
    public void checkIfMoved2Login() throws UiObjectNotFoundException {

        UiObject loginButton = device.findObject(new UiSelector().text("LOGIN"));
        if (loginButton.exists()){
            loginButton.clickAndWaitForNewWindow();
            UiObject loginSubmitButton = device.findObject(new UiSelector().text("Email"));
            assertTrue(loginSubmitButton.exists());
        }
        else {
            loginButton = device.findObject(new UiSelector().text("LOGOUT"));
            loginButton.click();
            loginButton = device.findObject(new UiSelector().text("LOGIN"));
            loginButton.clickAndWaitForNewWindow();
            UiObject loginEmailField = device.findObject(new UiSelector().text("Email"));
            assertTrue(loginEmailField.exists());
        }
    }

    @Test
    public void checkIfMoved2Preferences() throws UiObjectNotFoundException {
        loginEmployer();
        openActionBarOverflowOrOptionsMenu(getInstrumentation().getTargetContext());
        UiObject preferences = device.findObject(new UiSelector().text("Preferences"));
        preferences.click();
        UiObject title = device.findObject(new UiSelector().text("Maximum Job Distance"));
        assertTrue(title.exists());
    }

    @Test
    public void checkIfMoved2AppPosting() throws UiObjectNotFoundException {
        loginEmployer();
        UiObject addButton = device.findObject(new UiSelector().description("Add post button"));
        addButton.clickAndWaitForNewWindow();
        UiObject postButton = device.findObject(new UiSelector().text("POST JOB"));
        assertTrue(postButton.exists());
    }

    @Test
    public void checkIfMoved2Search() throws UiObjectNotFoundException {
        UiObject preferences = device.findObject(new UiSelector().description("Search"));
        preferences.click();
        UiObject title = device.findObject(new UiSelector().text("Sorting"));
        assertTrue(title.exists());
    }

    @Test
    public void checkIfMoved2Withdraw() throws UiObjectNotFoundException {
        openActionBarOverflowOrOptionsMenu(getInstrumentation().getTargetContext());
        UiObject preferences = device.findObject(new UiSelector().text("Withdraw"));
        preferences.click();
        UiObject button = device.findObject(new UiSelector().text("WITHDRAW"));
        assertTrue(button.exists());
    }
}
