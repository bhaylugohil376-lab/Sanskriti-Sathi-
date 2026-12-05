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
        return device.wait(Until.hasObject(resource("appTitle")), timeoutMs)
                && device.hasObject(resource("yourStoryButton"))
                && device.hasObject(resource("homeNavButton"));
    }

    @Before
    public void setUp() throws Exception {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());

        // startActivitySync() waits for the app's main looper to become idle.
        // MainActivity starts asynchronous feed work and can trigger AppCompat
        // lifecycle work, so this idle wait can time out even after ActivityManager
        // has accepted the launch. Launch through ActivityManager instead, then
        // assert the actual UI state with UIAutomator.
        device.executeShellCommand("am force-stop " + PACKAGE);
        String launch = device.executeShellCommand(
                "am start -W -n " + PACKAGE + "/.MainActivity"
        );
        assertTrue("ActivityManager did not start MainActivity: " + launch,
                launch.contains("Status: ok") || launch.contains("Starting:"));

        assertTrue("Home screen did not open. ActivityManager output: " + launch,
                isHomeVisible(30000));
    }

    private void tapAndVerify(String sourceId, String destinationId) throws Exception {
        assertTrue("Missing control: " + sourceId,
                device.wait(Until.hasObject(resource(sourceId)), 5000));
        device.findObject(resource(sourceId)).click();

        assertTrue("Expected screen did not open: " + destinationId,
                device.wait(Until.hasObject(resource(destinationId)), 8000));
        device.pressBack();

        assertTrue("Did not return to Home after " + sourceId,
                isHomeVisible(10000));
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
    public void exploreLoadsEnabledSupabaseSections() throws Exception {
        tapAndVerify("exploreNavButton", "exploreSearchInput");
        assertTrue("All sections entry point missing",
                device.wait(Until.hasObject(resource("allSectionsButton")), 5000));
        device.findObject(resource("allSectionsButton")).click();
        assertTrue("Section directory did not open",
                device.wait(Until.hasObject(resource("sectionList")), 8000));
        assertTrue("Supabase section data did not load",
                device.wait(Until.hasObject(By.textContains("Temples")), 15000));
        assertTrue("Vedas section missing from live catalogue",
                device.hasObject(By.textContains("Four Vedas")));
    }

    @Test
    public void createMenuOpensPostAndStoryFlows() throws Exception {
        assertTrue("Create button missing",
                device.wait(Until.hasObject(resource("createTopButton")), 5000));
        device.findObject(resource("createTopButton")).click();

        assertTrue("Create Post menu item missing",
                device.wait(Until.hasObject(By.text("Create Post")), 4000));
        device.findObject(By.text("Create Post")).click();

        assertTrue("Post upload screen did not open",
                device.wait(Until.hasObject(resource("postCaptionInput")), 8000));
        device.pressBack();

        device.findObject(resource("createTopButton")).click();
        assertTrue("Create Story menu item missing",
                device.wait(Until.hasObject(By.text("Create Story")), 4000));
        device.findObject(By.text("Create Story")).click();

        assertTrue("Story upload screen did not open",
                device.wait(Until.hasObject(resource("galleryButton")), 8000));
    }

    @Test
    public void guestCanEnterAppWithoutLogin() throws Exception {
        String launch = device.executeShellCommand(
                "am start -W -n " + PACKAGE + "/.WelcomeActivity");
        assertTrue("Welcome did not start: " + launch,
                launch.contains("Status: ok") || launch.contains("Starting:"));
        if (device.wait(Until.hasObject(resource("hindiButton")), 3000)) {
            device.findObject(resource("hindiButton")).click();
        }
        assertTrue("Guest option missing",
                device.wait(Until.hasObject(resource("guestOptionButton")), 5000));
        device.findObject(resource("guestOptionButton")).click();
        assertTrue("Guest did not reach Home", isHomeVisible(20000));
    }

    @Test
    public void guestCanOpenReelPickerAndProfileLoginIsOptional() throws Exception {
        device.findObject(resource("createTopButton")).click();
        assertTrue("Create Reel option missing",
                device.wait(Until.hasObject(By.text("Create Reel")), 4000));
        device.findObject(By.text("Create Reel")).click();
        assertTrue("Reel picker blocked for guest",
                device.wait(Until.hasObject(resource("selectVideoButton")), 8000));
        device.pressBack();
        assertTrue("Home not restored", isHomeVisible(10000));

        device.findObject(resource("profileNavButton")).click();
        assertTrue("Profile did not offer sign-in",
                device.wait(Until.hasObject(resource("emailInput")), 8000));
    }

    @Test
    public void audioAndFilterScreensCanBeOpened() throws Exception {
        device.executeShellCommand("am start -W -n " + PACKAGE
                + "/.AudioSelectionActivity");
        assertTrue("Audio screen did not render",
                device.wait(Until.hasObject(resource("backButton")), 8000));
        device.executeShellCommand("am force-stop " + PACKAGE);
        device.executeShellCommand("am start -W -n " + PACKAGE
                + "/.FiltersActivity");
        assertTrue("Filter screen did not render",
                device.wait(Until.hasObject(resource("filterNormal")), 8000));
    }
}
