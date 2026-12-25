package com.mansai.brawl;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

public class DodgeAccessibilityService extends AccessibilityService {
    private static volatile DodgeAccessibilityService instance;
    private long lastGesture;

    @Override public void onServiceConnected() { super.onServiceConnected(); instance=this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() { instance=null; }

    public static boolean isReady() { return instance!=null; }

    public static void requestMove(int dx, int dy) {
        DodgeAccessibilityService s=instance;
        if (s!=null) s.moveJoystick(dx,dy);
    }

    private void moveJoystick(int dx, int dy) {
        long now=System.currentTimeMillis();
        if (now-lastGesture<850) return;
        lastGesture=now;
        DisplayMetrics dm=new DisplayMetrics();
        WindowManager wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        if (wm==null) return;
        if (Build.VERSION.SDK_INT>=30) {
            Rect b=wm.getCurrentWindowMetrics().getBounds();
            dm.widthPixels=b.width(); dm.heightPixels=b.height();
        } else {
            wm.getDefaultDisplay().getRealMetrics(dm);
        }
        float x=dm.widthPixels*0.17f, y=dm.heightPixels*0.78f;
        float radius=Math.min(dm.widthPixels,dm.heightPixels)*0.10f;
        Path path=new Path();
        path.moveTo(x,y);
        path.lineTo(x+dx*radius,y+dy*radius);
        GestureDescription.StrokeDescription stroke=new GestureDescription.StrokeDescription(path,0,1100);
        dispatchGesture(new GestureDescription.Builder().addStroke(stroke).build(),null,null);
    }
}
