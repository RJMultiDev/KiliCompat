package rj.kilicompat;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Process;
import android.util.Log;

import java.io.PrintWriter;
import java.io.StringWriter;

import rj.kilicompat.activity.CatchActivity;

/**
 * 崩溃捕获
 * 设计参考 BiliTerminal ErrorCatch.java
 */
public final class ErrorCatch implements Thread.UncaughtExceptionHandler {

    private static final ErrorCatch INSTANCE = new ErrorCatch();
    private static final String TAG = "KiliCompatError";
    private Context appContext;
    private Thread.UncaughtExceptionHandler defaultHandler;

    public static ErrorCatch getInstance() {
        return INSTANCE;
    }

    public void init(Context ctx) {
        if (this.appContext != null) return;
        this.appContext = ctx.getApplicationContext();
        this.defaultHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(this);
    }

    @Override
    public void uncaughtException(Thread t, Throwable e) {
        try {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            String stack = sw.toString();
            Log.e(TAG, "uncaughtException on " + t.getName() + "\n" + stack, e);
            writeCrashFile(t, e, stack);
            startCatchActivity(e, stack);
        } catch (Throwable ex) {
            Log.e(TAG, "crash handler failed", ex);
        } finally {
            if (defaultHandler != null) {
                defaultHandler.uncaughtException(t, e);
            } else {
                Process.killProcess(Process.myPid());
                System.exit(1);
            }
        }
    }

    private void writeCrashFile(Thread t, Throwable e, String stack) {
        if (appContext == null) return;
        try {
            String fname = "crash_" + System.currentTimeMillis() + ".log";
            java.io.File f = new java.io.File(appContext.getCacheDir(), fname);
            java.io.FileWriter w = new java.io.FileWriter(f);
            w.write("Thread: " + t.getName() + "\n");
            w.write("Time: " + new java.util.Date() + "\n");
            w.write("Android: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")\n");
            w.write("Model: " + Build.MANUFACTURER + " " + Build.MODEL + "\n\n");
            w.write(stack);
            w.flush();
            w.close();
        } catch (Exception ex) {
            // ignore
        }
    }

    private void startCatchActivity(Throwable e, String stack) {
        if (appContext == null) return;
        try {
            Intent i = new Intent(appContext, CatchActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TOP);
            i.putExtra("stack", stack);
            String msg = e.getClass().getName() + ": " + e.getMessage();
            i.putExtra("msg", msg);
            appContext.startActivity(i);
        } catch (Exception ex) {
            // ignore
        }
    }
}
