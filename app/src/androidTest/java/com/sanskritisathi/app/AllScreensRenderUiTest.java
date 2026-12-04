package com.sanskritisathi.app;

import android.graphics.Rect;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertTrue;

/**
 * Regression smoke coverage for the real app screens.
 * This verifies that each Activity launches and its primary control is laid out
 * with non-zero visible bounds. It intentionally does not claim backend or
 * media-processing success; those require dedicated integration tests.
 */
@RunWith(AndroidJUnit4.class)
public class AllScreensRenderUiTest {
    private static final String PACKAGE = "com.sanskritisathi.app";
    private UiDevice device;

    private static final String[][] SCREENS = {
            {".MainActivity", "appTitle"},
            {".ExploreActivity", "exploreSearchInput"},
            {".ReelActivity", "recyclerViewReels"},
            {".ChatActivity", "searchBar"},
            {".NotificationsActivity", "notificationsRecyclerView"},
            {".TempleActivity", "templeRecyclerView"},
            {".RajaActivity", "rajaRecyclerView"},
            {".DeviDevtaActivity", "deviDevtaRecyclerView"},
            {".GitaActivity", "gitaRecyclerView"},
            {".PostUploadActivity", "postCaptionInput"},
            {".StoryUploadActivity", "galleryButton"},
            {".ReelUploadActivity", "selectVideoButton"},
            {".AudioSelectionActivity", "backButton"},
            {".FiltersActivity", "filterNormal"},
            {".LoginActivity", "emailInput"},
            {".RegisterActivity", "nameInput"}
    };

    @Before
    public void setUp() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
    }

    @Test
    public void everyPrimaryScreenLaunchesAndHasVisibleLayout() throws Exception {
        for (String[] screen : SCREENS) {
            String activity = screen[0];
            String controlId = screen[1];

            device.executeShellCommand("am force-stop " + PACKAGE);
            String launch = device.executeShellCommand(
                    "am start -W -n " + PACKAGE + "/" + activity
            );
            assertTrue("Activity failed to launch: " + activity + " output=" + launch,
                    launch.contains("Status: ok") || launch.contains("Starting:"));

            boolean found = device.wait(
                    Until.hasObject(By.res(PACKAGE, controlId)), 10000
            );
            assertTrue("Primary control missing on " + activity + ": " + controlId,
                    found);

            UiObject2 control = device.findObject(By.res(PACKAGE, controlId));
            Rect bounds = control.getVisibleBounds();
            assertTrue("Primary control has zero/hidden bounds on " + activity
                            + ": " + controlId + " bounds=" + bounds,
                    bounds.width() > 0 && bounds.height() > 0);
        }
    }
}
