package com.sanskritisathi.app;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Device-level checks for launching the actual Android media pickers and
 * camera intent from the app. These tests verify hand-off to Android system
 * components; they do not claim successful cloud upload or video rendering.
 */
@RunWith(AndroidJUnit4.class)
public class MediaWorkflowUiTest {
    private static final String PACKAGE = "com.sanskritisathi.app";
    private UiDevice device;

    @Before
    public void setUp() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
    }

    private void launch(String activity) throws Exception {
        device.executeShellCommand("am force-stop " + PACKAGE);
        String output = device.executeShellCommand(
                "am start -W -n " + PACKAGE + "/" + activity);
        assertTrue("Could not launch " + activity + ": " + output,
                output.contains("Status: ok") || output.contains("Starting:"));
    }

    private void assertSystemPickerOpened(String controlId) {
        assertTrue("Missing picker control: " + controlId,
                device.wait(Until.hasObject(By.res(PACKAGE, controlId)), 8000));
        device.findObject(By.res(PACKAGE, controlId)).click();
        boolean leftApp = device.wait(Until.gone(By.pkg(PACKAGE)), 10000);
        assertTrue("Android system picker/camera did not take foreground for "
                + controlId + "; current package=" + device.getCurrentPackageName(), leftApp);
        assertNotNull("No foreground package after launching " + controlId,
                device.getCurrentPackageName());
        device.pressBack();
    }

    @Test
    public void storyGalleryOpensAndroidImagePicker() throws Exception {
        launch(".StoryUploadActivity");
        assertSystemPickerOpened("galleryButton");
    }

    @Test
    public void storyCameraOpensEmulatorCameraApp() throws Exception {
        launch(".StoryUploadActivity");
        assertSystemPickerOpened("cameraButton");
    }

    @Test
    public void reelVideoButtonOpensAndroidVideoPicker() throws Exception {
        launch(".ReelUploadActivity");
        assertSystemPickerOpened("selectVideoButton");
    }

    @Test
    public void audioSelectionOpensAndroidDocumentPicker() throws Exception {
        launch(".AudioSelectionActivity");
        assertSystemPickerOpened("chooseAudioButton");
    }

    @Test
    public void filterButtonsCanBeSelectedAndChanged() throws Exception {
        launch(".FiltersActivity");
        assertTrue(device.wait(Until.hasObject(By.res(PACKAGE, "filterNormal")), 8000));
        device.findObject(By.res(PACKAGE, "filterBright")).click();
        assertTrue("Bright filter did not enter selected state",
                device.findObject(By.res(PACKAGE, "filterBright")).isSelected());
        device.findObject(By.res(PACKAGE, "filterWarm")).click();
        assertTrue("Warm filter did not enter selected state",
                device.findObject(By.res(PACKAGE, "filterWarm")).isSelected());
        assertTrue("Previously selected filter was not cleared",
                !device.findObject(By.res(PACKAGE, "filterBright")).isSelected());
    }

    @Test
    public void reelEditorAudioAndFilterRoutesOpen() throws Exception {
        device.executeShellCommand("am force-stop " + PACKAGE);
        String output = device.executeShellCommand("am start -W -n " + PACKAGE
                + "/.ReelEditorActivity --es video_uri content://media/external/video/media/1");
        assertTrue("Reel editor failed to launch: " + output,
                output.contains("Status: ok") || output.contains("Starting:"));
        assertTrue("Audio tool missing",
                device.wait(Until.hasObject(By.res(PACKAGE, "toolAudio")), 8000));
        assertTrue("Filter/edit tool missing",
                device.hasObject(By.res(PACKAGE, "toolEdits")));

        device.findObject(By.res(PACKAGE, "toolAudio")).click();
        assertTrue("Audio selection screen did not open",
                device.wait(Until.hasObject(By.res(PACKAGE, "chooseAudioButton")), 8000));
        device.pressBack();

        assertTrue("Reel editor did not return",
                device.wait(Until.hasObject(By.res(PACKAGE, "toolEdits")), 8000));
        device.findObject(By.res(PACKAGE, "toolEdits")).click();
        assertTrue("Filter screen did not open from reel editor",
                device.wait(Until.hasObject(By.res(PACKAGE, "filterNormal")), 8000));
    }
}
