package com.sanskritisathi.app;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.BySelector;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class MainNavigationUiTest {
    private static final String PACKAGE = "com.sanskritisathi.app";
    private UiDevice device;

    private static BySelector resource(String id) {
        return By.res(PACKAGE, id);
    }

    private boolean isHomeVisible(long timeoutMs) {
        // The feed can be empty when Supabase has no public posts. Assert
        // stable Home chrome rather than the data-dependent feed RecyclerView.
        return device.wait(Until.hasObject(resource("appTitle")), timeoutMs)
                && device.wait(Until.hasObject(resource("yourStoryButton")), 5000)
                && device.wait(Until.hasObject(resource("homeNavButton")), 5000);
    }

    @Before
    public void setUp() throws Exception {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.pressHome();

        // Do not use Instrumentation.startActivitySync(): it waits for the
        // app's main looper to become idle and can time out on a valid screen
        // while RecyclerView/layout work or asynchronous UI updates are active.
        // Launch through ActivityManager, then assert the actual visible UI.
        device.executeShellCommand("am force-stop " + PACKAGE);
        String launch = device.executeShellCommand(
                "am start -n " + PACKAGE + "/" + PACKAGE + ".MainActivity");
        assertTrue("ActivityManager did not start MainActivity: " + launch,
                launch.contains("Starting:") || launch.contains("Warning:"));

        assertTrue("Home screen did not become visible", isHomeVisible(30000));
    }

    private void tapAndVerify(String sourceId, String destinationId) throws Exception {
        assertTrue("Missing control: " + sourceId,
                device.wait(Until.hasObject(resource(sourceId)), 10000));
        device.findObject(resource(sourceId)).click();

        assertTrue("Expected screen did not open: " + destinationId,
                device.wait(Until.hasObject(resource(destinationId)), 15000));
        device.pressBack();

        assertTrue("Did not return to Home after " + sourceId,
                isHomeVisible(15000));
    }

    @Test
    public void storyAndKnowledgeSectionsOpen() throws Exception {
        tapAndVerify("yourStoryButton", "galleryButton");
        tapAndVerify("templeStoryButton", "templeRecyclerView");
        tapAndVerify("rajaStoryButton", "rajaRecyclerView");
        tapAndVerify("deviStoryButton", "deviDevtaRecyclerView");
        tapAndVerify("gitaStoryButton", "gitaRecyclerView");
    }

    @Test
    public void bottomNavigationScreensOpen() throws Exception {
        tapAndVerify("exploreNavButton", "exploreSearchInput");
        tapAndVerify("reelsNavButton", "recyclerViewReels");
        tapAndVerify("chatNavButton", "searchBar");
        tapAndVerify("notificationButton", "notificationsRecyclerView");
    }

    @Test
    public void createMenuOpensPostAndStoryFlows() throws Exception {
        assertTrue("Create button missing",
                device.wait(Until.hasObject(resource("createTopButton")), 10000));
        device.findObject(resource("createTopButton")).click();

        assertTrue("Create Post menu item missing",
                device.wait(Until.hasObject(By.text("Create Post")), 8000));
        device.findObject(By.text("Create Post")).click();

        assertTrue("Post upload screen did not open",
                device.wait(Until.hasObject(resource("postCaptionInput")), 15000));
        device.pressBack();
        assertTrue("Did not return to Home after Post upload", isHomeVisible(15000));

        assertTrue("Create button missing after returning from Post",
                device.wait(Until.hasObject(resource("createTopButton")), 10000));
        device.findObject(resource("createTopButton")).click();
        assertTrue("Create Story menu item missing",
                device.wait(Until.hasObject(By.text("Create Story")), 8000));
        device.findObject(By.text("Create Story")).click();

        assertTrue("Story upload screen did not open",
                device.wait(Until.hasObject(resource("galleryButton")), 15000));
    }
}
