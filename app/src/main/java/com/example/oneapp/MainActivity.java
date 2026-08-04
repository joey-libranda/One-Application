package com.example.oneapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Image View
        LinearLayout cardImageView = findViewById(R.id.cardImageView);
        cardImageView.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ImageViewActivity.class))
        );

        // Bluetooth
        LinearLayout cardBluetooth = findViewById(R.id.cardBluetooth);
        cardBluetooth.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, BluetoothActivity.class))
        );

        // Camera
        LinearLayout cardCamera = findViewById(R.id.cardCamera);
        cardCamera.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CameraActivity.class))
        );
    }
}