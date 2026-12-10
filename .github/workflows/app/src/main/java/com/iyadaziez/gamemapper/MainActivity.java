package com.iyadaziez.gamemapper;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {

    private OverlayManager overlayManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        overlayManager = new OverlayManager(this);

        Button btnOverlay = (Button) findViewById(R.id.btnOverlayPerm);
        Button btnAccess = (Button) findViewById(R.id.btnAccessibilityPerm);
        Button btnStart = (Button) findViewById(R.id.btnStartMapper);
        Button btnStop = (Button) findViewById(R.id.btnStopMapper);

        btnOverlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!Settings.canDrawOverlays(MainActivity.this)) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                } else {
                    Toast.makeText(MainActivity.this, "صلاحية الظهور مفعلة بالفعل", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnAccess.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                startActivity(intent);
            }
        });

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!Settings.canDrawOverlays(MainActivity.this)) {
                    Toast.makeText(MainActivity.this, "فعّل صلاحية الظهور أولاً!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (KeyMapperService.instance == null) {
                    Toast.makeText(MainActivity.this, "فعّل خدمة إمكانية الوصول أولاً!", Toast.LENGTH_SHORT).show();
                    return;
                }
                overlayManager.showDefaultButtons();
                Toast.makeText(MainActivity.this, "اسحب الأزرار لمكانها في اللعبة!", Toast.LENGTH_LONG).show();
            }
        });

        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                overlayManager.removeAllButtons();
            }
        });
    }
            }
