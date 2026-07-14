package com.example.financeapp;

public class Record {
    private int id;
    private int userId;
    private int type;       // 0 = 支出, 1 = 收入
    private double amount;
    private String category;
    private String date;    // YYYY-MM-DD
    private String note;

    public Record() {}

    public Record(int id, int userId, int type, double amount, String category, String date, String note) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.note = note;
    }

    public Record(int userId, int type, double amount, String category, String date, String note) {
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.note = note;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
