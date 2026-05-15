package com.example.myapplication;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

/**
 * 账目数据 ContentProvider
 * 作为数据访问接口层，提供统一的数据访问方式
 */
public class ExpenseProvider extends ContentProvider {

    private static final String TAG = "ExpenseProvider";

    // URI 匹配码
    private static final int EXPENSES = 100;        // 匹配所有消费记录
    private static final int EXPENSES_ID = 101;     // 匹配单条消费记录

    // UriMatcher：用于匹配 URI
    private static final UriMatcher URI_MATCHER = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        // 使用外部类直接定义的 PATH_EXPENSES
        URI_MATCHER.addURI(ExpenseContract.AUTHORITY,
                ExpenseContract.PATH_EXPENSES,   // 这里
                EXPENSES);

        URI_MATCHER.addURI(ExpenseContract.AUTHORITY,
                ExpenseContract.PATH_EXPENSES + "/#",   // 这里
                EXPENSES_ID);
    }

    // 数据辅助类
    private ExpenseDataHelper dataHelper;

    @Override
    public boolean onCreate() {
        Log.d(TAG, "ContentProvider 创建");
        // 初始化数据辅助类
        dataHelper = ExpenseDataHelper.getInstance(getContext());
        return true;
    }

    /**
     * 查询数据
     */
    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        Log.d(TAG, "查询 URI: " + uri.toString());

        Cursor cursor;
        int matchCode = URI_MATCHER.match(uri);

        switch (matchCode) {
            case EXPENSES:
                // 查询所有消费记录
                cursor = dataHelper.queryAllTransactions();
                break;

            case EXPENSES_ID:
                // 查询单条消费记录
                long id = ContentUris.parseId(uri);
                cursor = dataHelper.queryTransactionById(id);
                break;

            default:
                throw new IllegalArgumentException("未知的 URI: " + uri);
        }

        // 设置通知 URI（当数据变化时通知监听者）
        if (cursor != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }

        return cursor;
    }

    /**
     * 插入数据
     */
    @Override
    public Uri insert(Uri uri, ContentValues values) {
        Log.d(TAG, "插入数据，URI: " + uri.toString());

        int matchCode = URI_MATCHER.match(uri);

        if (matchCode != EXPENSES) {
            throw new IllegalArgumentException("插入操作不支持 URI: " + uri);
        }

        // 执行插入操作
        long newId = dataHelper.insertTransaction(values);

        // 检查插入是否成功
        if (newId < 0) {
            Log.e(TAG, "插入失败");
            return null;
        }

        // 构建新记录的 URI
        Uri newUri = ContentUris.withAppendedId(uri, newId);

        // 通知数据变化
        if (getContext() != null) {
            getContext().getContentResolver().notifyChange(newUri, null);
        }

        Log.d(TAG, "插入成功，新 URI: " + newUri.toString());
        return newUri;
    }

    /**
     * 删除数据
     */
    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        Log.d(TAG, "删除数据，URI: " + uri.toString());

        int matchCode = URI_MATCHER.match(uri);
        int deleteCount = 0;

        switch (matchCode) {
            case EXPENSES_ID:
                // 删除单条记录
                long id = ContentUris.parseId(uri);
                deleteCount = dataHelper.deleteTransaction(id);
                break;

            default:
                throw new IllegalArgumentException("删除操作不支持 URI: " + uri);
        }

        // 通知数据变化
        if (deleteCount > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }

        return deleteCount;
    }

    /**
     * 更新数据（简化实现，返回0表示不支持）
     */
    @Override
    public int update(Uri uri, ContentValues values, String selection,
                      String[] selectionArgs) {
        Log.d(TAG, "更新数据，URI: " + uri.toString());
        // 简化版本暂不支持更新
        return 0;
    }

    /**
     * 获取 URI 对应的 MIME 类型
     */
    @Override
    public String getType(Uri uri) {
        int matchCode = URI_MATCHER.match(uri);

        switch (matchCode) {
            case EXPENSES:
                // 多条数据
                return ExpenseContract.ExpenseEntry.CONTENT_TYPE;
            case EXPENSES_ID:
                // 单条数据
                return ExpenseContract.ExpenseEntry.CONTENT_ITEM_TYPE;
            default:
                throw new IllegalArgumentException("未知的 URI: " + uri);
        }
    }

    @Override
    public void shutdown() {
        Log.d(TAG, "ContentProvider 关闭");
        super.shutdown();
    }
}
