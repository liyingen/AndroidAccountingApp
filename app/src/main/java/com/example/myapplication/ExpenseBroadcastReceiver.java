package com.example.myapplication;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
public class ExpenseBroadcastReceiver extends BroadcastReceiver{
    // 接收广播的回调接口（可选，用于Activity中更新UI）
    public interface OnBroadcastReceivedListener {
        void onExpenseUpdated(int count, double totalAmount);
        void onExpenseDeleted(String message);
        void onStatisticsUpdated();
    }

    private OnBroadcastReceivedListener listener;

    /**
     * 设置广播接收监听器
     * @param listener 监听器
     */
    public void setOnBroadcastReceivedListener(OnBroadcastReceivedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (action == null) {
            return;
        }

        switch (action) {
            case BroadcastActions.ACTION_EXPENSE_UPDATED:
                handleExpenseUpdated(context, intent);
                break;

            case BroadcastActions.ACTION_EXPENSE_DELETED:
                handleExpenseDeleted(context, intent);
                break;

            case BroadcastActions.ACTION_STATISTICS_UPDATED:
                handleStatisticsUpdated(context, intent);
                break;
        }
    }

    /**
     * 处理账目更新广播
     */
    private void handleExpenseUpdated(Context context, Intent intent) {
        // 从广播中获取数据
        int expenseCount = intent.getIntExtra(BroadcastActions.EXTRA_EXPENSE_COUNT, 0);
        double totalAmount = intent.getDoubleExtra(BroadcastActions.EXTRA_TOTAL_AMOUNT, 0.0);
        String message = intent.getStringExtra(BroadcastActions.EXTRA_MESSAGE);

        // 显示Toast提示
        String toastMessage = message != null ? message :
                String.format("账目已更新，当前共有%d笔消费，总计¥%.2f", expenseCount, totalAmount);
        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show();

        // 通知监听器（如果设置了）
        if (listener != null) {
            listener.onExpenseUpdated(expenseCount, totalAmount);
        }
    }

    /**
     * 处理账目删除广播
     */
    private void handleExpenseDeleted(Context context, Intent intent) {
        String message = intent.getStringExtra(BroadcastActions.EXTRA_MESSAGE);

        Toast.makeText(context,
                message != null ? message : "账目已删除",
                Toast.LENGTH_SHORT).show();

        if (listener != null) {
            listener.onExpenseDeleted(message);
        }
    }

    /**
     * 处理统计更新广播
     */
    private void handleStatisticsUpdated(Context context, Intent intent) {
        Toast.makeText(context, "统计信息已更新", Toast.LENGTH_SHORT).show();

        if (listener != null) {
            listener.onStatisticsUpdated();
        }
    }
}
