package com.example.myapplication;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.myapplication.Transaction;
import com.example.myapplication.TransactionRepository;
import java.util.ArrayList;
import java.util.List;
public class ExpenseViewModel extends ViewModel{
    private MutableLiveData<List<Transaction>> transactionList;
    private MutableLiveData<Double> totalAmount;
    private MutableLiveData<Double> monthlyAmount;
    private MutableLiveData<Integer> recordCount;

    // 添加 Repository 引用
    private TransactionRepository repository;

    public ExpenseViewModel() {
        transactionList = new MutableLiveData<>();
        totalAmount = new MutableLiveData<>();
        monthlyAmount = new MutableLiveData<>();
        recordCount = new MutableLiveData<>();

        // 初始化 Repository
        repository = TransactionRepository.getInstance();

        // 从 Repository 加载初始数据
        loadInitialData();
    }

    /**
     * 从 Repository 加载初始数据
     */
    private void loadInitialData() {
        List<Transaction> transactions = repository.getAllTransactions();
        transactionList.setValue(transactions);
        updateStatistics();
    }

    public void addTransaction(Transaction transaction) {
        // 先添加到 Repository
        repository.addTransaction(transaction);

        // 然后更新 LiveData
        List<Transaction> newList = repository.getAllTransactions();
        transactionList.setValue(newList);

        updateStatistics();
    }

    public void removeTransaction(int position) {
        // 从 Repository 删除
        if (repository.deleteTransaction(position)) {
            // 更新 LiveData
            List<Transaction> newList = repository.getAllTransactions();
            transactionList.setValue(newList);

            updateStatistics();
        }
    }

    public Transaction getTransaction(int position) {
        List<Transaction> currentList = transactionList.getValue();
        if (currentList != null && position >= 0 && position < currentList.size()) {
            return currentList.get(position);
        }
        return null;
    }

    public void updateTransaction(int position, Transaction transaction) {
        List<Transaction> currentList = transactionList.getValue();
        if (currentList != null && position >= 0 && position < currentList.size()) {
            List<Transaction> newList = new ArrayList<>(currentList);
            newList.set(position, transaction);

            transactionList.setValue(newList);
            updateStatistics();
        }
    }

    public void clearAllTransactions() {
        repository.clearAllTransactions();
        transactionList.setValue(new ArrayList<>());
        totalAmount.setValue(0.0);
        monthlyAmount.setValue(0.0);
        recordCount.setValue(0);
    }

    // ==================== 统计计算方法 ====================

    /**
     * 更新所有统计数据
     */
    private void updateStatistics() {
        // 从 Repository 获取统计数据
        totalAmount.setValue(repository.getTotalExpense());
        monthlyAmount.setValue(repository.getMonthlyExpense());
        recordCount.setValue(repository.getTransactionCount());
    }

    // ==================== Getter 方法 ====================

    public LiveData<List<Transaction>> getTransactionList() {
        return transactionList;
    }

    public LiveData<Double> getTotalAmount() {
        return totalAmount;
    }

    public LiveData<Double> getMonthlyAmount() {
        return monthlyAmount;
    }

    public LiveData<Integer> getRecordCount() {
        return recordCount;
    }

    public List<Transaction> getTransactions() {
        return transactionList.getValue();
    }
}
