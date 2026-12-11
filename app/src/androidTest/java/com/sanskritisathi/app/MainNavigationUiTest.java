package com.sanskritisathi.app;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.MediaStore;
import android.widget.EditText;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.BySelector;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiScrollable;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class MainNavigationUiTest {
    private static final String PACKAGE = "com.sanskritisathi.app";
    private UiDevice device;
    private Context targetContext;

    private void launchActivity(String activity) {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(PACKAGE, PACKAGE + activity));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        targetContext.startActivity(intent);
        device.waitForIdle();
    }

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
        targetContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        launchActivity(".MainActivity");
        assertTrue("Home screen did not open.", isHomeVisible(30000));
    }

    private void tapAndVerify(String sourceId, String destinationId) throws Exception {
        assertTrue("Missing control: " + sourceId,
                device.wait(Until.hasObject(resource(sourceId)), 5000));
        device.findObject(resource(sourceId)).click();
        assertTrue("Expected screen did not open: " + destinationId,
                device.wait(Until.hasObject(resource(destinationId)), 8000));
        device.pressBack();
        assertTrue("Did not return to Home after " + sourceId, isHomeVisible(10000));
    }

    @Test
    public void gitaLanguageSelectionReaderAndFavoritesWork() throws Exception {
        device.findObject(resource("exploreNavButton")).click();
        assertTrue("Explore did not open",
                device.wait(Until.hasObject(resource("categoryKnowledge")), 8000));
        device.findObject(resource("categoryKnowledge")).click();
        assertTrue("Gita home did not open",
                device.wait(Until.hasObject(resource("gitaRecyclerView")), 8000));

        device.findObject(resource("gitaLanguageSpinner")).click();
        assertTrue("Gujarati language option missing",
                device.wait(Until.hasObject(By.text("ગુજરાતી")), 4000));
        device.findObject(By.text("ગુજરાતી")).click();

        device.findObject(resource("gitaFavoritesButton")).click();
        assertTrue("Gita favorites screen did not open",
                device.wait(Until.hasObject(resource("gitaFavoritesTitle")), 8000));
        device.pressBack();

        assertTrue("Gita chapter list was not restored",
                device.wait(Until.hasObject(resource("gitaChapter")), 8000));
        device.findObject(resource("gitaChapter")).click();
        assertTrue("Gita chapter detail did not open",
                device.wait(Until.hasObject(resource("readGitaVersesButton")), 8000));
        device.findObject(resource("readGitaVersesButton")).click();

        assertTrue("Gita verse reader did not open",
                device.wait(Until.hasObject(resource("gitaVerseNumberText")), 10000));
        assertTrue("Selected Gujarati language was not preserved in reader",
                device.wait(Until.hasObject(By.text("ગુજરાતી")), 5000));
    }

    @Test
    public void gitaSearchAndVerseNotesOpen() throws Exception {
        device.findObject(resource("exploreNavButton")).click();
        assertTrue("Explore did not open",
                device.wait(Until.hasObject(resource("categoryKnowledge")), 8000));
        device.findObject(resource("categoryKnowledge")).click();
        assertTrue("Gita home did not open",
                device.wait(Until.hasObject(resource("gitaSearchButton")), 8000));
        device.findObject(resource("gitaSearchButton")).click();
        assertTrue("Gita search screen did not open",
                device.wait(Until.hasObject(resource("gitaSearchInput")), 8000));
        device.findObject(resource("gitaSearchInput")).setText("47");
        assertTrue("Search result was not rendered",
                device.wait(Until.hasObject(By.textContains("कर्मण्येवाधिकारस्ते")), 8000));
        device.findObject(resource("gitaSearchBackButton")).click();
        assertTrue("Gita home was not restored",
                device.wait(Until.hasObject(resource("gitaRecyclerView")), 8000));
        device.findObject(resource("gitaChapter")).click();
        assertTrue("Chapter detail did not open after search",
                device.wait(Until.hasObject(resource("readGitaVersesButton")), 8000));
        device.findObject(resource("readGitaVersesButton")).click();
        assertTrue("Reader did not open",
                device.wait(Until.hasObject(resource("gitaNoteButton")), 8000));
        new UiScrollable(new UiSelector().scrollable(true))
                .scrollIntoView(new UiSelector().resourceId(PACKAGE + ":id/gitaNoteButton"));
        device.findObject(resource("gitaNoteButton")).click();
        assertTrue("Note editor did not open",
                device.wait(Until.hasObject(By.text("Save")), 4000));
        UiObject2 noteEditor = device.wait(Until.findObject(By.clazz(EditText.class)), 4000);
        assertTrue("Note input was not available", noteEditor != null);
        noteEditor.setText("Gita UI test note");
        device.findObject(By.text("Save")).click();
        assertTrue("Saved note was not rendered",
                device.wait(Until.hasObject(By.textContains("Gita UI test note")), 4000));
    }

    @Test
    public void storyAndKnowledgeSectionsOpen() throws Exception {
        tapAndVerify("yourStoryButton", "galleryButton");
        tapAndVerify("templeStoryButton", "templeRecyclerView");
        tapAndVerify("rajaStoryButton", "rajaRecyclerView");
        tapAndVerify("deviStoryButton", "deviDevtaRecyclerView");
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
        launchActivity(".WelcomeActivity");

        UiObject2 englishButton = device.wait(Until.findObject(resource("englishButton")), 10000);
        assertTrue("English language option missing", englishButton != null);
        englishButton.click();

        assertTrue("Welcome screen did not return after language selection.",
                device.wait(Until.hasObject(resource("hindiButton")), 10000));

        UiScrollable welcomeContent = new UiScrollable(new UiSelector().scrollable(true))
                .setAsVerticalList()
                .setMaxSearchSwipes(10);
        boolean guestScrolledIntoView = welcomeContent.scrollIntoView(
                new UiSelector().resourceId(PACKAGE + ":id/guestOptionButton"));
        assertTrue("Guest option could not be scrolled into view.", guestScrolledIntoView);

        UiObject2 guestButton = device.wait(Until.findObject(resource("guestOptionButton")), 5000);
        assertTrue("Guest option missing after scrolling.", guestButton != null);
        guestButton.click();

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
        launchActivity(".AudioSelectionActivity");
        assertTrue("Audio screen did not render",
                device.wait(Until.hasObject(resource("backButton")), 8000));
        launchActivity(".FiltersActivity");
        assertTrue("Filter screen did not render",
                device.wait(Until.hasObject(resource("filterNormal")), 8000));
    }
}