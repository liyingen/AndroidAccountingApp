package com.example.myapplication;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
/**
 * 账目数据辅助类
 * 封装数据源操作，作为 Provider 和数据源之间的桥梁
 */
public class ExpenseDataHelper {
    private static final String TAG = "ExpenseDataHelper";
    // 单例模式
    private static ExpenseDataHelper instance;
    // 数据源引用
    private TransactionRepository repository;

    private ExpenseDataHelper(Context context) {
        // 使用 Context 初始化 Repository
        repository = TransactionRepository.getInstance(context);
    }

    public static synchronized ExpenseDataHelper getInstance(Context context) {
        if (instance == null) {
            instance = new ExpenseDataHelper(context);
        }
        return instance;
    }

    /**
     * 查询所有消费记录，返回 Cursor 对象
     * 演示：将 List<Transaction> 转换为 Cursor
     */
    public Cursor queryAllTransactions() {
        List<Transaction> transactions = repository.getAllTransactions();

        // 定义 Cursor 的列名
        String[] columns = {
                ExpenseContract.ExpenseEntry.COLUMN_ID,
                ExpenseContract.ExpenseEntry.COLUMN_AMOUNT,
                ExpenseContract.ExpenseEntry.COLUMN_CATEGORY,
                ExpenseContract.ExpenseEntry.COLUMN_NOTE,
                ExpenseContract.ExpenseEntry.COLUMN_DATE
        };

        // 创建 MatrixCursor（模拟数据库 Cursor）
        MatrixCursor cursor = new MatrixCursor(columns);

        // 遍历数据并添加到 Cursor
        for (int i = 0; i < transactions.size(); i++) {
            Transaction t = transactions.get(i);
            cursor.addRow(new Object[]{
                    i,                          // _id
                    t.getAmount(),              // amount
                    t.getCategory(),            // category
                    t.getNote(),                // note
                    t.getDate()                 // date
            });
        }

        return cursor;
    }

    /**
     * 根据 ID 查询单条消费记录
     */
    public Cursor queryTransactionById(long id) {
        List<Transaction> transactions = repository.getAllTransactions();
        int index = (int) id;

        String[] columns = {
                ExpenseContract.ExpenseEntry.COLUMN_ID,
                ExpenseContract.ExpenseEntry.COLUMN_AMOUNT,
                ExpenseContract.ExpenseEntry.COLUMN_CATEGORY,
                ExpenseContract.ExpenseEntry.COLUMN_NOTE,
                ExpenseContract.ExpenseEntry.COLUMN_DATE
        };

        MatrixCursor cursor = new MatrixCursor(columns);

        if (index >= 0 && index < transactions.size()) {
            Transaction t = transactions.get(index);
            cursor.addRow(new Object[]{
                    index,
                    t.getAmount(),
                    t.getCategory(),
                    t.getNote(),
                    t.getDate()
            });
        }

        return cursor;
    }

    /**
     * 插入一条消费记录
     * 演示：将 ContentValues 转换为 Transaction 对象并存储
     */
    public long insertTransaction(ContentValues values) {
        if (values == null) {
            return -1;
        }

        // 从 ContentValues 中提取数据
        double amount = values.getAsDouble(ExpenseContract.ExpenseEntry.COLUMN_AMOUNT);
        String category = values.getAsString(ExpenseContract.ExpenseEntry.COLUMN_CATEGORY);
        String note = values.getAsString(ExpenseContract.ExpenseEntry.COLUMN_NOTE);
        String date = values.getAsString(ExpenseContract.ExpenseEntry.COLUMN_DATE);

        // 验证必填字段
        if (amount <= 0 || category == null || category.isEmpty()) {
            Log.e(TAG, "插入失败：金额必须大于0，类别不能为空");
            return -1;
        }

        // 创建 Transaction 对象
        Transaction transaction = new Transaction(amount, category, note != null ? note : "", date != null ? date : getCurrentDate());

        // 通过 Repository 存储
        repository.addTransaction(transaction);

        // 返回新记录的索引（模拟 _id）
        return repository.getTransactionCount() - 1;
    }

    /**
     * 删除一条消费记录
     */
    public int deleteTransaction(long id) {
        int index = (int) id;
        if (index >= 0 && index < repository.getAllTransactions().size()) {
            repository.deleteTransaction(index);
            Log.d(TAG, "已删除 ID 为 " + id + " 的记录");
            return 1; // 删除成功
        }
        return 0; // 删除失败
    }

    /**
     * 获取消费记录数量
     */
    public int getTransactionCount() {
        return repository.getTransactionCount();
    }

    /**
     * 获取总消费金额
     */
    public double getTotalAmount() {
        return repository.getTotalExpense();
    }

    private String getCurrentDate() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date());
    }
}
