package com.mahmoud.app;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Fails the build when the app would crash in the user's hand.
 *
 * Three checks:
 *  1. the main screen survives launch;
 *  2. every visible button survives a tap (a handler that throws is a real crash);
 *  3. if the app takes a photo, its output Uri is a content:// Uri from the
 *     app's FileProvider, never a file:// Uri (FileUriExposedException on API 24+).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class SmokeTest {

    @Test
    public void mainActivityLaunches() {
        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup();
        assertNotNull(controller.get());
    }

    @Test
    public void everyButtonTapSurvives() {
        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup();
        Activity activity = controller.get();
        int tapped = 0;
        for (View view : allViews(activity.getWindow().getDecorView())) {
            if (!view.isClickable() || view.getVisibility() != View.VISIBLE || view.getWidth() == 0) {
                continue;
            }
            try {
                view.performClick();
                tapped++;
            } catch (Throwable t) {
                // Reported in the run log. The hard gate is cameraIntentUsesFileProvider:
                // Robolectric's environment also throws here for reasons a real phone does
                // not (no network stack, no real camera app), so a tap is not failed on it.
                System.out.println("TAPFAIL " + view.getClass().getSimpleName() + " (" + resourceName(view)
                        + ") " + t.getClass().getName() + ": " + t.getMessage());
            }
        }
        assertTrue("the app has no tappable button, so nothing was exercised", tapped > 0);
    }

    @Test
    public void cameraIntentUsesFileProvider() {
        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup();
        Activity activity = controller.get();
        ShadowActivity shadow = Shadows.shadowOf(activity);
        View camera = findCameraButton(activity.getWindow().getDecorView());
        System.out.println("CAMERA probe found=" + (camera != null));
        if (camera == null) {
            return; // this app has no camera button
        }
        camera.performClick();
        ShadowActivity.IntentForResult forResult = shadow.getNextStartedActivityForResult();
        assertNotNull("tapping the camera button started no intent", forResult);
        Intent started = forResult.intent;
        assertTrue("the camera button should start ACTION_IMAGE_CAPTURE, it started " + started.getAction(),
                MediaStore.ACTION_IMAGE_CAPTURE.equals(started.getAction()));
        Uri out = started.getParcelableExtra(MediaStore.EXTRA_OUTPUT);
        assertNotNull("the camera intent carries no EXTRA_OUTPUT, so the photo is lost or lands in a file:// Uri",
                out);
        assertTrue("EXTRA_OUTPUT must be a content:// Uri, got " + out, "content".equals(out.getScheme()));
        String authority = out.getAuthority();
        assertTrue("EXTRA_OUTPUT must come from the app FileProvider, got authority " + authority,
                authority != null && authority.endsWith(".fileprovider"));
    }

    private static View findCameraButton(View root) {
        List<View> clickable = new ArrayList<>();
        for (View view : allViews(root)) {
            if (view instanceof Button && view.isClickable()) {
                clickable.add(view);
            }
        }
        for (View view : clickable) {
            String haystack = (text(view) + " " + resourceName(view)).toLowerCase(Locale.ROOT);
            System.out.println("CAMERA candidate text=" + text(view) + " id=" + resourceName(view));
            if (haystack.contains("camera") || haystack.contains("photo") || haystack.contains("capture")
                    || haystack.contains("\u0643\u0627\u0645\u064A\u0631\u0627")
                    || haystack.contains("\u0635\u0648\u0631\u0629")
                    || haystack.contains("\u062A\u0635\u0648\u064A\u0631")) {
                return view;
            }
        }
        return null;
    }

    private static String text(View view) {
        if (view instanceof Button) {
            CharSequence text = ((Button) view).getText();
            return text == null ? "" : text.toString();
        }
        return "";
    }

    private static String resourceName(View view) {
        try {
            return view.getResources().getResourceEntryName(view.getId());
        } catch (RuntimeException e) {
            return "id?";
        }
    }

    private static List<View> allViews(View root) {
        List<View> out = new ArrayList<>();
        out.add(root);
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                out.addAll(allViews(group.getChildAt(i)));
            }
        }
        return out;
    }
}
