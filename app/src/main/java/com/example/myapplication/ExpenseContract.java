package com.example.myapplication;

import android.net.Uri;

/**
 * 账目数据合约类
 * 定义 ContentProvider 相关的常量，包括 URI、表名、列名等
 */
public class ExpenseContract {

    // Authority：用于唯一标识 ContentProvider
    public static final String AUTHORITY = "com.example.myapplication.provider";

    // 内容 URI 的基础部分
    public static final Uri BASE_CONTENT_URI = Uri.parse("content://" + AUTHORITY);

    // 账目数据路径（放在外部类中，方便直接引用）
    public static final String PATH_EXPENSES = "expenses";

    /**
     * 账目数据表的内部类
     * 定义与 Transaction 对应的列名和 URI
     */
    public static final class ExpenseEntry {

        // 完整的 URI：content://com.example.myapplication.provider/expenses
        public static final Uri CONTENT_URI =
                Uri.withAppendedPath(BASE_CONTENT_URI, PATH_EXPENSES);

        // 数据表名（逻辑表名，实际使用内存数据源）
        public static final String TABLE_NAME = "expenses";

        // 列名定义（与 Transaction 类的字段对应）
        public static final String COLUMN_ID = "_id";          // 行号（位置索引）
        public static final String COLUMN_AMOUNT = "amount";   // 消费金额
        public static final String COLUMN_CATEGORY = "category"; // 消费类别
        public static final String COLUMN_NOTE = "note";       // 备注
        public static final String COLUMN_DATE = "date";       // 日期

        // MIME 类型
        public static final String CONTENT_TYPE =
                "vnd.android.cursor.dir/vnd." + AUTHORITY + "." + PATH_EXPENSES;
        public static final String CONTENT_ITEM_TYPE =
                "vnd.android.cursor.item/vnd." + AUTHORITY + "." + PATH_EXPENSES;
    }
}
