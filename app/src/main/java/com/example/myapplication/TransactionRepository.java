package com.example.myapplication;
import com.example.myapplication.Transaction;
import android.content.Context;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
public class TransactionRepository {
    // 内存中的消费记录列表
    private List<Transaction> transactionList;
    // 数据持久化助手
    private DataStorageHelper dataStorageHelper;
    // 单例模式，确保全局只有一个 Repository 实例
    private static TransactionRepository instance;

    /**
     * 私有构造方法（单例模式）
     */
    private TransactionRepository(Context context) {
        // 初始化持久化助手
        dataStorageHelper = new DataStorageHelper(context.getApplicationContext());

        // 从持久化存储加载数据
        transactionList = dataStorageHelper.loadTransactions();
        // 修复：只在首次运行（无数据）时添加测试数据
        if (transactionList == null) {
            transactionList = new ArrayList<>();
            initializeSampleData();
            saveToStorage(); // 保存测试数据
        }
    }

    /**
     * 获取 Repository 单例实例
     * @return TransactionRepository 实例
     */
    public static synchronized TransactionRepository getInstance(Context context) {
        if (instance == null) {
            instance = new TransactionRepository(context);
        }
        return instance;
    }
    /**
     * 获取 Repository 单例实例（已初始化后使用）
     */
    public static synchronized TransactionRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Repository 未初始化，请先调用 getInstance(Context)");
        }
        return instance;
    }
    /**
     * 初始化一些示例数据（用于测试）
     */
    private void initializeSampleData() {
        transactionList.add(new Transaction(25.50, "餐饮", "午餐", "2024-01-15"));
        transactionList.add(new Transaction(8.00, "交通", "地铁", "2024-01-15"));
        transactionList.add(new Transaction(15.00, "学习", "购买书籍", "2024-01-14"));
        transactionList.add(new Transaction(30.00, "娱乐", "电影票", "2024-01-13"));
        transactionList.add(new Transaction(12.50, "餐饮", "早餐", "2024-01-13"));
    }

    // ==================== 数据操作方法 ====================

    /**
     * 添加消费记录
     * @param transaction 要添加的消费记录
     */
    public void addTransaction(Transaction transaction) {
        if (transaction != null) {
            transactionList.add(transaction);
            saveToStorage(); // 保存到持久化存储
        }
    }

    /**
     * 删除指定位置的消费记录
     * @param position 要删除的记录位置
     * @return 是否删除成功
     */
    public boolean deleteTransaction(int position) {
        if (position >= 0 && position < transactionList.size()) {
            transactionList.remove(position);
            saveToStorage(); // 保存到持久化存储
            return true;
        }
        return false;
    }

    /**
     * 根据 Transaction 对象删除消费记录
     * @param transaction 要删除的消费记录
     * @return 是否删除成功
     */
    public boolean deleteTransaction(Transaction transaction) {
        boolean removed = transactionList.remove(transaction);
        if (removed) {
            saveToStorage(); // 保存到持久化存储
        }
        return removed;
    }

    /**
     * 更新指定位置的消费记录
     * @param position 位置
     * @param transaction 新的消费记录
     * @return 是否更新成功
     */
    public boolean updateTransaction(int position, Transaction transaction) {
        if (position >= 0 && position < transactionList.size() && transaction != null) {
            transactionList.set(position, transaction);
            saveToStorage(); // 保存到持久化存储
            return true;
        }
        return false;
    }

    /**
     * 获取所有消费记录
     * @return 消费记录列表
     */
    public List<Transaction> getAllTransactions() {
        // 返回列表的副本，避免外部直接修改内部数据
        return new ArrayList<>(transactionList);
    }

    /**
     * 获取指定位置的消费记录
     * @param position 位置
     * @return 消费记录，如果位置无效则返回null
     */
    public Transaction getTransaction(int position) {
        if (position >= 0 && position < transactionList.size()) {
            return transactionList.get(position);
        }
        return null;
    }

    /**
     * 获取消费记录数量
     * @return 记录数量
     */
    public int getTransactionCount() {
        return transactionList.size();
    }

    // ==================== 统计计算方法 ====================

    /**
     * 计算总消费金额
     * @return 总消费金额
     */
    public double getTotalExpense() {
        double total = 0.0;
        for (Transaction transaction : transactionList) {
            total += transaction.getAmount();
        }
        return total;
    }

    /**
     * 计算本月消费金额（简化版）
     * @return 本月消费金额
     */
    public double getMonthlyExpense() {
        double monthlyTotal = 0.0;
        // 这里简化处理：假设所有记录都是本月的
        // 实际应用中应该根据日期筛选本月记录
        for (Transaction transaction : transactionList) {
            monthlyTotal += transaction.getAmount();
        }
        return monthlyTotal;
    }

    /**
     * 按类别统计消费金额
     * @return 按类别统计的消费金额映射
     */
    public java.util.Map<String, Double> getExpenseByCategory() {
        java.util.Map<String, Double> categoryMap = new java.util.HashMap<>();

        for (Transaction transaction : transactionList) {
            String category = transaction.getCategory();
            double amount = transaction.getAmount();

            categoryMap.put(category, categoryMap.getOrDefault(category, 0.0) + amount);
        }

        return categoryMap;
    }

    /**
     * 清空所有消费记录
     */
    public void clearAllTransactions() {
        transactionList.clear();
        saveToStorage(); // 保存到持久化存储
    }
    /**
     * 保存数据到持久化存储
     */
    private void saveToStorage() {
        if (dataStorageHelper != null) {
            dataStorageHelper.saveTransactions(transactionList);
        }
    }

    /**
     * 搜索包含关键字的消费记录
     * @param keyword 搜索关键字
     * @return 匹配的消费记录列表
     */
    public List<Transaction> searchTransactions(String keyword) {
        List<Transaction> result = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllTransactions();
        }

        String searchKey = keyword.toLowerCase().trim();

        for (Transaction transaction : transactionList) {
            // 在类别和备注中搜索
            if (transaction.getCategory().toLowerCase().contains(searchKey) ||
                    transaction.getNote().toLowerCase().contains(searchKey)) {
                result.add(transaction);
            }
        }

        return result;
    }
}
