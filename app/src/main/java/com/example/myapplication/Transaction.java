package com.example.myapplication;

public class Transaction {
    private double amount;      // 消费金额
    private String category;    // 消费类别
    private String note;        // 备注
    private String date;        // 日期

    /**
     * 默认构造方法
     */
    public Transaction() {
        // 默认值初始化
        this.amount = 0.0;
        this.category = "";
        this.note = "";
        this.date = "";
    }

    /**
     * 全参构造方法
     * @param amount 消费金额
     * @param category 消费类别
     * @param note 备注
     * @param date 日期
     */
    public Transaction(double amount, String category, String note, String date) {
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = date;
    }

    // Getter 和 Setter 方法

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "amount=" + amount +
                ", category='" + category + '\'' +
                ", note='" + note + '\'' +
                ", date='" + date + '\'' +
                '}';
    }
}
