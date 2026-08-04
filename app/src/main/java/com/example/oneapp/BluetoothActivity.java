package com.example.oneapp;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class BluetoothActivity extends AppCompatActivity {

    private BluetoothAdapter bluetoothAdapter;
    private LinearLayout enableButton;
    private LinearLayout disableButton;
    private TextView statusText;
    private TextView enableButtonText;
    private TextView disableButtonText;
    private View statusDot;

    private static final int REQUEST_BLUETOOTH_PERMISSIONS = 1;

    private final BroadcastReceiver bluetoothStateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(intent.getAction())) {
                updateStatus();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth);

        // Back button
        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        bluetoothAdapter    = BluetoothAdapter.getDefaultAdapter();
        enableButton        = findViewById(R.id.enable_button);
        disableButton       = findViewById(R.id.disable_button);
        statusText          = findViewById(R.id.status_text);
        statusDot           = findViewById(R.id.statusDot);
        enableButtonText    = findViewById(R.id.enable_button_text);
        disableButtonText   = findViewById(R.id.disable_button_text);

        if (bluetoothAdapter == null) {
            statusText.setText("Status: Not Supported");
            enableButton.setAlpha(0.4f);
            disableButton.setAlpha(0.4f);
            enableButton.setClickable(false);
            disableButton.setClickable(false);
            Toast.makeText(this, "Bluetooth not supported", Toast.LENGTH_SHORT).show();
            return;
        }

        enableButton.setOnClickListener(v -> enableBluetooth());
        disableButton.setOnClickListener(v -> disableBluetooth());

        IntentFilter filter = new IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED);
        registerReceiver(bluetoothStateReceiver, filter);

        requestBluetoothPermissions();
        updateStatus();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(bluetoothStateReceiver);
    }

    private void requestBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(this,
                    android.Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{
                                android.Manifest.permission.BLUETOOTH_CONNECT,
                                android.Manifest.permission.BLUETOOTH_SCAN
                        }, REQUEST_BLUETOOTH_PERMISSIONS);
            }
        }
    }

    private void updateStatus() {
        if (bluetoothAdapter == null) {
            statusText.setText("Status: Not Supported");
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                ActivityCompat.checkSelfPermission(this,
                        android.Manifest.permission.BLUETOOTH_CONNECT)
                        != PackageManager.PERMISSION_GRANTED) {
            statusText.setText("Status: Permission Needed");
            statusText.setTextColor(Color.parseColor("#F59E0B"));
            statusDot.setBackgroundResource(R.drawable.bg_dot_yellow);
            setButtonState(false);
            return;
        }

        if (bluetoothAdapter.isEnabled()) {
            statusText.setText("Status: Enabled ✓");
            statusText.setTextColor(Color.parseColor("#10B981"));
            statusDot.setBackgroundResource(R.drawable.bg_dot_green);
            setButtonState(true);
        } else {
            statusText.setText("Status: Disabled ✗");
            statusText.setTextColor(Color.parseColor("#EF4444"));
            statusDot.setBackgroundResource(R.drawable.bg_dot_red);
            setButtonState(false);
        }
    }

    /**
     * isEnabled = true  → Bluetooth is ON
     *   enableButton  → BLUE + white text  (active state)
     *   disableButton → GRAY + gray text   (dimmed state)
     *
     * isEnabled = false → Bluetooth is OFF
     *   enableButton  → GRAY + gray text   (dimmed state)
     *   disableButton → BLUE + white text  (active state)
     */
    private void setButtonState(boolean isEnabled) {
        if (isEnabled) {
            // Enable → BLUE (active)
            enableButton.setBackgroundResource(R.drawable.bg_button_cyan);
            enableButton.setAlpha(1.0f);
            enableButtonText.setTextColor(Color.parseColor("#FFFFFF"));

            // Disable → GRAY (dimmed)
            disableButton.setBackgroundResource(R.drawable.bg_button_gray);
            disableButton.setAlpha(0.6f);
            disableButtonText.setTextColor(Color.parseColor("#94A3B8"));
        } else {
            // Enable → GRAY (dimmed)
            enableButton.setBackgroundResource(R.drawable.bg_button_gray);
            enableButton.setAlpha(0.6f);
            enableButtonText.setTextColor(Color.parseColor("#94A3B8"));

            // Disable → BLUE (active)
            disableButton.setBackgroundResource(R.drawable.bg_button_cyan);
            disableButton.setAlpha(1.0f);
            disableButtonText.setTextColor(Color.parseColor("#FFFFFF"));
        }
    }

    private void enableBluetooth() {
        if (bluetoothAdapter == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                ActivityCompat.checkSelfPermission(this,
                        android.Manifest.permission.BLUETOOTH_CONNECT)
                        != PackageManager.PERMISSION_GRANTED) {
            requestBluetoothPermissions();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            Intent enableIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivity(enableIntent);
        } else {
            Toast.makeText(this, "Already enabled", Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressLint("MissingPermission")
    private void disableBluetooth() {
        if (bluetoothAdapter == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                ActivityCompat.checkSelfPermission(this,
                        android.Manifest.permission.BLUETOOTH_CONNECT)
                        != PackageManager.PERMISSION_GRANTED) {
            requestBluetoothPermissions();
            return;
        }

        if (bluetoothAdapter.isEnabled()) {
            bluetoothAdapter.disable();
            Toast.makeText(this, "Bluetooth disabled", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Already disabled", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_BLUETOOTH_PERMISSIONS) {
            updateStatus();
        }
    }
}