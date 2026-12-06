package com.example.moneymanager.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/**
 * Local unit test (JUnit, berjalan di JVM tanpa emulator) - Sesi 4.2.
 * Jalankan: klik kanan kelas ini > Run, atau ./gradlew test
 */
public class TransactionRepositoryTest {

    private TransactionRepository repo;
    private int notifyCount;
    private TransactionRepository.Listener listener;

    @Before
    public void setUp() {
        repo = new TransactionRepository();
        notifyCount = 0;
        listener = new TransactionRepository.Listener() {
            @Override
            public void onTransactionsChanged() {
                notifyCount++;
            }
        };
    }

    @After
    public void tearDown() {
        repo.removeListener(listener);
        repo = null;
    }

    private Transaction income(String title, long amount, long time) {
        return new Transaction(title, amount, Transaction.TYPE_INCOME, "Uang Saku", "", time, false, false, 0);
    }

    private Transaction expense(String title, long amount, long time) {
        return new Transaction(title, amount, Transaction.TYPE_EXPENSE, "Makanan", "", time, false, false, 3);
    }

    @Test
    public void add_assignsIncrementingIds() {
        Transaction a = repo.add(income("A", 100, 1));
        Transaction b = repo.add(expense("B", 50, 2));
        assertEquals(1, a.getId());
        assertEquals(2, b.getId());
        assertEquals(2, repo.count());
    }

    @Test
    public void totals_andBalance() {
        repo.add(income("Gaji", 2_000_000, 1));
        repo.add(income("Bonus", 500_000, 2));
        repo.add(expense("Makan", 300_000, 3));
        assertEquals(2_500_000, repo.totalIncome());
        assertEquals(300_000, repo.totalExpense());
        assertEquals(2_200_000, repo.balance());
    }

    @Test
    public void getAll_filtersByType() {
        repo.add(income("I", 10, 1));
        repo.add(expense("E1", 5, 2));
        repo.add(expense("E2", 6, 3));
        assertEquals(3, repo.getAll(TransactionRepository.FILTER_ALL).size());
        assertEquals(1, repo.getAll(Transaction.TYPE_INCOME).size());
        assertEquals(2, repo.getAll(Transaction.TYPE_EXPENSE).size());
    }

    @Test
    public void sorting_byDateAndAmount() {
        repo.add(expense("Lama", 900, 100));
        repo.add(expense("Baru", 100, 300));
        repo.add(expense("Tengah", 500, 200));

        repo.setSortMode(TransactionRepository.SORT_DATE_DESC);
        assertEquals("Baru", repo.getAll(TransactionRepository.FILTER_ALL).get(0).getTitle());

        repo.setSortMode(TransactionRepository.SORT_DATE_ASC);
        assertEquals("Lama", repo.getAll(TransactionRepository.FILTER_ALL).get(0).getTitle());

        repo.setSortMode(TransactionRepository.SORT_AMOUNT_DESC);
        List<Transaction> byAmount = repo.getAll(TransactionRepository.FILTER_ALL);
        assertEquals("Lama", byAmount.get(0).getTitle());
        assertEquals("Baru", byAmount.get(2).getTitle());
    }

    @Test
    public void update_replacesExisting() {
        Transaction t = repo.add(expense("Awal", 10, 1));
        t.setTitle("Diubah");
        t.setAmount(99);
        assertTrue(repo.update(t));
        assertEquals("Diubah", repo.getById(t.getId()).getTitle());
        assertEquals(99, repo.totalExpense());
    }

    @Test
    public void update_unknownIdReturnsFalse() {
        Transaction ghost = expense("Hantu", 1, 1);
        ghost.setId(999);
        assertFalse(repo.update(ghost));
    }

    @Test
    public void delete_andDeleteAll() {
        Transaction a = repo.add(income("A", 1, 1));
        Transaction b = repo.add(income("B", 1, 2));
        Transaction c = repo.add(income("C", 1, 3));

        assertTrue(repo.delete(a.getId()));
        assertNull(repo.getById(a.getId()));
        assertFalse(repo.delete(a.getId()));

        int removed = repo.deleteAll(Arrays.asList(b.getId(), c.getId()));
        assertEquals(2, removed);
        assertEquals(0, repo.count());
    }

    @Test
    public void listener_isNotifiedOnChanges() {
        repo.addListener(listener);
        Transaction t = repo.add(income("A", 1, 1));
        repo.update(t);
        repo.delete(t.getId());
        assertEquals(3, notifyCount);

        repo.removeListener(listener);
        repo.add(income("B", 1, 2));
        assertEquals(3, notifyCount);
    }

    @Test
    public void seedSampleData_onlyOnce() {
        repo.seedSampleData(System.currentTimeMillis());
        int first = repo.count();
        assertTrue(first > 0);
        repo.seedSampleData(System.currentTimeMillis());
        assertEquals(first, repo.count());
        assertNotNull(repo.getById(1));
    }
}
