package com.example.moneymanager.model;

public class Transaction {

    public static final int TYPE_INCOME = 1;
    public static final int TYPE_EXPENSE = 2;

    private long id;
    private String title;
    private long amount;        // dalam Rupiah
    private int type;           // TYPE_INCOME / TYPE_EXPENSE
    private String category;
    private String note;
    private long timeMillis;
    private boolean recurring;  // transaksi rutin
    private boolean important;  // ditandai penting
    private int necessity;      // 1..5 untuk pengeluaran, 0 untuk pemasukan

    public Transaction(String title, long amount, int type, String category, String note,
                       long timeMillis, boolean recurring, boolean important, int necessity){
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.note = note;
        this.timeMillis = timeMillis;
        this.recurring = recurring;
        this.important = important;
        this.necessity = necessity;
    }
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }
    public int getType() { return type; }
    public void setType(int type) { this.type = type; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public long getTimeMillis() { return timeMillis; }
    public void setTimeMillis(long timeMillis) { this.timeMillis = timeMillis; }
    public boolean isRecurring() { return recurring; }
    public void setRecurring(boolean recurring) { this.recurring = recurring; }
    public boolean isImportant() { return important; }
    public void setImportant(boolean important) { this.important = important; }
    public int getNecessity() { return necessity; }
    public void setNecessity(int necessity) { this.necessity = necessity; }
    public boolean isIncome() { return type == TYPE_INCOME; }

}
