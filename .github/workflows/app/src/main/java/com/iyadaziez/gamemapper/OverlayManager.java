package com.iyadaziez.gamemapper;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Build;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

public class OverlayManager {

    private final Context context;
    private final WindowManager windowManager;
    private final List<View> overlayViews = new ArrayList<View>();

    public OverlayManager(Context context) {
        this.context = context;
        this.windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
    }

    public void showDefaultButtons() {
        if (!overlayViews.isEmpty()) return;

        addFloatingButton("W", KeyEvent.KEYCODE_W, 200, 300);
        addFloatingButton("A", KeyEvent.KEYCODE_A, 120, 380);
        addFloatingButton("S", KeyEvent.KEYCODE_S, 200, 460);
        addFloatingButton("D", KeyEvent.KEYCODE_D, 280, 380);
        addFloatingButton("SPC", KeyEvent.KEYCODE_SPACE, 800, 420);
        addFloatingButton("F", KeyEvent.KEYCODE_F, 720, 320);
    }

    @SuppressWarnings("deprecation")
    public void addFloatingButton(String label, final int keyCode, int startX, int startY) {
        LayoutInflater inflater = LayoutInflater.from(context);
        final View view = inflater.inflate(R.layout.overlay_button, null);
        TextView tvLabel = (TextView) view.findViewById(R.id.tvKeyLabel);
        tvLabel.setText(label);

        int layoutFlag = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = startX;
        params.y = startY;

        KeyMapperService.keyCoordinates.put(keyCode, new float[]{startX + 40, startY + 40});

        view.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        windowManager.updateViewLayout(view, params);

                        int[] loc = new int[2];
                        view.getLocationOnScreen(loc);
                        float centerX = loc[0] + (view.getWidth() / 2f);
                        float centerY = loc[1] + (view.getHeight() / 2f);
                        KeyMapperService.keyCoordinates.put(keyCode, new float[]{centerX, centerY});
                        return true;
                }
                return false;
            }
        });

        windowManager.addView(view, params);
        overlayViews.add(view);
    }

    public void removeAllButtons() {
        for (View v : overlayViews) {
            windowManager.removeView(v);
        }
        overlayViews.clear();
        KeyMapperService.keyCoordinates.clear();
    }
                          }
