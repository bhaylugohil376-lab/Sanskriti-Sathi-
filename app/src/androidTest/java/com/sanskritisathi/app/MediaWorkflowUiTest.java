package com.sanskritisathi.app;

import android.content.ComponentName;
import android.content.Intent;
import android.provider.MediaStore;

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
import static org.junit.Assume.assumeNotNull;

/** Verifies Android media-picker handoff and editor navigation, not cloud upload. */
@RunWith(AndroidJUnit4.class)
public class MediaWorkflowUiTest {
    private static final String PACKAGE = "com.sanskritisathi.app";
    private UiDevice device;

    @Before
    public void setUp() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
    }

    private void launch(String activity) throws Exception {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(PACKAGE, PACKAGE + activity));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        InstrumentationRegistry.getInstrumentation().startActivitySync(intent);
        device.waitForIdle();
    }

    private void assertSystemPickerOpened(String controlId) {
        assertTrue("Missing media control: " + controlId,
                device.wait(Until.hasObject(By.res(PACKAGE, controlId)), 8000));
        device.findObject(By.res(PACKAGE, controlId)).click();
        boolean leftApp = device.wait(Until.gone(By.pkg(PACKAGE)), 10000);
        assertTrue("Android picker did not take foreground for " + controlId
                        + "; current package=" + device.getCurrentPackageName(), leftApp);
        assertNotNull("No foreground package after " + controlId,
                device.getCurrentPackageName());
        device.pressBack();
    }

    @Test
    public void storyGalleryOpensAndroidImagePicker() throws Exception {
        launch(".StoryUploadActivity");
        assertSystemPickerOpened("galleryButton");
    }

    @Test
    public void storyCameraOpensCameraIntentWhenAvailable() throws Exception {
        Intent camera = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        assumeNotNull("This emulator image has no camera app to handle ACTION_IMAGE_CAPTURE",
                InstrumentationRegistry.getInstrumentation().getTargetContext()
                        .getPackageManager().resolveActivity(camera, 0));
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
        assertTrue("Bright filter did not become selected",
                device.findObject(By.res(PACKAGE, "filterBright")).isSelected());
        device.findObject(By.res(PACKAGE, "filterWarm")).click();
        assertTrue("Warm filter did not become selected",
                device.findObject(By.res(PACKAGE, "filterWarm")).isSelected());
        assertTrue("Previous filter remained selected",
                !device.findObject(By.res(PACKAGE, "filterBright")).isSelected());
    }

    @Test
    public void reelEditorAudioAndFilterRoutesOpen() throws Exception {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(PACKAGE, PACKAGE + ".ReelEditorActivity"));
        intent.putExtra("video_uri", "content://com.sanskritisathi.test/video");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        InstrumentationRegistry.getInstrumentation().startActivitySync(intent);
        assertTrue("Reel editor audio tool missing",
                device.wait(Until.hasObject(By.res(PACKAGE, "toolAudio")), 8000));
        assertTrue("Reel editor edit tool missing",
                device.hasObject(By.res(PACKAGE, "toolEdits")));

        device.findObject(By.res(PACKAGE, "toolAudio")).click();
        assertTrue("Audio selection screen did not open",
                device.wait(Until.hasObject(By.res(PACKAGE, "chooseAudioButton")), 8000));
        device.pressBack();

        assertTrue("Reel editor was not restored",
                device.wait(Until.hasObject(By.res(PACKAGE, "toolEdits")), 8000));
        device.findObject(By.res(PACKAGE, "toolEdits")).click();
        assertTrue("Filter screen did not open from editor",
                device.wait(Until.hasObject(By.res(PACKAGE, "filterNormal")), 8000));
    }
}