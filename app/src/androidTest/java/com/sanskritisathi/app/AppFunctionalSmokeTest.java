package com.sanskritisathi.app;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiScrollable;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AppFunctionalSmokeTest {
    private static final String PACKAGE = "com.sanskritisathi.app";
    private static final long UI_TIMEOUT_MS = 7000L;

    private Instrumentation instrumentation;
    private UiDevice device;
    private Context targetContext;

    @Before
    public void setUp() {
        instrumentation = InstrumentationRegistry.getInstrumentation();
        targetContext = instrumentation.getTargetContext();
        device = UiDevice.getInstance(instrumentation);
        device.pressHome();
    }

    @After
    public void tearDown() {
        device.pressBack();
        device.waitForIdle();
    }

    private void openGuestHome() {
        Intent intent = new Intent(targetContext, WelcomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        targetContext.startActivity(intent);

        assertNotNull("Welcome screen did not render",
                device.wait(Until.findObject(By.res(PACKAGE, "guestOptionButton")), UI_TIMEOUT_MS));
        device.findObject(By.res(PACKAGE, "guestOptionButton")).click();

        assertNotNull("Guest flow did not open MainActivity",
                device.wait(Until.findObject(By.res(PACKAGE, "appTitle")), UI_TIMEOUT_MS));
    }

    private void assertMainNavigationLaunches(String viewId, Class<?> expectedActivity) {
        Instrumentation.ActivityMonitor monitor =
                instrumentation.addMonitor(expectedActivity.getName(), null, false);
        try {
            assertNotNull("Main screen missing navigation control: " + viewId,
                    device.wait(Until.findObject(By.res(PACKAGE, viewId)), UI_TIMEOUT_MS));
            device.findObject(By.res(PACKAGE, viewId)).click();

            Activity launched = instrumentation.waitForMonitorWithTimeout(monitor, UI_TIMEOUT_MS);
            assertNotNull("Tap on " + viewId + " did not launch " + expectedActivity.getSimpleName(),
                    launched);
            assertTrue("Unexpected activity package",
                    launched.getPackageName().equals(PACKAGE));
            launched.finish();
            device.waitForIdle();
        } finally {
            instrumentation.removeMonitor(monitor);
        }
    }

    @Test
    public void allWelcomeLanguageButtonsPersistTheirSelection() {
        String[][] choices = {
                {"hindiButton", "hi"},
                {"englishButton", "en"},
                {"gujaratiButton", "gu"},
                {"sanskritButton", "sa"}
        };

        for (String[] choice : choices) {
            Intent intent = new Intent(targetContext, WelcomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            targetContext.startActivity(intent);

            assertNotNull("Language button missing: " + choice[0],
                    device.wait(Until.findObject(By.res(PACKAGE, choice[0])), UI_TIMEOUT_MS));
            device.findObject(By.res(PACKAGE, choice[0])).click();

            String saved = targetContext.getSharedPreferences(
                    "SanskritiSathiPrefs", Context.MODE_PRIVATE)
                    .getString("selected_language", "");
            assertTrue("Language selection was not saved for " + choice[0],
                    choice[1].equals(saved));
        }
    }

    @Test
    public void guestEntryAndPrimaryNavigationOpenExpectedScreens() {
        openGuestHome();

        assertMainNavigationLaunches("exploreNavButton", ExploreActivity.class);
        assertMainNavigationLaunches("reelsNavButton", ReelActivity.class);
        assertMainNavigationLaunches("chatNavButton", ChatActivity.class);
        assertMainNavigationLaunches("notificationButton", NotificationsActivity.class);
        assertMainNavigationLaunches("profileNavButton", LoginActivity.class);
    }

    @Test
    public void createMenuOpensAndShowsSupportedCreationActions() {
        openGuestHome();

        assertNotNull("Create control missing",
                device.wait(Until.findObject(By.res(PACKAGE, "createTopButton")), UI_TIMEOUT_MS));
        device.findObject(By.res(PACKAGE, "createTopButton")).click();

        assertNotNull("Create dialog did not open",
                device.wait(Until.findObject(By.text("Create")), UI_TIMEOUT_MS));
        assertNotNull("Create Post action missing",
                device.wait(Until.findObject(By.text("Create Post")), UI_TIMEOUT_MS));
        assertNotNull("Create Story action missing",
                device.findObject(By.text("Create Story")));
        assertNotNull("Create Reel action missing",
                device.findObject(By.text("Create Reel")));
        device.pressBack();
    }

    @Test
    public void gitaStoryOpensChapterReaderWithSanskritAndBothTranslations() {
        openGuestHome();

        Instrumentation.ActivityMonitor gitaMonitor =
                instrumentation.addMonitor(GitaActivity.class.getName(), null, false);
        UiScrollable storyRow = new UiScrollable(
                new UiSelector().className("android.widget.HorizontalScrollView"));
        storyRow.scrollIntoView(
                new UiSelector().resourceId(PACKAGE + ":id/gitaStoryButton"));
        device.findObject(By.res(PACKAGE, "gitaStoryButton")).click();
        Activity gitaActivity = instrumentation.waitForMonitorWithTimeout(
                gitaMonitor, UI_TIMEOUT_MS);
        instrumentation.removeMonitor(gitaMonitor);
        assertNotNull("Gita chapter list did not open", gitaActivity);

        Instrumentation.ActivityMonitor readerMonitor =
                instrumentation.addMonitor(GitaReaderActivity.class.getName(), null, false);
        assertNotNull("Chapter 1 is not visible",
                device.wait(Until.findObject(By.text("Chapter 1")), UI_TIMEOUT_MS));
        device.findObject(By.text("Chapter 1")).click();

        Activity readerActivity = instrumentation.waitForMonitorWithTimeout(
                readerMonitor, UI_TIMEOUT_MS);
        instrumentation.removeMonitor(readerMonitor);
        assertNotNull("Chapter tap did not open GitaReaderActivity", readerActivity);

        assertNotNull("Chapter title did not render",
                device.wait(Until.findObject(By.res(PACKAGE, "readerChapterTitle")), UI_TIMEOUT_MS));
        assertNotNull("Sanskrit verse did not render",
                device.wait(Until.findObject(By.res(PACKAGE, "verseSanskrit")), UI_TIMEOUT_MS));
        assertNotNull("Hindi meaning did not render",
                device.wait(Until.findObject(By.res(PACKAGE, "verseHindiMeaning")), UI_TIMEOUT_MS));
        assertNotNull("English meaning did not render",
                device.wait(Until.findObject(By.res(PACKAGE, "verseEnglishMeaning")), UI_TIMEOUT_MS));
        assertNotNull("Translation attribution did not render",
                device.wait(Until.findObject(By.res(PACKAGE, "readerTranslationAttribution")), UI_TIMEOUT_MS));

        assertTrue(device.findObject(By.res(PACKAGE, "verseHindiMeaning"))
                .getText().contains("हिंदी अर्थ"));
        assertTrue(device.findObject(By.res(PACKAGE, "verseEnglishMeaning"))
                .getText().contains("English meaning"));

        readerActivity.finish();
        gitaActivity.finish();
    }
}
