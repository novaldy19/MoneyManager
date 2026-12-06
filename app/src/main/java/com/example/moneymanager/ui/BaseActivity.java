package com.example.moneymanager.ui;

import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.moneymanager.R;
import com.example.moneymanager.util.InsetsUtils;

/**
 * Activity dasar: mencatat SEMUA callback lifecycle ke Logcat,
 * lihat dengan filter tag nama kelas, mis. "MainActivity". Coba putar layar,
 * tekan Back/Home, dan perhatikan urutan log-nya.
 */
public abstract class BaseActivity extends AppCompatActivity {

    // Gunakan nama kelas sebagai tag (praktik baik dari materi Logging)
    protected final String TAG = getClass().getSimpleName();

    /** Memasang Toolbar sebagai app bar (id: toolbar). */
    protected void setupToolbar(boolean showUpButton) {
        InsetsUtils.applySystemBarsPadding(findViewById(android.R.id.content));
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null && showUpButton) {
            bar.setDisplayHomeAsUpEnabled(true);   // tombol Up (ancestral navigation)
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        EdgeToEdge.enable(this);   // layar penuh; wajib dipanggil sebelum super.onCreate
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate -> savedInstanceState " + (savedInstanceState == null ? "null" : "ada"));
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        Log.d(TAG, "onSaveInstanceState");
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        Log.d(TAG, "onRestoreInstanceState");
    }
}
