package com.example.moneymanager.ui;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.ContextMenu;
import android.view.GestureDetector;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.example.moneymanager.R;
import com.example.moneymanager.model.Transaction;
import com.example.moneymanager.model.TransactionRepository;
import com.example.moneymanager.util.FinanceUtils;
import com.example.moneymanager.util.FormatUtils;
import com.example.moneymanager.util.IntentKeys;
import com.example.moneymanager.util.IntentUtils;

/**
 * Halaman utama. Menerapkan antara lain:
 * - Layout: DrawerLayout, CoordinatorLayout, ConstraintLayout (ringkasan), ViewPager2 + TabLayout
 * - Navigasi: navigation drawer, tabs & swipe, back navigation (double-back untuk keluar)
 * - Menu: options menu (app bar), context menu (tekan lama ringkasan), contextual action bar & popup (di fragment)
 * - Kontrol: FAB, gesture (double-tap), dialog konfirmasi
 * - Activity: explicit intent + Activity Result API, lifecycle (log di BaseActivity), save instance state
 */
public class MainActivity extends BaseActivity implements TransactionRepository.Listener {

    private static final String STATE_LAST_ACTION = "state_last_action";
    private static final String STATE_HIDDEN = "state_amounts_hidden";

    private TransactionRepository repo;
    private DrawerLayout drawer;
    private TextView tvBalance, tvIncome, tvExpense, tvRatio, tvLastAction;
    private ProgressBar progressRatio;
    private FloatingActionButton fab;

