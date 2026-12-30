package org.telegram.messenger;

import android.os.Handler;
import android.os.Looper;

public class SecretFaceManager {
    private static volatile SecretFaceManager instance;
    private boolean isUnlocked = false;
    private int tapCount = 0;
    private long lastTapTime = 0;
    private long lastCamoNotificationTime = 0;

    private static final long TAP_RESET_MS = 600;
    private static final long AUTO_LOCK_DELAY_MS = 60000; // Auto-lock 1 menit
    private static final long CAMO_COOLDOWN_MS = 30 * 60 * 1000; // Jeda notifikasi 30 menit

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable autoLockRunnable;

    public static SecretFaceManager getInstance() {
        if (instance == null) {
            synchronized (SecretFaceManager.class) {
                if (instance == null) {
                    instance = new SecretFaceManager();
                }
            }
        }
        return instance;
    }

    public boolean isUnlocked() {
        return isUnlocked;
    }

    public void unlock() {
        isUnlocked = true;
        cancelAutoLock();
    }

    public void lock() {
        isUnlocked = false;
        cancelAutoLock();
    }

    public boolean registerSecretTap() {
        long now = System.currentTimeMillis();
        if (now - lastTapTime > TAP_RESET_MS) {
            tapCount = 0;
        }
        lastTapTime = now;
        tapCount++;

        if (tapCount >= 3) {
            tapCount = 0;
            return true;
        }
        return false;
    }

    public boolean shouldHideDialog(long dialogId) {
        if (isUnlocked) {
            return false;
        }
        return DialogObject.isEncryptedDialog(dialogId);
    }

    public boolean canShowCamouflageNotification() {
        long now = System.currentTimeMillis();
        if (now - lastCamoNotificationTime > CAMO_COOLDOWN_MS) {
            lastCamoNotificationTime = now;
            return true;
        }
        return false;
    }

    public static String getCamoTitle() {
        return "Telegram Premium";
    }

    public static String getCamoMessage() {
        return "Unlock doubled limits, faster downloads, and exclusive features.";
    }

    public void scheduleAutoLock() {
        cancelAutoLock();
        autoLockRunnable = this::lock;
        handler.postDelayed(autoLockRunnable, AUTO_LOCK_DELAY_MS);
    }

    public void cancelAutoLock() {
        if (autoLockRunnable != null) {
            handler.removeCallbacks(autoLockRunnable);
            autoLockRunnable = null;
        }
    }
}
