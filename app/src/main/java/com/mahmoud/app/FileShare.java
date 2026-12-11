package com.mahmoud.app;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;

import androidx.core.content.FileProvider;

import java.io.File;

/**
 * Template helper. Use this for every file that leaves the app: camera output,
 * sharing, opening, sending.
 *
 * Never call Uri.fromFile(...) and never build a "file://" string. On Android 7+
 * a file:// Uri handed to another app throws FileUriExposedException and the app
 * crashes. Always go through FileShare so the Uri is a content:// Uri granted by
 * the FileProvider declared in the manifest.
 */
public final class FileShare {

    private FileShare() {
    }

    /** content:// Uri for a file inside this app's own storage. */
    public static Uri uriFor(Context ctx, File file) {
        return FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".fileprovider", file);
    }

    /** A fresh file for a photo, inside the app cache. */
    public static File newImageFile(Context ctx) {
        File dir = new File(ctx.getCacheDir(), "images");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, "img_" + System.currentTimeMillis() + ".jpg");
    }

    /** Camera intent whose photo is written straight to a content:// Uri. */
    public static Intent cameraIntent(Context ctx, File out) {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uriFor(ctx, out));
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return intent;
    }

    /** Share a file with another app. */
    public static void share(Context ctx, File file, String mimeType, String title) {
        Uri uri = uriFor(ctx, file);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        ctx.startActivity(Intent.createChooser(intent, title));
    }

    /** Open a file in whichever app handles its type. */
    public static void open(Context ctx, File file, String mimeType) {
        Uri uri = uriFor(ctx, file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, mimeType);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        ctx.startActivity(intent);
    }
}
