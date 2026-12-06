package com.example.moneymanager.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

import com.example.moneymanager.R;
import com.example.moneymanager.model.Transaction;
import com.example.moneymanager.model.TransactionRepository;
import com.example.moneymanager.util.FormatUtils;
import com.example.moneymanager.util.IntentKeys;
import com.example.moneymanager.util.IntentUtils;

public class DetailActivity extends BaseActivity {

    private TransactionRepository repo;
    private long transactionId;
    private Transaction current;

    private TextView tvTitle, tvAmount, tvType, tvCategory, tvDateTime, tvFlags, tvNote;

    private final ActivityResultLauncher<Intent> editLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    // Teruskan pesan "berhasil diubah" ke layar utama
                    setResult(RESULT_OK, result.getData());
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        setupToolbar(true);
        repo = TransactionRepository.getInstance();

        // Ambil id transaksi yang dikirim lewat Intent
        transactionId = getIntent().getLongExtra(IntentKeys.EXTRA_TRANSACTION_ID, -1);

        tvTitle = findViewById(R.id.tv_detail_title);
        tvAmount = findViewById(R.id.tv_detail_amount);
        tvType = findViewById(R.id.tv_detail_type);
        tvCategory = findViewById(R.id.tv_detail_category);
        tvDateTime = findViewById(R.id.tv_detail_datetime);
        tvFlags = findViewById(R.id.tv_detail_flags);
        tvNote = findViewById(R.id.tv_detail_note);

        findViewById(R.id.btn_share).setOnClickListener(v ->
                IntentUtils.shareText(this, getString(R.string.share_tx_subject), buildShareText()));

        findViewById(R.id.btn_web).setOnClickListener(v -> {
            if (current == null) return;
            String query = Uri.encode(current.getTitle() + " " + current.getCategory());
            IntentUtils.openUrl(this, "https://www.google.com/search?q=" + query);
        });

        findViewById(R.id.btn_email).setOnClickListener(v ->
                IntentUtils.sendEmail(this, null, getString(R.string.share_tx_subject), buildShareText()));

        findViewById(R.id.btn_edit).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddTransactionActivity.class);
            intent.putExtra(IntentKeys.EXTRA_TRANSACTION_ID, transactionId);
            editLauncher.launch(intent);
        });

        findViewById(R.id.btn_delete).setOnClickListener(v -> {
            if (current == null) return;
            final String title = current.getTitle();
            DialogUtils.confirm(this, R.string.dlg_delete_title, getString(R.string.dlg_delete_msg, title),
                    R.string.btn_delete, () -> {
                        repo.delete(transactionId);
                        Intent result = new Intent();
                        result.putExtra(IntentKeys.EXTRA_RESULT_MESSAGE, getString(R.string.msg_deleted, title));
                        setResult(RESULT_OK, result);
                        finish();
                    });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();   // muat ulang supaya hasil Ubah langsung terlihat
    }

    private void load() {
        current = repo.getById(transactionId);
        if (current == null) {
            Toast.makeText(this, R.string.err_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        int color = ContextCompat.getColor(this, current.isIncome() ? R.color.income : R.color.expense);
        tvTitle.setText(current.getTitle());
        tvAmount.setText((current.isIncome() ? "+ " : "- ") + FormatUtils.formatRupiah(current.getAmount()));
        tvAmount.setTextColor(color);
        tvType.setText(current.isIncome() ? R.string.type_income : R.string.type_expense);
        tvCategory.setText(current.getCategory());
        tvDateTime.setText(FormatUtils.formatDateTime(current.getTimeMillis()));

        List<String> flags = new ArrayList<>();
        if (current.isRecurring()) flags.add(getString(R.string.flag_recurring));
        if (current.isImportant()) flags.add(getString(R.string.flag_important));
        if (!current.isIncome()) flags.add(getString(R.string.necessity_format, current.getNecessity()));
        tvFlags.setText(flags.isEmpty() ? getString(R.string.none) : TextUtils.join(" • ", flags));

        String note = current.getNote();
        tvNote.setText(note == null || note.trim().isEmpty() ? getString(R.string.none) : note);
    }

    private String buildShareText() {
        if (current == null) return "";
        return getString(R.string.share_tx_body, current.getTitle(),
                getString(current.isIncome() ? R.string.type_income : R.string.type_expense),
                FormatUtils.formatRupiah(current.getAmount()), current.getCategory(),
                FormatUtils.formatDateTime(current.getTimeMillis()));
    }
}