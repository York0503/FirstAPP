package com.example.firstapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/**
 * GA 模擬 Activity
 * 全螢幕顯示模擬畫面
 */
public class SimulationActivity extends AppCompatActivity implements SimulationManager.StateCallback {

    private SimulationView simulationView;
    private SimulationManager manager;
    private Button btnBack;
    private Button btnStartPause;
    private Button btnReset;
    private Button btnSettings;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simulation);

        // 保持螢幕常亮
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // 全螢幕沉浸模式
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.hide(WindowInsetsCompat.Type.systemBars());
        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);

        // 綁定 View
        simulationView = findViewById(R.id.simulationView);
        btnBack = findViewById(R.id.btnBack);
        btnStartPause = findViewById(R.id.btnStartPause);
        btnReset = findViewById(R.id.btnReset);
        btnSettings = findViewById(R.id.btnSettings);
        btnSave = findViewById(R.id.btnSave);

        // 初始化 Manager
        manager = new SimulationManager(this, this);
        manager.init();
        simulationView.setManager(manager);

        // 按鈕事件
        btnBack.setOnClickListener(v -> finish());
        btnStartPause.setOnClickListener(v -> toggleStartPause());
        btnReset.setOnClickListener(v -> handleReset());
        btnSettings.setOnClickListener(v -> openSettings());
        btnSave.setOnClickListener(v -> saveModel());

        updateButtonStates();
    }

    private void toggleStartPause() {
        switch (manager.getCurrentState()) {
            case INIT:
                manager.startTraining();
                btnStartPause.setText("暫停");
                break;
            case RUNNING:
                manager.pauseTraining();
                btnStartPause.setText("繼續");
                break;
            case PAUSED:
                manager.resumeTraining();
                btnStartPause.setText("暫停");
                break;
            case COMPLETED:
                // 訓練完成，重新初始化
                manager.destroy();
                manager = new SimulationManager(this, this);
                manager.init();
                simulationView.setManager(manager);
                manager.startTraining();
                btnStartPause.setText("暫停");
                break;
        }
        updateButtonStates();
    }

    private void handleReset() {
        SimulationManager.SimState state = manager.getCurrentState();
        if (state == SimulationManager.SimState.INIT) {
            return; // INIT 狀態不需動作
        }

        new AlertDialog.Builder(this)
                .setTitle("取消重新訓練")
                .setMessage("確定要停止目前的訓練並重新開始嗎？")
                .setPositiveButton("確定", (dialog, which) -> {
                    manager.destroy();
                    manager = new SimulationManager(this, this);
                    manager.init();
                    simulationView.setManager(manager);
                    btnStartPause.setText("開始訓練");
                    updateButtonStates();
                    Toast.makeText(this, "已重置，可重新開始訓練", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void openSettings() {
        SimulationManager.SimState state = manager.getCurrentState();
        // 訓練中先暫停
        if (state == SimulationManager.SimState.RUNNING) {
            manager.pauseTraining();
            btnStartPause.setText("繼續");
            updateButtonStates();
        }
        startActivity(new Intent(this, SettingsActivity.class));
    }

    private void saveModel() {
        if (manager.getEngine() == null) return;

        try {
            ModelSerializer serializer = new ModelSerializer(this);
            String filename = serializer.save(manager);
            Toast.makeText(this, "模型已儲存: " + filename, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "儲存失敗: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateButtonStates() {
        SimulationManager.SimState state = manager.getCurrentState();
        boolean isInit = (state == SimulationManager.SimState.INIT);
        btnReset.setEnabled(!isInit);
        btnReset.setAlpha(isInit ? 0.5f : 1.0f);
    }

    // ===== StateCallback =====

    @Override
    public void onStateChanged(SimulationManager.SimState newState) {
        updateButtonStates();
    }

    @Override
    public void onStatsUpdated(int generation, float bestFitness, int aliveCount) {
        // 統計數據更新（已在 SimulationRenderer HUD 中顯示）
    }

    @Override
    public void onTrainingComplete() {
        btnStartPause.setText("重新訓練");
        updateButtonStates();
        Toast.makeText(this, "訓練完成!", Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        simulationView.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        simulationView.pause();
        if (manager.getCurrentState() == SimulationManager.SimState.RUNNING) {
            manager.pauseTraining();
            btnStartPause.setText("繼續");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        manager.destroy();
    }
}
