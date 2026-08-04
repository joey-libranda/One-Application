package com.example.oneapp;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class CameraActivity extends AppCompatActivity {

    public static final int MY_PERMISSIONS_REQUEST_CAMERA = 100;
    public static final String ALLOW_KEY = "ALLOWED";
    public static final String CAMERA_PREF = "camera_pref";

    private LinearLayout openCameraButton;
    private LinearLayout settingsButton;
    private TextView statusText;
    private View statusDot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);

        // Back button
        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        openCameraButton = findViewById(R.id.open_camera_button);
        settingsButton   = findViewById(R.id.settings_button);
        statusText       = findViewById(R.id.status_text);
        statusDot        = findViewById(R.id.statusDot);

        openCameraButton.setOnClickListener(v -> handleCameraRequest());
        settingsButton.setOnClickListener(v -> openAppSettings());

        updateStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh status when returning from Settings
        updateStatus();
    }

    // ── Permission check ───────────────────────────────────────────────────

    private void handleCameraRequest() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            if (getFromPref(this, ALLOW_KEY)) {
                showSettingsAlert();
            } else if (ActivityCompat.shouldShowRequestPermissionRationale(
                    this, Manifest.permission.CAMERA)) {
                showAlert();
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.CAMERA},
                        MY_PERMISSIONS_REQUEST_CAMERA);
            }
        } else {
            openCamera();
        }
    }

    // ── Status UI ──────────────────────────────────────────────────────────

    private void updateStatus() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            statusText.setText("Status: Permission Granted ✓");
            statusText.setTextColor(Color.parseColor("#10B981"));
            statusDot.setBackgroundResource(R.drawable.bg_dot_green);
            openCameraButton.setAlpha(1.0f);
            settingsButton.setVisibility(View.GONE);
        } else if (getFromPref(this, ALLOW_KEY)) {
            statusText.setText("Status: Permission Denied ✗");
            statusText.setTextColor(Color.parseColor("#EF4444"));
            statusDot.setBackgroundResource(R.drawable.bg_dot_red);
            openCameraButton.setAlpha(0.5f);
            settingsButton.setVisibility(View.VISIBLE);
        } else {
            statusText.setText("Status: Permission Required");
            statusText.setTextColor(Color.parseColor("#F59E0B"));
            statusDot.setBackgroundResource(R.drawable.bg_dot_yellow);
            openCameraButton.setAlpha(1.0f);
            settingsButton.setVisibility(View.GONE);
        }
    }

    // ── Camera ─────────────────────────────────────────────────────────────

    private void openCamera() {
        Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
        startActivity(intent);
    }

    private void openAppSettings() {
        final Intent i = new Intent();
        i.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        i.addCategory(Intent.CATEGORY_DEFAULT);
        i.setData(Uri.parse("package:" + getPackageName()));
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        i.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
        i.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        startActivity(i);
    }

    // ── Dialogs ────────────────────────────────────────────────────────────

    private void showAlert() {
        new AlertDialog.Builder(this)
                .setTitle("Camera Permission")
                .setMessage("This app needs access to your camera to capture photos.")
                .setNegativeButton("DENY", (dialog, which) -> {
                    dialog.dismiss();
                    updateStatus();
                })
                .setPositiveButton("ALLOW", (dialog, which) -> {
                    dialog.dismiss();
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.CAMERA},
                            MY_PERMISSIONS_REQUEST_CAMERA);
                })
                .show();
    }

    private void showSettingsAlert() {
        new AlertDialog.Builder(this)
                .setTitle("Camera Permission")
                .setMessage("Camera permission was denied. Please enable it in Settings.")
                .setNegativeButton("CANCEL", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("SETTINGS", (dialog, which) -> {
                    dialog.dismiss();
                    openAppSettings();
                })
                .show();
    }

    // ── Permission result ──────────────────────────────────────────────────

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == MY_PERMISSIONS_REQUEST_CAMERA) {
            for (int i = 0; i < permissions.length; i++) {
                if (grantResults[i] == PackageManager.PERMISSION_DENIED) {
                    boolean showRationale = ActivityCompat
                            .shouldShowRequestPermissionRationale(this, permissions[i]);
                    if (showRationale) {
                        showAlert();
                    } else {
                        saveToPreferences(this, ALLOW_KEY, true);
                    }
                } else {
                    Toast.makeText(this,
                            "Camera permission granted!", Toast.LENGTH_SHORT).show();
                    openCamera();
                }
            }
            updateStatus();
        }
    }

    // ── SharedPreferences helpers ──────────────────────────────────────────

    public static void saveToPreferences(Context context, String key, Boolean allowed) {
        SharedPreferences myPrefs = context.getSharedPreferences(
                CAMERA_PREF, Context.MODE_PRIVATE);
        myPrefs.edit().putBoolean(key, allowed).apply();
    }

    public static Boolean getFromPref(Context context, String key) {
        SharedPreferences myPrefs = context.getSharedPreferences(
                CAMERA_PREF, Context.MODE_PRIVATE);
        return myPrefs.getBoolean(key, false);
    }
}