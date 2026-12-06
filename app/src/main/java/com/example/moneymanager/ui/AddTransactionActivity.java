package com.example.moneymanager.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

import com.example.moneymanager.R;
import com.example.moneymanager.model.Transaction;
import com.example.moneymanager.model.TransactionRepository;
import com.example.moneymanager.util.FormatUtils;
import com.example.moneymanager.util.IntentKeys;

public class AddTransactionActivity extends BaseActivity
        implements DatePickerDialog.OnDateSetListener, TimePickerDialog.OnTimeSetListener {

    private static final String STATE_TIME = "state_time";
    private static final String STATE_TYPE = "state_type";
    private static final String STATE_CATEGORY = "state_category";
    private static final String STATE_SIGNATURE = "state_signature";

    private TransactionRepository repo;
    private Transaction editing;     // null = mode tambah

    private TextInputLayout tilTitle, tilAmount;
    private TextInputEditText etTitle, etAmount, etNote;
    private RadioGroup rgType;
    private Spinner spCategory;
    private Button btnDate, btnTime;
    private CheckBox cbRecurring;
    private SwitchMaterial swImportant;
    private SeekBar seekNecessity;
    private TextView tvNecessity;
    private View groupNecessity;

    private final Calendar calendar = Calendar.getInstance();
    private int currentType = Transaction.TYPE_EXPENSE;
    private String initialSignature = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);
        setupToolbar(true);
        repo = TransactionRepository.getInstance();

        bindViews();

        long editId = getIntent().getLongExtra(IntentKeys.EXTRA_TRANSACTION_ID, -1);
        editing = editId >= 0 ? repo.getById(editId) : null;
        setTitle(editing != null ? R.string.title_edit : R.string.title_add);

        int categoryIndex = 0;
        if (savedInstanceState != null) {
            currentType = savedInstanceState.getInt(STATE_TYPE, Transaction.TYPE_EXPENSE);
            calendar.setTimeInMillis(savedInstanceState.getLong(STATE_TIME, System.currentTimeMillis()));
            categoryIndex = savedInstanceState.getInt(STATE_CATEGORY, 0);
            initialSignature = savedInstanceState.getString(STATE_SIGNATURE, "");
        } else if (editing != null) {
            currentType = editing.getType();
            calendar.setTimeInMillis(editing.getTimeMillis());
            etTitle.setText(editing.getTitle());
            etAmount.setText(String.valueOf(editing.getAmount()));
            etNote.setText(editing.getNote());
            cbRecurring.setChecked(editing.isRecurring());
            swImportant.setChecked(editing.isImportant());
            seekNecessity.setProgress(Math.max(editing.getNecessity(), 1) - 1);
            categoryIndex = indexOfCategory(editing.getType(), editing.getCategory());
        } else {
            prefillFromSharedText(getIntent());
        }

        rgType.check(currentType == Transaction.TYPE_INCOME ? R.id.rb_income : R.id.rb_expense);
        applyTypeUi(currentType, categoryIndex);
        updateNecessityLabel();
        updateDateTimeButtons();
        setupListeners();

        if (savedInstanceState == null) {
            initialSignature = buildSignature();
            etTitle.requestFocus();   // kursor awal di kolom judul
        }

        // Tombol Back: minta konfirmasi bila ada isian yang belum disimpan
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (hasChanges()) {
                    DialogUtils.confirm(AddTransactionActivity.this, R.string.dlg_discard_title,
                            getString(R.string.dlg_discard_msg), R.string.dlg_discard_ok,
                            () -> finishCancelled());
                } else {
                    finishCancelled();
                }
            }
        });
    }

    private void bindViews() {
        tilTitle = findViewById(R.id.til_title);
        tilAmount = findViewById(R.id.til_amount);
        etTitle = findViewById(R.id.et_title);
        etAmount = findViewById(R.id.et_amount);
        etNote = findViewById(R.id.et_note);
        rgType = findViewById(R.id.rg_type);
        spCategory = findViewById(R.id.spinner_category);
        btnDate = findViewById(R.id.btn_pick_date);
        btnTime = findViewById(R.id.btn_pick_time);
        cbRecurring = findViewById(R.id.cb_recurring);
        swImportant = findViewById(R.id.sw_important);
        seekNecessity = findViewById(R.id.seek_necessity);
        tvNecessity = findViewById(R.id.tv_necessity);
        groupNecessity = findViewById(R.id.group_necessity);
    }

    private void setupListeners() {
        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            currentType = checkedId == R.id.rb_income ? Transaction.TYPE_INCOME : Transaction.TYPE_EXPENSE;
            applyTypeUi(currentType, 0);
        });

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d(TAG, "Kategori dipilih: " + parent.getItemAtPosition(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        seekNecessity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateNecessityLabel();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        btnDate.setOnClickListener(v ->
                DatePickerFragment.newInstance(calendar.getTimeInMillis())
                        .show(getSupportFragmentManager(), "datePicker"));
        btnTime.setOnClickListener(v ->
                TimePickerFragment.newInstance(calendar.getTimeInMillis())
                        .show(getSupportFragmentManager(), "timePicker"));

        findViewById(R.id.btn_save).setOnClickListener(v -> save());
        findViewById(R.id.btn_cancel).setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());
    }

    /** Mengisi pilihan kategori sesuai jenis, dan menampilkan SeekBar hanya untuk Pengeluaran. */
    private void applyTypeUi(int type, int categoryIndex) {
        int arrayRes = type == Transaction.TYPE_INCOME ? R.array.categories_income : R.array.categories_expense;
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, arrayRes,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);
        if (categoryIndex >= 0 && categoryIndex < adapter.getCount()) {
            spCategory.setSelection(categoryIndex);
        }
        groupNecessity.setVisibility(type == Transaction.TYPE_EXPENSE ? View.VISIBLE : View.GONE);
    }

    private int indexOfCategory(int type, String category) {
        String[] names = getResources().getStringArray(
                type == Transaction.TYPE_INCOME ? R.array.categories_income : R.array.categories_expense);
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(category)) return i;
        }
        return 0;
    }

    /** Menerima teks dari aplikasi lain. Aktif setelah intent filter ditambahkan nanti. */
    private void prefillFromSharedText(Intent intent) {
        if (intent != null && Intent.ACTION_SEND.equals(intent.getAction())
                && "text/plain".equals(intent.getType())) {
            String shared = intent.getStringExtra(Intent.EXTRA_TEXT);
            if (shared != null) {
                etNote.setText(shared);
                Toast.makeText(this, R.string.msg_received_shared, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateNecessityLabel() {
        tvNecessity.setText(getString(R.string.necessity_format, seekNecessity.getProgress() + 1));
    }

    private void updateDateTimeButtons() {
        btnDate.setText(FormatUtils.formatDate(calendar.getTimeInMillis()));
        btnTime.setText(FormatUtils.formatTime(calendar.getTimeInMillis()));
    }

    // ---- hasil dari pemilih tanggal dan jam ----

    @Override
    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month);
        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
        updateDateTimeButtons();
    }

    @Override
    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
        calendar.set(Calendar.MINUTE, minute);
        updateDateTimeButtons();
    }

    // ---- simpan ----

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString();
    }

    private void save() {
        String title = text(etTitle).trim();
        String amountText = text(etAmount).trim();
        tilTitle.setError(null);
        tilAmount.setError(null);

        if (title.isEmpty()) {
            tilTitle.setError(getString(R.string.err_title_required));
            etTitle.requestFocus();
            return;
        }
        long amount;
        try {
            amount = Long.parseLong(amountText);
        } catch (NumberFormatException e) {
            amount = 0;
        }
        if (amount <= 0) {
            tilAmount.setError(getString(R.string.err_amount_invalid));
            etAmount.requestFocus();
            Toast.makeText(getApplicationContext(), R.string.err_amount_invalid, Toast.LENGTH_SHORT).show();
            return;
        }

        String category = String.valueOf(spCategory.getSelectedItem());
        String note = text(etNote).trim();
        int necessity = currentType == Transaction.TYPE_EXPENSE ? seekNecessity.getProgress() + 1 : 0;
        String message;

        if (editing != null) {
            editing.setTitle(title);
            editing.setAmount(amount);
            editing.setType(currentType);
            editing.setCategory(category);
            editing.setNote(note);
            editing.setTimeMillis(calendar.getTimeInMillis());
            editing.setRecurring(cbRecurring.isChecked());
            editing.setImportant(swImportant.isChecked());
            editing.setNecessity(necessity);
            repo.update(editing);
            message = getString(R.string.msg_updated, title);
        } else {
            repo.add(new Transaction(title, amount, currentType, category, note,
                    calendar.getTimeInMillis(), cbRecurring.isChecked(), swImportant.isChecked(), necessity));
            message = getString(R.string.msg_added, title);
        }
        Log.d(TAG, "Disimpan: " + message);

        // Kirim pesan balik ke layar utama
        Intent result = new Intent();
        result.putExtra(IntentKeys.EXTRA_RESULT_MESSAGE, message);
        setResult(RESULT_OK, result);
        finish();
    }

    private void finishCancelled() {
        setResult(RESULT_CANCELED);
        finish();
    }

    /** Rangkuman isi formulir, untuk mendeteksi perubahan yang belum disimpan. */
    private String buildSignature() {
        return text(etTitle) + "|" + text(etAmount) + "|" + text(etNote) + "|" + currentType + "|"
                + spCategory.getSelectedItemPosition() + "|" + calendar.getTimeInMillis() + "|"
                + cbRecurring.isChecked() + "|" + swImportant.isChecked() + "|" + seekNecessity.getProgress();
    }

    private boolean hasChanges() {
        return !buildSignature().equals(initialSignature);
    }

    /** Panah kembali di bilah judul diperlakukan seperti tombol Back. */
    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TYPE, currentType);
        outState.putLong(STATE_TIME, calendar.getTimeInMillis());
        outState.putInt(STATE_CATEGORY, spCategory.getSelectedItemPosition());
        outState.putString(STATE_SIGNATURE, initialSignature);
    }
}