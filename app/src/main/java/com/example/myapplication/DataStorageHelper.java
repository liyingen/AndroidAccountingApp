package com.example.myapplication;
import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据持久化工具类
 * 使用 SharedPreferences + JSON 存储消费记录
 */
public class DataStorageHelper {
    private static final String PREF_NAME = "expense_data";
    private static final String KEY_TRANSACTIONS = "transactions";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public DataStorageHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    /**
     * 保存消费记录列表
     */
    public void saveTransactions(List<Transaction> transactions) {
        String json = gson.toJson(transactions);
        sharedPreferences.edit().putString(KEY_TRANSACTIONS, json).apply();
    }

    /**
     * 读取消费记录列表
     */
    public List<Transaction> loadTransactions() {
        String json = sharedPreferences.getString(KEY_TRANSACTIONS, "");
        if (json.isEmpty()) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<Transaction>>() {}.getType();
        return gson.fromJson(json, type);
    }

    /**
     * 清空所有数据
     */
    public void clearAll() {
        sharedPreferences.edit().clear().apply();
    }
}
