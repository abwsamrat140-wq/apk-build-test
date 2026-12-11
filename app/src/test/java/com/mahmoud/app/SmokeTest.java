package com.mahmoud.app;

import static org.junit.Assert.assertNotNull;

import android.app.Activity;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

/** Fails the build if the main screen crashes on launch. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class SmokeTest {
    @Test
    public void mainActivityLaunches() {
        ActivityController<Activity> c = Robolectric.buildActivity(MainActivity.class).setup();
        assertNotNull(c.get());
    }
}
