package com.example.moneymanager.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ActionMode;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.moneymanager.R;
import com.example.moneymanager.model.Transaction;
import com.example.moneymanager.model.TransactionRepository;

/**
 * Satu halaman tab berisi RecyclerView. Menerapkan:
 * - Fragment (mini-Activity di dalam Activity) untuk tab
 * - Contextual Action Bar / ActionMode (tekan lama untuk memilih, lalu hapus)
 * - Popup menu pada tombol titik tiga di tiap item
 */
public class TransactionListFragment extends Fragment
        implements TransactionRepository.Listener, TransactionAdapter.Callbacks {

    private static final String ARG_TYPE = "arg_type";

    private int typeFilter;
    private TransactionRepository repo;
    private TransactionAdapter adapter;
    private TextView emptyView;
    private ActionMode actionMode;
    private OnBackPressedCallback actionModeBackCallback;

    public static TransactionListFragment newInstance(int typeFilter) {
        TransactionListFragment f = new TransactionListFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TYPE, typeFilter);
        f.setArguments(args);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        typeFilter = requireArguments().getInt(ARG_TYPE, TransactionRepository.FILTER_ALL);
        repo = TransactionRepository.getInstance();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transaction_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RecyclerView recyclerView = view.findViewById(R.id.rv_transactions);
        emptyView = view.findViewById(R.id.tv_empty);

        adapter = new TransactionAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        // Tombol Back menutup action mode lebih dulu (aktif hanya saat action mode berjalan)
        actionModeBackCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                if (actionMode != null) actionMode.finish();
            }
        };
        requireActivity().getOnBackPressedDispatcher()
                .addCallback(getViewLifecycleOwner(), actionModeBackCallback);
    }

    @Override
    public void onStart() {
        super.onStart();
        repo.addListener(this);
        reload();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (actionMode != null) actionMode.finish();
        repo.removeListener(this);
    }

    @Override
    public void onTransactionsChanged() {
        reload();
    }

    private void reload() {
        List<Transaction> data = repo.getAll(typeFilter);
        adapter.setItems(data);
        emptyView.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
        updateActionMode();
    }

    private MainActivity host() {
        return (MainActivity) requireActivity();
    }

    // ---------- TransactionAdapter.Callbacks ----------

    @Override
    public void onItemClick(Transaction t) {
        if (actionMode != null) {
            adapter.toggleSelection(t.getId());
            updateActionMode();
        } else {
            host().openDetail(t.getId());   // descendant navigation: daftar -> detail
        }
    }

    @Override
    public void onItemLongClick(Transaction t) {
        if (actionMode == null) {
            actionMode = ((AppCompatActivity) requireActivity()).startSupportActionMode(actionModeCallback);
        }
        adapter.toggleSelection(t.getId());
        updateActionMode();
    }

    @Override
    public void onItemMenuClick(View anchor, final Transaction t) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_popup_item, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_edit) {
                host().openEdit(t.getId());
                return true;
            } else if (id == R.id.popup_delete) {
                host().confirmDelete(t.getId());
                return true;
            }
            return false;
        });
        popup.show();
    }

    // ---------- Contextual action bar ----------

    private void updateActionMode() {
        if (actionMode == null) return;
        int count = adapter.getSelectedCount();
        if (count == 0) {
            actionMode.finish();
        } else {
            actionMode.setTitle(getString(R.string.cab_selected, count));
        }
    }

    private final ActionMode.Callback actionModeCallback = new ActionMode.Callback() {
        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            mode.getMenuInflater().inflate(R.menu.menu_cab, menu);
            actionModeBackCallback.setEnabled(true);
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            return false;
        }

        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            if (item.getItemId() == R.id.action_delete_selected) {
                host().confirmDeleteMany(adapter.getSelectedIds());
                return true;
            }
            return false;
        }

        @Override
        public void onDestroyActionMode(ActionMode mode) {
            actionMode = null;
            actionModeBackCallback.setEnabled(false);
            adapter.clearSelection();
        }
    };
}
