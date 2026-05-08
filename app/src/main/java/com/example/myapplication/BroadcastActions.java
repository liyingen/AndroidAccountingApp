package com.example.myapplication;

public class BroadcastActions {
    // 账目更新广播Action
    public static final String ACTION_EXPENSE_UPDATED = "com.example.myapplication.EXPENSE_UPDATED";

    // 账目删除广播Action
    public static final String ACTION_EXPENSE_DELETED = "com.example.myapplication.EXPENSE_DELETED";

    // 账目统计更新广播Action
    public static final String ACTION_STATISTICS_UPDATED = "com.example.myapplication.STATISTICS_UPDATED";

    // 广播Extra键名
    public static final String EXTRA_EXPENSE_COUNT = "expense_count";
    public static final String EXTRA_TOTAL_AMOUNT = "total_amount";
    public static final String EXTRA_MESSAGE = "message";
}
