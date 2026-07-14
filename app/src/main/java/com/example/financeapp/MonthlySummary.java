package com.example.financeapp;

public class MonthlySummary {
    private double totalIncome;
    private double totalExpense;

    public MonthlySummary() {}

    public MonthlySummary(double totalIncome, double totalExpense) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
    }

    public double getTotalIncome() { return totalIncome; }
    public void setTotalIncome(double totalIncome) { this.totalIncome = totalIncome; }

    public double getTotalExpense() { return totalExpense; }
    public void setTotalExpense(double totalExpense) { this.totalExpense = totalExpense; }

    public double getBalance() { return totalIncome - totalExpense; }
}
