package com.example.myapplication;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * 后台任务独立页面
 * 包含启动/停止后台服务的按钮，展示服务状态
 */
public class BackgroundTaskActivity extends AppCompatActivity {
    private static final String TAG = "BackgroundTaskActivity";

    // UI组件
    private TextView tvServiceStatus;
    private Button btnStartService;
    private Button btnStopService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_task);

        // 初始化UI
        initViews();
        // 设置按钮点击事件
        setupClickListeners();
    }

    /**
     * 初始化UI组件
     */
    private void initViews() {
        tvServiceStatus = findViewById(R.id.tv_service_status);
        btnStartService = findViewById(R.id.btn_start_service);
        btnStopService = findViewById(R.id.btn_stop_service);

        // 初始状态：停止按钮禁用
        btnStopService.setEnabled(false);
        tvServiceStatus.setText("后台任务状态：未启动");
        tvServiceStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
    }

    /**
     * 设置按钮点击事件
     */
    private void setupClickListeners() {
        // 启动后台服务
        btnStartService.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startExpenseMonitorService();
            }
        });

        // 停止后台服务
        btnStopService.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopExpenseMonitorService();
            }
        });
    }

    /**
     * 启动账目监控服务
     */
    private void startExpenseMonitorService() {
        Intent serviceIntent = new Intent(this, ExpenseMonitorService.class);
        startService(serviceIntent);

        // 更新UI状态
        tvServiceStatus.setText("后台任务状态：运行中");
        tvServiceStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        btnStartService.setEnabled(false);
        btnStopService.setEnabled(true);

        Toast.makeText(this, "后台账目监控服务已启动", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "后台服务已启动，开始执行模拟任务");
    }

    /**
     * 停止账目监控服务
     */
    private void stopExpenseMonitorService() {
        Intent serviceIntent = new Intent(this, ExpenseMonitorService.class);
        stopService(serviceIntent);

        // 更新UI状态
        tvServiceStatus.setText("后台任务状态：已停止");
        tvServiceStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        btnStartService.setEnabled(true);
        btnStopService.setEnabled(false);

        Toast.makeText(this, "后台账目监控服务已停止", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "后台服务已停止");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 页面销毁时，若服务还在运行，不主动停止（保持后台运行特性）
    }
}
