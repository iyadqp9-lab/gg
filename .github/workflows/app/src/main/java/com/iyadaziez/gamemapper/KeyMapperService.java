package com.iyadaziez.gamemapper;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import java.util.HashMap;
import java.util.Map;

public class KeyMapperService extends AccessibilityService {

    public static KeyMapperService instance;
    public static Map<Integer, float[]> keyCoordinates = new HashMap<Integer, float[]>();

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
        instance = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        instance = null;
    }

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        int keyCode = event.getKeyCode();

        if (keyCoordinates.containsKey(keyCode)) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                float[] coords = keyCoordinates.get(keyCode);
                if (coords != null) {
                    simulateTap(coords[0], coords[1]);
                }
            }
            return true;
        }
        return super.onKeyEvent(event);
    }

    public void simulateTap(float x, float y) {
        Path clickPath = new Path();
        clickPath.moveTo(x, y);

        GestureDescription.StrokeDescription clickStroke =
                new GestureDescription.StrokeDescription(clickPath, 0, 50);

        GestureDescription.Builder gestureBuilder = new GestureDescription.Builder();
        gestureBuilder.addStroke(clickStroke);

        dispatchGesture(gestureBuilder.build(), null, null);
    }
            }
