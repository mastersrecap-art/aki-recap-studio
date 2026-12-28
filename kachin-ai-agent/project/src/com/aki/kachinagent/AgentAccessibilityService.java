package com.aki.kachinagent;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;

public class AgentAccessibilityService extends AccessibilityService {
    public static AgentAccessibilityService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // No-op by design: v1.0 only performs actions the user confirms in the app.
    }

    @Override
    public void onInterrupt() {}

    @Override
    public boolean onUnbind(android.content.Intent intent) {
        if (instance == this) instance = null;
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        if (instance == this) instance = null;
        super.onDestroy();
    }

    public boolean doAction(String action) {
        if (action == null) return false;
        try {
            if ("back".equals(action)) return performGlobalAction(GLOBAL_ACTION_BACK);
            if ("home".equals(action)) return performGlobalAction(GLOBAL_ACTION_HOME);
            if ("recents".equals(action)) return performGlobalAction(GLOBAL_ACTION_RECENTS);
            if ("clickCenter".equals(action)) {
                if (Build.VERSION.SDK_INT < 24) return false;
                DisplayMetrics dm = getResources().getDisplayMetrics();
                Path p = new Path();
                p.moveTo(dm.widthPixels / 2f, dm.heightPixels / 2f);
                GestureDescription g = new GestureDescription.Builder()
                    .addStroke(new GestureDescription.StrokeDescription(p, 0, 80))
                    .build();
                return dispatchGesture(g, null, null);
            }
        } catch (Exception ignored) {}
        return false;
    }
}
