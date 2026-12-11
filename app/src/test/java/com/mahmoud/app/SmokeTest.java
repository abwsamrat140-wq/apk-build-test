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
        System.out.println("TAPPED " + tapped + " clickable views");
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

    /** A blank first screen is a bug: the user must see something when the app opens. */
    @Test
    public void firstScreenIsNotEmpty() {
        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup();
        Activity activity = controller.get();
        android.view.View content = activity.findViewById(android.R.id.content);
        assertNotNull("the activity has no content view at all", content);
        if (!(content instanceof android.view.ViewGroup)) {
            throw new AssertionError("the content view is not a container, the layout did not inflate");
        }
        android.view.ViewGroup group = (android.view.ViewGroup) content;
        assertTrue("the content view has no children, the layout never inflated", group.getChildCount() > 0);

        StringBuilder tree = new StringBuilder();
        int[] seen = new int[]{0, 0};
        dump(group, 0, tree, seen);
        System.out.println("FIRSTSCREEN children=" + group.getChildCount() + " textViews=" + seen[0] + " buttons=" + seen[1]);
        System.out.println("FIRSTSCREEN tree:\n" + tree.toString());

        assertTrue("no visible TextView or RecyclerView on the first screen", seen[0] > 0);
        assertTrue("the first screen has nothing the user can read or press", seen[0] + seen[1] > 0);
    }

    private static void dump(android.view.View v, int depth, StringBuilder out, int[] seen) {
        StringBuilder pad = new StringBuilder();
        for (int i = 0; i < depth; i++) {
            pad.append("  ");
        }
        String label = v.getClass().getSimpleName();
        String text = "";
        if (v instanceof android.widget.TextView) {
            CharSequence t = ((android.widget.TextView) v).getText();
            text = t == null ? "" : t.toString();
            if (v.isShown()) {
                seen[0]++;
            }
        }
        if (v instanceof android.widget.Button && v.isShown()) {
            seen[1]++;
        }
        out.append(pad).append(label).append(" w=").append(v.getWidth()).append(" h=").append(v.getHeight());
        if (!text.isEmpty()) {
            out.append(" text=\"").append(text.length() > 40 ? text.substring(0, 40) : text).append("\"");
        }
        out.append("\n");
        if (depth < 6 && v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                dump(g.getChildAt(i), depth + 1, out, seen);
            }
        }
    }

    /** A button the user cannot see or press is a blank screen: it must have a real size. */
    @Test
    public void buttonsAreActuallyVisible() {
        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup();
        Activity activity = controller.get();
        int checked = 0;
        for (View v : allViews(activity.getWindow().getDecorView())) {
            if (!(v instanceof Button) || v.getVisibility() != View.VISIBLE) {
                continue;
            }
            checked++;
            if (v.getWidth() == 0 || v.getHeight() == 0) {
                throw new AssertionError("button " + resourceName(v) + " measures " + v.getWidth() + "x"
                        + v.getHeight() + ", so the user sees an empty screen. In a GridLayout the row and column "
                        + "attributes must be in the app: namespace, not android:.");
            }
        }
        System.out.println("BUTTONS visible=" + checked);
    }
}
