package com.example.oneapp;

import android.os.Bundle;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.ShapeAppearanceModel;

public class ImageViewActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_view);

        // Back button
        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        // ── Programmatic Approach ──────────────────────────────────────
        LinearLayout programmaticContainer = findViewById(R.id.programmaticContainer);

        ShapeableImageView programmaticImage = new ShapeableImageView(this);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                dpToPx(220),
                dpToPx(220)
        );
        programmaticImage.setLayoutParams(params);
        programmaticImage.setImageResource(R.drawable.joey);
        programmaticImage.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);

        ShapeAppearanceModel shapeModel = new ShapeAppearanceModel()
                .toBuilder()
                .setAllCorners(CornerFamily.ROUNDED, dpToPx(50))
                .build();

        programmaticImage.setShapeAppearanceModel(shapeModel);
        programmaticContainer.addView(programmaticImage);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}