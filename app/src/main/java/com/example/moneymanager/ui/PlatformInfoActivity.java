package com.example.moneymanager.ui;

import android.content.Context;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.moneymanager.R;
import com.example.moneymanager.util.AndroidVersionUtils;

/**
 * Materi Sesi 1 (Introduction to Android): ekosistem, arsitektur platform (Android stack),
 * versi Android, dan sensor. Tumpukan layer dibuat lewat KODE JAVA (bukan XML).
 */
public class PlatformInfoActivity extends BaseActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_platform_info);
        setupToolbar(true);

        buildAndroidStack();
        showDeviceInfo();
    }

    private void buildAndroidStack() {
        LinearLayout container = findViewById(R.id.stack_container);
        final String[] names = getResources().getStringArray(R.array.android_stack_names);
        final String[] details = getResources().getStringArray(R.array.android_stack_details);
        final int[] colors = {R.color.layer_apps, R.color.layer_framework, R.color.layer_native,
                R.color.layer_hal, R.color.layer_kernel};

        int padding = getResources().getDimensionPixelSize(R.dimen.spacing_medium);
        int gap = getResources().getDimensionPixelSize(R.dimen.spacing_small);

        for (int i = 0; i < names.length; i++) {
            TextView layer = new TextView(this);            // 'this' = Context
            layer.setText(names[i]);
            layer.setTextColor(Color.WHITE);
            layer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);   // sp untuk teks
            layer.setGravity(Gravity.CENTER);
            layer.setPadding(padding, padding, padding, padding);
            layer.setBackgroundColor(ContextCompat.getColor(this, colors[i]));

            final String detail = details[i];
            layer.setOnClickListener(v -> Toast.makeText(this, detail, Toast.LENGTH_LONG).show());

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, gap);
            container.addView(layer, params);
        }
    }

    private void showDeviceInfo() {
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int widthDp = Math.round(metrics.widthPixels / metrics.density);

        SensorManager sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        int sensorCount = sensorManager == null ? 0 : sensorManager.getSensorList(Sensor.TYPE_ALL).size();

        String info = getString(R.string.device_info_format,
                Build.MANUFACTURER, Build.MODEL,
                Build.VERSION.RELEASE, AndroidVersionUtils.releaseName(Build.VERSION.SDK_INT),
                Build.VERSION.SDK_INT,
                metrics.widthPixels, metrics.heightPixels, metrics.density, widthDp,
                sensorCount);
        TextView tv = findViewById(R.id.tv_device_info);
        tv.setText(info);
    }
}
