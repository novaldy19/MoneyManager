package com.example.moneymanager.ui;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.moneymanager.model.Transaction;
import com.example.moneymanager.model.TransactionRepository;

/** Adapter tab: Semua | Pemasukan | Pengeluaran (lateral navigation: tabs + swipe). */
public class TransactionPagerAdapter extends FragmentStateAdapter {

    public TransactionPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 1:
                return TransactionListFragment.newInstance(Transaction.TYPE_INCOME);
            case 2:
                return TransactionListFragment.newInstance(Transaction.TYPE_EXPENSE);
            case 0:
            default:
                return TransactionListFragment.newInstance(TransactionRepository.FILTER_ALL);
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
