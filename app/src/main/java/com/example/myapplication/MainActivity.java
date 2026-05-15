package com.example.myapplication;

import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;
import androidx.cardview.widget.CardView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.content.DialogInterface;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity
        implements ExpenseBroadcastReceiver.OnBroadcastReceivedListener{
    // ViewModel引用
    private ExpenseViewModel viewModel;

    // UI组件
    private TextView tvTotalAmount;
    private TextView tvMonthAmount;
    private TextView tvRecordCount;
    private ListView lvExpenseRecords;
    private CardView cardAddExpense;
    private CardView cardNotification; // 新增：通知按钮
    private CardView cardBroadcast; // 新增：广播按钮
    // 新增：后台任务按钮
    private CardView cardBackgroundTask;

    // 适配器
    private ArrayAdapter<Transaction> adapter;
    // 通知助手
    private NotificationHelper notificationHelper;
    // 广播接收器
    private ExpenseBroadcastReceiver broadcastReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化ViewModel
        initViewModel();

        // 初始化UI组件
        initViews();

        // 初始化通知助手
        notificationHelper = new NotificationHelper(this);

        // 初始化广播接收器
        initBroadcastReceiver();

        // 设置数据观察
        setupObservers();

        // 设置点击事件
        setupClickListeners();

        // 初始化列表适配器
        initListViewAdapter();
    }

    /**
     * 初始化ViewModel
     */
    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);
        // 确保 Repository 已正确初始化（传入 Context）
        viewModel.initRepository(this);
    }

    /**
     * 初始化UI组件
     */

    private void initViews() {
        tvTotalAmount = findViewById(R.id.tv_total_amount);
        tvRecordCount = findViewById(R.id.tv_record_count);
        lvExpenseRecords = findViewById(R.id.lv_expense_records);
        cardAddExpense = findViewById(R.id.card_add_expense);
        cardNotification = findViewById(R.id.card_notification); // 新增：获取通知按钮
        cardBroadcast = findViewById(R.id.card_broadcast); // 新增：获取广播按钮
        // 新增：初始化后台任务按钮
        cardBackgroundTask = findViewById(R.id.card_background_task);
    }
    /**
     * 通过 ContentResolver 调用 Provider 的示例
     * 演示：使用 query 方法查询数据并输出日志
     */
    private void demoContentProviderQuery() {
        // 1. 获取 ContentResolver
        android.content.ContentResolver resolver = getContentResolver();

        // 2. 构建查询 URI（查询所有消费记录）
        Uri queryUri = ExpenseContract.ExpenseEntry.CONTENT_URI;

        // 3. 执行查询，返回 Cursor
        Cursor cursor = resolver.query(queryUri, null, null, null, null);

        // 4. 遍历 Cursor 输出日志
        if (cursor != null && cursor.moveToFirst()) {
            Log.d("ContentProviderDemo", "查询结果：");
            do {
                // 获取列索引
                int idIndex = cursor.getColumnIndex(ExpenseContract.ExpenseEntry.COLUMN_ID);
                int amountIndex = cursor.getColumnIndex(ExpenseContract.ExpenseEntry.COLUMN_AMOUNT);
                int categoryIndex = cursor.getColumnIndex(ExpenseContract.ExpenseEntry.COLUMN_CATEGORY);
                int noteIndex = cursor.getColumnIndex(ExpenseContract.ExpenseEntry.COLUMN_NOTE);
                int dateIndex = cursor.getColumnIndex(ExpenseContract.ExpenseEntry.COLUMN_DATE);

                // 读取数据
                int id = cursor.getInt(idIndex);
                double amount = cursor.getDouble(amountIndex);
                String category = cursor.getString(categoryIndex);
                String note = cursor.getString(noteIndex);
                String date = cursor.getString(dateIndex);

                Log.d("ContentProviderDemo", String.format(
                        "ID=%d, 金额=%.2f, 类别=%s, 备注=%s, 日期=%s",
                        id, amount, category, note, date));
            } while (cursor.moveToNext());

            cursor.close();
        } else {
            Log.d("ContentProviderDemo", "没有查询到数据");
        }
    }
    /**
     * 通过 ContentResolver 插入数据的示例
     * 演示：使用 insert 方法插入一条消费记录
     */
    private void demoContentProviderInsert() {
        android.content.ContentResolver resolver = getContentResolver();

        // 创建 ContentValues 并设置数据
        ContentValues values = new ContentValues();
        values.put(ExpenseContract.ExpenseEntry.COLUMN_AMOUNT, 42.0);
        values.put(ExpenseContract.ExpenseEntry.COLUMN_CATEGORY, "ContentProvider测试");
        values.put(ExpenseContract.ExpenseEntry.COLUMN_NOTE, "来自Provider的插入");
        values.put(ExpenseContract.ExpenseEntry.COLUMN_DATE, getCurrentDate());

        // 执行插入
        Uri newUri = resolver.insert(ExpenseContract.ExpenseEntry.CONTENT_URI, values);

        if (newUri != null) {
            Log.d("ContentProviderDemo", "插入成功，新URI: " + newUri.toString());
        } else {
            Log.d("ContentProviderDemo", "插入失败");
        }
    }

    /**
     * 初始化广播接收器
     */
    private void initBroadcastReceiver() {
        // 创建广播接收器实例
        broadcastReceiver = new ExpenseBroadcastReceiver();
        broadcastReceiver.setOnBroadcastReceivedListener(this);

        // 创建IntentFilter，指定要接收的广播Action
        IntentFilter filter = new IntentFilter();
        filter.addAction(BroadcastActions.ACTION_EXPENSE_UPDATED);
        filter.addAction(BroadcastActions.ACTION_EXPENSE_DELETED);
        filter.addAction(BroadcastActions.ACTION_STATISTICS_UPDATED);

        // 动态注册广播接收器
        registerReceiver(broadcastReceiver, filter);
    }

    /**
     * 设置数据观察者
     */
    private void setupObservers() {
        // 观察总金额变化
        viewModel.getTotalAmount().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double total) {
                if (total != null) {
                    tvTotalAmount.setText(String.format("¥ %.2f", total));
                }
            }
        });


        viewModel.getTotalAmount().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double total) {
                if (total != null) {
                    tvRecordCount.setText(String.format("-¥ %.2f", total));
                }
            }
        });

        // 观察消费记录列表变化
        viewModel.getTransactionList().observe(this, new Observer<List<Transaction>>() {
            @Override
            public void onChanged(List<Transaction> transactions) {
                // 更新ListView适配器
                updateListView(transactions);
            }
        });
    }

    /**
     * 设置点击事件监听器
     */
    private void setupClickListeners() {
        // 添加消费按钮点击事件
        cardAddExpense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddTransactionDialog();
            }
        });

        cardNotification.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 构建中间对话框（和添加消费记录窗口样式一致）
                androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this);
                builder.setTitle("记账提醒"); // 对话框标题
                builder.setMessage("今天还没有记录支出，点击立即记账"); // 对话框内容

                // 取消按钮
                builder.setNegativeButton("取消", null);

                // 立即记账按钮：点击后打开添加消费记录窗口
                builder.setPositiveButton("立即记账", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // 跳转到添加消费记录窗口（复用原有方法）
                        showAddTransactionDialog();
                    }
                });

                // 显示对话框
                builder.show();
            }
        });cardNotification.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 构建中间对话框（和添加消费记录窗口样式一致）
                androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this);
                builder.setTitle("记账提醒"); // 对话框标题
                builder.setMessage("今天还没有记录支出，点击立即记账"); // 对话框内容

                // 取消按钮
                builder.setNegativeButton("取消", null);

                // 立即记账按钮：点击后打开添加消费记录窗口
                builder.setPositiveButton("立即记账", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // 跳转到添加消费记录窗口（复用原有方法）
                        showAddTransactionDialog();
                    }
                });

                // 显示对话框
                builder.show();
            }
        });
        // 新增：发送广播按钮点击事件
        cardBroadcast.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 发送账目更新广播
                sendExpenseUpdatedBroadcast();
            }
        });
        cardBroadcast.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendExpenseUpdatedBroadcast();

                // 可选：测试 ContentProvider 查询
                demoContentProviderQuery();

                // 可选：测试 ContentProvider 插入
                demoContentProviderInsert();
            }
        });
        // 新增：后台任务按钮点击事件（跳转到后台任务独立页面）
        cardBackgroundTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, BackgroundTaskActivity.class);
                startActivity(intent);
            }
        });

        // 列表项点击事件
        lvExpenseRecords.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // 处理列表项点击，显示详情或编辑
                showTransactionDetail(position);
            }
        });

        // 列表项长按事件
        lvExpenseRecords.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                // 长按删除记录
                showDeleteConfirmation(position);
                return true; // 消费事件，阻止短按事件触发
            }
        });
    }

    /**
     * 发送账目更新广播
     */
    private void sendExpenseUpdatedBroadcast() {
        // 获取当前账目数据
        List<Transaction> transactions = viewModel.getTransactions();
        int expenseCount = transactions != null ? transactions.size() : 0;
        Double totalAmount = viewModel.getTotalAmount().getValue();
        double amount = totalAmount != null ? totalAmount : 0.0;

        // 创建Intent并设置Action
        Intent intent = new Intent(BroadcastActions.ACTION_EXPENSE_UPDATED);

        // 添加额外数据
        intent.putExtra(BroadcastActions.EXTRA_EXPENSE_COUNT, expenseCount);
        intent.putExtra(BroadcastActions.EXTRA_TOTAL_AMOUNT, amount);
        intent.putExtra(BroadcastActions.EXTRA_MESSAGE, "手动发送：账目数据已更新");

        // 发送广播
        sendBroadcast(intent);

        // 显示发送成功的提示
        android.widget.Toast.makeText(
                this,
                "账目更新广播已发送",
                android.widget.Toast.LENGTH_SHORT
        ).show();
    }

    /**
     * 初始化列表适配器
     */
    private void initListViewAdapter() {
        adapter = new ArrayAdapter<Transaction>(this, android.R.layout.simple_list_item_1) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;

                Transaction transaction = getItem(position);
                if (transaction != null) {
                    // 格式化显示文本
                    String displayText = String.format("%s - ¥%.2f - %s",
                            transaction.getCategory(),
                            transaction.getAmount(),
                            transaction.getNote()
                    );
                    textView.setText(displayText);
                    textView.setTextSize(16);
                    textView.setPadding(16, 16, 16, 16);
                }

                return view;
            }
        };

        lvExpenseRecords.setAdapter(adapter);
    }

    /**
     * 更新ListView数据
     * @param transactions 消费记录列表
     */
    private void updateListView(List<Transaction> transactions) {
        if (adapter != null) {
            adapter.clear();
            if (transactions != null) {
                adapter.addAll(transactions);
            }
            adapter.notifyDataSetChanged();
        }
    }

    /**
     * 显示添加消费记录对话框
     */
    private void showAddTransactionDialog() {
        // 创建自定义对话框布局
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_transaction, null);

        // 创建对话框
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("添加消费记录");
        builder.setView(dialogView);

        // 设置对话框按钮
        builder.setPositiveButton("添加", null); // 先设为null，稍后设置
        builder.setNegativeButton("取消", null);

        final androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();

        // 获取对话框中的输入框
        EditText etAmount = dialogView.findViewById(R.id.et_amount);
        EditText etCategory = dialogView.findViewById(R.id.et_category);
        EditText etNote = dialogView.findViewById(R.id.et_note);

        // 设置添加按钮的点击事件
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 获取用户输入
                String amountStr = etAmount.getText().toString().trim();
                String category = etCategory.getText().toString().trim();
                String note = etNote.getText().toString().trim();

                // 验证输入
                if (amountStr.isEmpty()) {
                    etAmount.setError("请输入金额");
                    return;
                }

                if (category.isEmpty()) {
                    etCategory.setError("请输入类别");
                    return;
                }

                try {
                    double amount = Double.parseDouble(amountStr);

                    if (amount <= 0) {
                        etAmount.setError("金额必须大于0");
                        return;
                    }

                    // 创建Transaction对象
                    Transaction transaction = new Transaction(
                            amount,
                            category,
                            note,
                            getCurrentDate()
                    );

                    // 通过ViewModel添加记录
                    viewModel.addTransaction(transaction);

                    // 发送账目更新广播
                    sendExpenseAddedBroadcast(transaction);

                    // 关闭对话框
                    dialog.dismiss();

                } catch (NumberFormatException e) {
                    etAmount.setError("请输入有效的金额");
                }
            }
        });
    }
    /**
     * 发送账目添加广播
     */
    private void sendExpenseAddedBroadcast(Transaction transaction) {
        // 获取当前账目数据
        List<Transaction> transactions = viewModel.getTransactions();
        int expenseCount = transactions != null ? transactions.size() : 0;
        Double totalAmount = viewModel.getTotalAmount().getValue();
        double amount = totalAmount != null ? totalAmount : 0.0;

        // 创建Intent并设置Action
        Intent intent = new Intent(BroadcastActions.ACTION_EXPENSE_UPDATED);

        // 添加额外数据
        intent.putExtra(BroadcastActions.EXTRA_EXPENSE_COUNT, expenseCount);
        intent.putExtra(BroadcastActions.EXTRA_TOTAL_AMOUNT, amount);
        intent.putExtra(BroadcastActions.EXTRA_MESSAGE,
                String.format("新增消费：%s ¥%.2f", transaction.getCategory(), transaction.getAmount()));

        // 发送广播
        sendBroadcast(intent);
    }

    /**
     * 显示删除确认对话框
     * @param position 要删除的记录位置
     */
    private void showDeleteConfirmation(final int position) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("删除记录");
        builder.setMessage("确定要删除这条消费记录吗？");

        builder.setPositiveButton("删除", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // 获取要删除的记录信息
                Transaction transaction = viewModel.getTransaction(position);
                // 通过ViewModel删除记录
                viewModel.removeTransaction(position);
                // 发送账目删除广播
                if (transaction != null) {
                    sendExpenseDeletedBroadcast(transaction);
                }
            }
        });

        builder.setNegativeButton("取消", null);
        builder.show();
    }
    /**
     * 发送账目删除广播
     */
    private void sendExpenseDeletedBroadcast(Transaction transaction) {
        Intent intent = new Intent(BroadcastActions.ACTION_EXPENSE_DELETED);

        intent.putExtra(BroadcastActions.EXTRA_MESSAGE,
                String.format("已删除：%s ¥%.2f", transaction.getCategory(), transaction.getAmount()));

        sendBroadcast(intent);
    }

    /**
     * 显示消费记录详情
     * @param position 记录位置
     */
    private void showTransactionDetail(int position) {
        Transaction transaction = viewModel.getTransaction(position);
        if (transaction != null) {
            String detail = String.format(
                    "类别: %s\n金额: ¥%.2f\n备注: %s\n日期: %s",
                    transaction.getCategory(),
                    transaction.getAmount(),
                    transaction.getNote(),
                    transaction.getDate()
            );

            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
            builder.setTitle("消费详情");
            builder.setMessage(detail);
            builder.setPositiveButton("确定", null);
            builder.show();
        }
    }

    /**
     * 获取当前日期字符串
     * @return 当前日期字符串（格式：yyyy-MM-dd）
     */
    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 确保数据是最新的
        if (viewModel != null) {
            viewModel.getTransactionList();
        }
    }
    @Override
    public void onExpenseUpdated(int count, double totalAmount) {
        // 这里可以更新UI，例如显示广播接收状态
        // 由于已经通过LiveData自动更新，这里可以只记录日志
        android.util.Log.d("Broadcast", String.format("收到账目更新广播：%d笔，总计¥%.2f", count, totalAmount));
    }

    @Override
    public void onExpenseDeleted(String message) {
        android.util.Log.d("Broadcast", "收到账目删除广播：" + message);
    }
    @Override
    public void onStatisticsUpdated() {
        Log.d("Broadcast", "收到统计更新广播");
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();

        // 注销广播接收器（重要：避免内存泄漏）
        if (broadcastReceiver != null) {
            unregisterReceiver(broadcastReceiver);
        }
    }
}