    private String lastAction = "";
    private boolean amountsHidden = false;
    private boolean backPressedOnce = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    /**
     * Pengganti startActivityForResult()/onActivityResult() (yang sudah deprecated).
     */
    private final ActivityResultLauncher<Intent> formLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                Intent data = result.getData();
                if (result.getResultCode() == RESULT_OK && data != null) {
                    String msg = data.getStringExtra(IntentKeys.EXTRA_RESULT_MESSAGE);
                    if (msg != null) showMessage(msg);
                }
            });

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        repo = TransactionRepository.getInstance();
        repo.seedSampleData(System.currentTimeMillis());

        // Pulihkan state sederhana (Sesi 2.2: restoring in onCreate)
        if (savedInstanceState != null) {
            lastAction = savedInstanceState.getString(STATE_LAST_ACTION, "");
            amountsHidden = savedInstanceState.getBoolean(STATE_HIDDEN, false);
        }

        setupToolbar(false);
        Toolbar toolbar = findViewById(R.id.toolbar);

        // Navigation drawer
        drawer = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar,
                R.string.nav_open, R.string.nav_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        NavigationView navView = findViewById(R.id.nav_view);
        navView.setNavigationItemSelectedListener(this::onNavigationItemSelected);

        // Ringkasan (ConstraintLayout)
        tvBalance = findViewById(R.id.tv_balance);
        tvIncome = findViewById(R.id.tv_income);
        tvExpense = findViewById(R.id.tv_expense);
        tvRatio = findViewById(R.id.tv_ratio);
        tvLastAction = findViewById(R.id.tv_last_action);
        progressRatio = findViewById(R.id.progress_ratio);

        // Context menu pada ringkasan (tekan lama) + gesture double-tap
        View summary = findViewById(R.id.summary_container);
        registerForContextMenu(summary);
        final GestureDetector detector = new GestureDetector(this,
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent e) {
                        return true;
                    }

                    @Override
                    public boolean onDoubleTap(MotionEvent e) {
                        amountsHidden = !amountsHidden;
                        updateSummary();
                        return true;
                    }
                });
        summary.setOnTouchListener((v, event) -> {
            detector.onTouchEvent(event);
            return false;   // biarkan long-press (context menu) tetap bekerja
        });

        // Tab + ViewPager2 (lateral navigation)
        ViewPager2 pager = findViewById(R.id.pager);
        pager.setAdapter(new TransactionPagerAdapter(this));
        TabLayout tabLayout = findViewById(R.id.tab_layout);
        final int[] tabTitles = {R.string.tab_all, R.string.tab_income, R.string.tab_expense};
        new TabLayoutMediator(tabLayout, pager, (tab, position) -> tab.setText(tabTitles[position])).attach();

        // Floating Action Button -> Activity tambah transaksi
        fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> openAdd());

        // Tombol Back: tutup drawer dulu, lalu "tekan sekali lagi untuk keluar"
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else if (backPressedOnce) {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                } else {
                    backPressedOnce = true;
                    Toast.makeText(getApplicationContext(), R.string.msg_press_back_again,
                            Toast.LENGTH_SHORT).show();
                    handler.postDelayed(() -> backPressedOnce = false, 2000);
                }
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        repo.addListener(this);
        updateSummary();
    }

    @Override
    protected void onStop() {
        super.onStop();
        repo.removeListener(this);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_LAST_ACTION, lastAction);
        outState.putBoolean(STATE_HIDDEN, amountsHidden);
    }

    @Override
    public void onTransactionsChanged() {
        updateSummary();
    }

    // ---------------------------------------------------------------- ringkasan

    private void updateSummary() {
        long income = repo.totalIncome();
        long expense = repo.totalExpense();
        double ratio = FinanceUtils.expenseRatioPercent(income, expense);

        tvBalance.setText(money(income - expense));
        tvIncome.setText(getString(R.string.summary_income, money(income)));
        tvExpense.setText(getString(R.string.summary_expense, money(expense)));
        tvRatio.setText(getString(R.string.summary_ratio, ratio));
        progressRatio.setProgress(FinanceUtils.progressValue(ratio));
        tvLastAction.setText(lastAction);
        tvLastAction.setVisibility(lastAction.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private String money(long amount) {
        return amountsHidden ? getString(R.string.amount_hidden) : FormatUtils.formatRupiah(amount);
    }

    private String buildSummaryText() {
        return getString(R.string.share_summary_body,
                FormatUtils.formatRupiah(repo.balance()),
                FormatUtils.formatRupiah(repo.totalIncome()),
                FormatUtils.formatRupiah(repo.totalExpense()),
                repo.count());
    }

    private void showMessage(String message) {
        lastAction = message;
        updateSummary();
        Snackbar.make(findViewById(R.id.coordinator), message, Snackbar.LENGTH_SHORT)
                .setAnchorView(fab)
                .show();
    }

    // ---------------------------------------------------------------- aksi (dipanggil Fragment)

    public void openAdd() {
        formLauncher.launch(new Intent(this, AddTransactionActivity.class));   // explicit intent
    }

    public void openEdit(long id) {
        Intent intent = new Intent(this, AddTransactionActivity.class);
        intent.putExtra(IntentKeys.EXTRA_TRANSACTION_ID, id);                   // kirim data lewat extras
        formLauncher.launch(intent);
    }

    public void openDetail(long id) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(IntentKeys.EXTRA_TRANSACTION_ID, id);
        formLauncher.launch(intent);
    }

    public void confirmDelete(final long id) {
        final Transaction t = repo.getById(id);
        if (t == null) return;
        DialogUtils.confirm(this, R.string.dlg_delete_title,
                getString(R.string.dlg_delete_msg, t.getTitle()), R.string.btn_delete, () -> {
                    repo.delete(id);
                    showMessage(getString(R.string.msg_deleted, t.getTitle()));
                });
    }

    public void confirmDeleteMany(Collection<Long> ids) {
        final List<Long> copy = new ArrayList<>(ids);
        DialogUtils.confirm(this, R.string.dlg_delete_title,
                getString(R.string.dlg_delete_many_msg, copy.size()), R.string.btn_delete, () -> {
                    repo.deleteAll(copy);
                    showMessage(getString(R.string.msg_deleted_many, copy.size()));
                });
    }

    // ---------------------------------------------------------------- navigation drawer

    private boolean onNavigationItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_add) {
            openAdd();
        } else if (id == R.id.nav_platform) {
            startActivity(new Intent(this, PlatformInfoActivity.class));
        } else if (id == R.id.nav_about) {
            startActivity(new Intent(this, AboutActivity.class));
        } else if (id == R.id.nav_share_app) {
            IntentUtils.shareText(this, getString(R.string.app_name), getString(R.string.share_app_text));
        }
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    // ---------------------------------------------------------------- options menu (app bar)

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        int checkedId;
        switch (repo.getSortMode()) {
            case TransactionRepository.SORT_DATE_ASC:
                checkedId = R.id.sort_date_asc;
                break;
            case TransactionRepository.SORT_AMOUNT_DESC:
                checkedId = R.id.sort_amount_desc;
                break;
            default:
                checkedId = R.id.sort_date_desc;
                break;
        }
        MenuItem current = menu.findItem(checkedId);
        if (current != null) current.setChecked(true);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_share_summary) {
            IntentUtils.shareText(this, getString(R.string.share_summary_subject), buildSummaryText());
            return true;
        } else if (id == R.id.sort_date_desc) {
            item.setChecked(true);
            repo.setSortMode(TransactionRepository.SORT_DATE_DESC);
            return true;
        } else if (id == R.id.sort_date_asc) {
            item.setChecked(true);
            repo.setSortMode(TransactionRepository.SORT_DATE_ASC);
            return true;
        } else if (id == R.id.sort_amount_desc) {
            item.setChecked(true);
            repo.setSortMode(TransactionRepository.SORT_AMOUNT_DESC);
            return true;
        } else if (id == R.id.action_clear_all) {
            DialogUtils.confirm(this, R.string.dlg_clear_title, getString(R.string.dlg_clear_msg),
                    R.string.btn_delete, () -> {
                        repo.clear();
                        showMessage(getString(R.string.msg_cleared));
                    });
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ---------------------------------------------------------------- context menu (tekan lama ringkasan)

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.summary_container) {
            getMenuInflater().inflate(R.menu.menu_context_summary, menu);
            menu.setHeaderTitle(R.string.ctx_title);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.ctx_share) {
            IntentUtils.shareText(this, getString(R.string.share_summary_subject), buildSummaryText());
            return true;
        } else if (id == R.id.ctx_copy) {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), buildSummaryText()));
                Toast.makeText(this, R.string.msg_copied, Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.ctx_toggle_hide) {
            amountsHidden = !amountsHidden;
            updateSummary();
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
