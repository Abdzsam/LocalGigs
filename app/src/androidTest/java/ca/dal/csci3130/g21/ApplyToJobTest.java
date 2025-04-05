package ca.dal.csci3130.g21;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ApplyToJobTest {

    private UiDevice device;

    final String launcherPackage = "ca.dal.csci3130.g21";
    private static final int LAUNCH_TIMEOUT = 5000;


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

    public void loginEmployee() throws UiObjectNotFoundException {
        UiObject loginButton = device.findObject(new UiSelector()
                .text("LOGOUT"));
        if (loginButton.exists()){
            loginButton.click();
            loginButton = device.findObject(new UiSelector()
                    .text("LOGIN"));
            assert loginButton.exists();
            loginButton.clickAndWaitForNewWindow();
            UiObject loginEmailField = device.findObject(new UiSelector()
                    .text("Email"));
            loginEmailField.setText("autumnemployee@dal.ca");
            UiObject loginPasswordField = device.findObject(new UiSelector()
                    .text("Password"));
            loginPasswordField.setText("password");
            UiObject loginSubmitButton = device.findObject(new UiSelector()
                    .text("LOGIN"));
            loginSubmitButton.clickAndWaitForNewWindow();
        }
        else {
            loginButton = device.findObject(new UiSelector()
                    .text("LOGIN"));
            assert loginButton.exists();
            loginButton.clickAndWaitForNewWindow();
            UiObject loginEmailField = device.findObject(new UiSelector()
                    .text("Email"));
            loginEmailField.setText("autumnemployee@dal.ca");
            UiObject loginPasswordField = device.findObject(new UiSelector()
                    .text("Password"));
            loginPasswordField.setText("password");
            UiObject loginSubmitButton = device.findObject(new UiSelector()
                    .text("LOGIN"));
            loginSubmitButton.clickAndWaitForNewWindow();
        }
    }

    @Test
    public void checkIfApplyButtonExists() throws UiObjectNotFoundException {
        UiObject location = device.findObject(new UiSelector()
                .text("While using the app"));
        location.click();
        UiObject addButton = device.findObject(new UiSelector()
                .description("recycler view"));
        addButton.getChild(new UiSelector().index(0)).clickAndWaitForNewWindow();
        UiObject applyButton = device.findObject(new UiSelector()
                .text("APPLY"));
        assertTrue(applyButton.exists());
    }

    @Test
    public void checkIfApplyButtonFunctions() throws UiObjectNotFoundException {
        UiObject location = device.findObject(new UiSelector()
                .text("While using the app"));
        location.click();

        loginEmployee();
        UiObject addButton = device.findObject(new UiSelector()
                .description("recycler view"));
        addButton.getChild(new UiSelector().index(0)).clickAndWaitForNewWindow();
        UiObject applyButton = device.findObject(new UiSelector()
                .text("APPLY"));
        applyButton.click();
        assertFalse(applyButton.isEnabled());
    }
}
