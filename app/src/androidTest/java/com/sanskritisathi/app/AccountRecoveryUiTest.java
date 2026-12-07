package com.sanskritisathi.app;

import android.content.ComponentName;
import android.content.Intent;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertTrue;

/** UI regression coverage for account recovery and settings entry points. */
@RunWith(AndroidJUnit4.class)
public class AccountRecoveryUiTest {
    private static final String PACKAGE = "com.sanskritisathi.app";
    private UiDevice device;
    private android.content.Context targetContext;

    @Before
    public void setUp() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        targetContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
    }

    private void launch(String activity) throws Exception {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(PACKAGE, PACKAGE + activity));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        InstrumentationRegistry.getInstrumentation().startActivitySync(intent);
        device.waitForIdle();
    }

    @Test
    public void forgotPasswordIsReachableFromLogin() throws Exception {
        launch(".LoginActivity");
        assertTrue("Forgot Password control missing",
                device.wait(Until.hasObject(By.res(PACKAGE, "forgotPasswordText")), 8000));
        device.findObject(By.res(PACKAGE, "forgotPasswordText")).click();
        assertTrue("Forgot Password screen did not open",
                device.wait(Until.hasObject(By.res(PACKAGE, "resetButton")), 8000));
        assertTrue("Email input missing on recovery screen",
                device.hasObject(By.res(PACKAGE, "emailInput")));
        assertTrue("Back to Login control missing",
                device.hasObject(By.res(PACKAGE, "backToLoginText")));
    }

    @Test
    public void forgotPasswordRejectsEmptyAndMalformedEmailLocally() throws Exception {
        launch(".ForgotPasswordActivity");
        assertTrue("Reset button missing",
                device.wait(Until.hasObject(By.res(PACKAGE, "resetButton")), 8000));

        device.findObject(By.res(PACKAGE, "resetButton")).click();
        assertTrue("Empty email was not rejected",
                device.wait(Until.hasObject(By.text("Email डालें")), 4000));

        device.findObject(By.res(PACKAGE, "emailInput")).setText("not-an-email");
        device.findObject(By.res(PACKAGE, "resetButton")).click();
        assertTrue("Malformed email was not rejected",
                device.wait(Until.hasObject(By.text("Valid email डालें")), 4000));
    }

    @Test
    public void accountSettingsScreenRendersAllDeclaredRows() throws Exception {
        launch(".SettingsActivity");
        String[] ids = {
                "backButton", "accountRow", "notificationsRow",
                "privacyRow", "savedRow", "archiveRow", "helpRow", "logoutButton"
        };
        for (String id : ids) {
            assertTrue("Settings control missing: " + id,
                    device.wait(Until.hasObject(By.res(PACKAGE, id)), 5000));
        }
    }
}
