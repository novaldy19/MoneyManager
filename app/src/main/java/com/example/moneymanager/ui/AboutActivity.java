package com.example.moneymanager.ui;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.moneymanager.R;
import com.example.moneymanager.util.IntentUtils;

/**
 * Halaman "Tentang": ScrollView, TextView dengan format <b>/<i> dari string resource,
 * autoLink web, TableLayout (peta penerapan materi), dan Implicit Intent (buka web, email, share).
 */
public class AboutActivity extends BaseActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        setupToolbar(true);

        // Context: Activity adalah Context-nya sendiri; getApplicationContext() = konteks seluruh aplikasi
        Log.d(TAG, "Application context package: " + getApplicationContext().getPackageName());

        findViewById(R.id.btn_open_site).setOnClickListener(v ->
                IntentUtils.openUrl(this, getString(R.string.about_site_url)));
        findViewById(R.id.btn_email_dev).setOnClickListener(v ->
                IntentUtils.sendEmail(this, getString(R.string.about_email),
                        getString(R.string.about_email_subject), getString(R.string.about_email_body)));
        findViewById(R.id.btn_share_app).setOnClickListener(v ->
                IntentUtils.shareText(this, getString(R.string.app_name), getString(R.string.share_app_text)));
    }
}
