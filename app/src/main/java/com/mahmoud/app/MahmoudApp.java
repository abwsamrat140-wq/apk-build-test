package com.mahmoud.app;

import android.app.Application;
import android.content.Intent;
import android.os.Build;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Catches any crash and makes it readable on the phone itself.
 *
 * The user has no adb and no logcat, so the app has to say what broke: the
 * exception plus the top of the stack trace is written to a full-screen page
 * and also saved in the app files dir, so it survives the crash.
 */
public class MahmoudApp extends Application {

    public static final String CRASH_FILE = "last_crash.txt";

    @Override
    public void onCreate() {
        super.onCreate();

        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try {
                String report = describe(error);
                File file = new File(getFilesDir(), CRASH_FILE);
                FileOutputStream out = new FileOutputStream(file);
                out.write(report.getBytes("UTF-8"));
                out.close();
                showCrash(report);
            } catch (Throwable ignored) {
            }
            if (previous != null) {
                previous.uncaughtException(thread, error);
            }
        });

        // A crash from the last run is still on disk: show it as soon as the app opens.
        try {
            File file = new File(getFilesDir(), CRASH_FILE);
            if (file.exists() && file.length() > 0) {
                showCrash(readFile(file));
            }
        } catch (Throwable ignored) {
        }
    }

    private String readFile(File file) throws Exception {
        byte[] data = new byte[(int) file.length()];
        java.io.FileInputStream in = new java.io.FileInputStream(file);
        in.read(data);
        in.close();
        return new String(data, "UTF-8");
    }

    private void showCrash(String report) {
        Intent intent = new Intent(this, CrashActivity.class);
        intent.putExtra(CrashActivity.EXTRA_REPORT, report);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }

    private String describe(Throwable error) {
        StringWriter buffer = new StringWriter();
        PrintWriter writer = new PrintWriter(buffer);
        writer.println("التطبيق وقف فجأة.");
        writer.println();
        writer.println("الخطأ: " + error.getClass().getName());
        if (error.getMessage() != null) {
            writer.println(error.getMessage());
        }
        writer.println();
        writer.println("مكان الخطأ:");
        error.printStackTrace(writer);
        writer.flush();
        String full = buffer.toString();
        String[] lines = full.split("\n");
        StringBuilder head = new StringBuilder();
        int shown = 0;
        for (String line : lines) {
            head.append(line).append('\n');
            shown++;
            if (shown >= 18) {
                break;
            }
        }
        head.append("\nالجهاز: Android ").append(Build.VERSION.RELEASE).append(" / ").append(Build.MODEL).append('\n');
        head.append("التطبيق: ").append(getPackageName()).append('\n');
        return head.toString();
    }
}
