package com.twd.gamesetting;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import android.util.DisplayMetrics;

public class VersionCodeActivity extends AppCompatActivity {
    private String TAG = "VersionCodeActivity";
    private TextView code_software;
    private TextView code_game;
    private TextView code_display;
    private TextView code_resolution;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.version_code_activity);

        code_software = findViewById(R.id.code_software);
        code_game = findViewById(R.id.code_game);
        code_display = findViewById(R.id.code_display);
        code_resolution = findViewById(R.id.code_resolution);

        setSoftwareNo();
        setGameNo();
        setDisplayNo();
        setResolutionNo();
    }

    private void setSoftwareNo(){
        String softwareNo = SystemPropertiesUtils.getProperty("ro.twd.version","V1.0.1_20261208");
        code_software.setText(softwareNo);
        Log.i(TAG, "setSoftwareNO: -----software = " + softwareNo);
    }

    private void setGameNo() {
        String packageName = "com.xugame.gameconsoleMenu";
        String versionName = null;
        try {
            PackageManager pm = getPackageManager();
            PackageInfo info = pm.getPackageInfo(packageName, 0);
            versionName = info.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "setGameNo: 未找到包 " + packageName, e);
        }
        Log.i(TAG, "setGameNo: versionName = " + versionName);
        code_game.setText(versionName);
    }
    private void setDisplayNo() {
        String displayId = SystemPropertiesUtils.getProperty("ro.build.display.id", null);
        code_display.setText(displayId);
        Log.i(TAG, "setDisplayNo: displayId = " + displayId);
    }

    private void setResolutionNo() {
        int widthPx;
        int heightPx;
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(dm);
        widthPx = dm.widthPixels;
        heightPx = dm.heightPixels;
        String resolution = widthPx + " x " + heightPx;
        code_resolution.setText(resolution);
        Log.i(TAG, "setResolutionNo: resolution = " + resolution);
    }
}