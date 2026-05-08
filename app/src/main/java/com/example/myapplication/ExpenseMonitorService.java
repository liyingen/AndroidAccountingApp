package com.example.myapplication;
import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
/**
 * 账目监控服务
 * 负责后台账目整理和记账提醒功能
 */
public class ExpenseMonitorService extends Service {
    // 服务标签，用于日志
    private static final String TAG = "ExpenseMonitorService";

    // 广播Action，用于通知Activity服务状态变化
    public static final String ACTION_SERVICE_STATUS = "com.example.myapplication.SERVICE_STATUS";
    public static final String EXTRA_STATUS = "service_status";
    public static final String EXTRA_MESSAGE = "service_message";

    // 服务状态常量
    public static final int STATUS_STARTED = 1;
    public static final int STATUS_STOPPED = 2;
    public static final int STATUS_PROCESSING = 3;
    public static final int STATUS_REMINDER = 4;

    // Handler用于定时任务
    private Handler handler;
    private Runnable taskRunnable;

    // 任务执行间隔（毫秒）
    private static final long TASK_INTERVAL = 10000; // 10秒

    // 任务执行计数器
    private int taskCounter = 0;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "服务创建");

        // 初始化Handler
        handler = new Handler();

        // 初始化定时任务
        taskRunnable = new Runnable() {
            @Override
            public void run() {
                // 执行后台任务
                performBackgroundTask();

                // 再次调度任务
                handler.postDelayed(this, TASK_INTERVAL);
            }
        };
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "服务启动");

        // 发送服务启动广播
        sendServiceStatusBroadcast(STATUS_STARTED, "后台账目监控服务已启动");

        // 启动定时任务
        handler.postDelayed(taskRunnable, 1000); // 1秒后开始执行

        // 返回START_STICKY，系统会在服务被杀死后尝试重新创建
        return START_STICKY;
    }

    /**
     * 执行后台任务
     */
    private void performBackgroundTask() {
        taskCounter++;
        Log.d(TAG, "执行第 " + taskCounter + " 次后台任务");

        // 发送任务执行中广播
        sendServiceStatusBroadcast(STATUS_PROCESSING, "正在执行第 " + taskCounter + " 次后台任务");

        // 模拟不同类型的后台任务
        switch (taskCounter % 4) {
            case 0:
                // 模拟账目整理
                simulateExpenseOrganization();
                break;
            case 1:
                // 模拟数据统计
                simulateDataStatistics();
                break;
            case 2:
                // 模拟提醒检查
                simulateReminderCheck();
                break;
            case 3:
                // 模拟备份检查
                simulateBackupCheck();
                break;
        }
    }

    /**
     * 模拟账目整理
     */
    private void simulateExpenseOrganization() {
        String currentTime = getCurrentTime();
        Log.d(TAG, "[" + currentTime + "] 正在整理账目数据...");

        // 这里可以添加实际的账目整理逻辑
        // 例如：按日期排序、去重、分类统计等

        // 发送提醒广播
        sendServiceStatusBroadcast(STATUS_PROCESSING,
                "[" + currentTime + "] 账目整理完成，数据已优化");
    }

    /**
     * 模拟数据统计
     */
    private void simulateDataStatistics() {
        String currentTime = getCurrentTime();
        Log.d(TAG, "[" + currentTime + "] 正在生成消费统计...");

        // 这里可以添加实际的数据统计逻辑
        // 例如：计算日均消费、分类占比、月度趋势等

        // 发送提醒广播
        sendServiceStatusBroadcast(STATUS_PROCESSING,
                "[" + currentTime + "] 消费统计已更新");
    }

    /**
     * 模拟提醒检查
     */
    private void simulateReminderCheck() {
        String currentTime = getCurrentTime();
        Log.d(TAG, "[" + currentTime + "] 正在检查记账提醒...");

        // 这里可以添加实际的提醒检查逻辑
        // 例如：检查今天是否已记账、是否超过预算等

        // 模拟提醒条件
        boolean needsReminder = (System.currentTimeMillis() % 3 == 0); // 随机决定是否需要提醒

        if (needsReminder) {
            Log.d(TAG, "[" + currentTime + "] 提醒：今天还没有记录支出！");
            sendServiceStatusBroadcast(STATUS_REMINDER,
                    "[" + currentTime + "] 提醒：今天还没有记录支出，点击立即记账");
        } else {
            sendServiceStatusBroadcast(STATUS_PROCESSING,
                    "[" + currentTime + "] 记账状态正常");
        }
    }

    /**
     * 模拟备份检查
     */
    private void simulateBackupCheck() {
        String currentTime = getCurrentTime();
        Log.d(TAG, "[" + currentTime + "] 正在检查数据备份...");

        // 这里可以添加实际的备份检查逻辑
        // 例如：检查上次备份时间、备份文件完整性等

        sendServiceStatusBroadcast(STATUS_PROCESSING,
                "[" + currentTime + "] 数据备份状态正常");
    }

    /**
     * 发送服务状态广播
     */
    private void sendServiceStatusBroadcast(int status, String message) {
        Intent broadcastIntent = new Intent(ACTION_SERVICE_STATUS);
        broadcastIntent.putExtra(EXTRA_STATUS, status);
        broadcastIntent.putExtra(EXTRA_MESSAGE, message);
        sendBroadcast(broadcastIntent);
    }

    /**
     * 获取当前时间字符串
     */
    private String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "服务销毁");

        // 发送服务停止广播
        sendServiceStatusBroadcast(STATUS_STOPPED, "后台账目监控服务已停止");

        // 移除所有待执行的任务
        if (handler != null && taskRunnable != null) {
            handler.removeCallbacks(taskRunnable);
        }

        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        // 这是一个Started Service，不需要绑定
        return null;
    }
}
