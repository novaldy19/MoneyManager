package com.example.moneymanager.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
public class TransactionRepository {
    public static final int FILTER_ALL = 0;
    public static final int SORT_DATE_DESC = 0;
    public static final int SORT_DATE_ASC = 1;
    public static final int SORT_AMOUNT_DESC = 2;

    /** Pendengar: dipanggil setiap data berubah. */
    public interface Listener {
        void onTransactionsChanged();
    }

    private static TransactionRepository instance;

    public static synchronized TransactionRepository getInstance() {
        if (instance == null) {
            instance = new TransactionRepository();
        }
        return instance;
    }

    private final List<Transaction> items = new ArrayList<>();
    private final List<Listener> listeners = new ArrayList<>();
    private long nextId = 1;
    private int sortMode = SORT_DATE_DESC;
    private boolean seeded = false;

    public TransactionRepository() {
    }

    // ---------- Tambah, ubah, hapus ----------

    public Transaction add(Transaction t) {
        t.setId(nextId++);
        items.add(t);
        notifyChanged();
        return t;
    }

    public boolean update(Transaction t) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == t.getId()) {
                items.set(i, t);
                notifyChanged();
                return true;
            }
        }
        return false;
    }

    public boolean delete(long id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == id) {
                items.remove(i);
                notifyChanged();
                return true;
            }
        }
        return false;
    }

    public int deleteAll(Collection<Long> ids) {
        int removed = 0;
        for (int i = items.size() - 1; i >= 0; i--) {
            if (ids.contains(items.get(i).getId())) {
                items.remove(i);
                removed++;
            }
        }
        if (removed > 0) notifyChanged();
        return removed;
    }

    public void clear() {
        items.clear();
        notifyChanged();
    }

    public Transaction getById(long id) {
        for (Transaction t : items) {
            if (t.getId() == id) return t;
        }
        return null;
    }

    public int count() {
        return items.size();
    }

    // ---------- Mengambil data ----------

    /** typeFilter: FILTER_ALL, Transaction.TYPE_INCOME, atau Transaction.TYPE_EXPENSE */
    public List<Transaction> getAll(int typeFilter) {
        List<Transaction> out = new ArrayList<>();
        for (Transaction t : items) {
            if (typeFilter == FILTER_ALL || t.getType() == typeFilter) {
                out.add(t);
            }
        }
        Collections.sort(out, comparatorFor(sortMode));
        return out;
    }

    public long totalIncome() {
        return total(Transaction.TYPE_INCOME);
    }

    public long totalExpense() {
        return total(Transaction.TYPE_EXPENSE);
    }

    public long balance() {
        return totalIncome() - totalExpense();
    }

    private long total(int type) {
        long sum = 0;
        for (Transaction t : items) {
            if (t.getType() == type) sum += t.getAmount();
        }
        return sum;
    }

    // ---------- Pengurutan ----------

    public int getSortMode() {
        return sortMode;
    }

    public void setSortMode(int sortMode) {
        this.sortMode = sortMode;
        notifyChanged();
    }

    private static Comparator<Transaction> comparatorFor(final int mode) {
        return new Comparator<Transaction>() {
            @Override
            public int compare(Transaction a, Transaction b) {
                int r;
                switch (mode) {
                    case SORT_DATE_ASC:
                        r = Long.compare(a.getTimeMillis(), b.getTimeMillis());
                        break;
                    case SORT_AMOUNT_DESC:
                        r = Long.compare(b.getAmount(), a.getAmount());
                        break;
                    case SORT_DATE_DESC:
                    default:
                        r = Long.compare(b.getTimeMillis(), a.getTimeMillis());
                        break;
                }
                if (r == 0) r = Long.compare(b.getId(), a.getId());
                return r;
            }
        };
    }

    // ---------- Pendengar perubahan ----------

    public void addListener(Listener l) {
        if (!listeners.contains(l)) listeners.add(l);
    }

    public void removeListener(Listener l) {
        listeners.remove(l);
    }

    private void notifyChanged() {
        for (Listener l : new ArrayList<>(listeners)) {
            l.onTransactionsChanged();
        }
    }

    // ---------- Data contoh ----------

    /** Mengisi data contoh satu kali saja supaya aplikasi tidak kosong saat pertama dibuka. */
    public void seedSampleData(long now) {
        if (seeded) return;
        seeded = true;
        final long day = 24L * 60 * 60 * 1000;
        add(new Transaction("Uang saku bulanan", 2_000_000, Transaction.TYPE_INCOME, "Uang Saku",
                "Kiriman dari orang tua", now - 6 * day, true, false, 0));
        add(new Transaction("Makan siang warteg", 18_000, Transaction.TYPE_EXPENSE, "Makanan",
                "Nasi + ayam + es teh", now - 5 * day, false, false, 4));
        add(new Transaction("Ongkos ojek ke kampus", 24_000, Transaction.TYPE_EXPENSE, "Transportasi",
                "", now - 4 * day, false, false, 4));
        add(new Transaction("Beli buku Pemrograman Android", 95_000, Transaction.TYPE_EXPENSE, "Pendidikan",
                "Referensi: https://developer.android.com", now - 3 * day, false, true, 5));
        add(new Transaction("Proyek freelance desain poster", 350_000, Transaction.TYPE_INCOME, "Freelance",
                "Klien: komunitas kampus", now - 2 * day, false, true, 0));
        add(new Transaction("Nonton bioskop", 50_000, Transaction.TYPE_EXPENSE, "Hiburan",
                "Weekend bareng teman", now - day, false, false, 1));
    }
}
