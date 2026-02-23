package com.example.firstapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;

/**
 * 超參數設定頁面
 * 讀取/寫入 GAConfig 靜態變數，下次訓練時生效
 */
public class SettingsActivity extends AppCompatActivity {

    // 每個參數行包含 label + editText
    private static class ParamRow {
        final String name;
        EditText editText;

        ParamRow(String name) {
            this.name = name;
        }
    }

    // GA 核心
    private ParamRow rowPopulationSize = new ParamRow("POPULATION_SIZE");
    private ParamRow rowChromosomeLength = new ParamRow("CHROMOSOME_LENGTH");
    private ParamRow rowMaxSteps = new ParamRow("MAX_STEPS");
    private ParamRow rowTournamentSize = new ParamRow("TOURNAMENT_SIZE");
    private ParamRow rowEliteCount = new ParamRow("ELITE_COUNT");
    private ParamRow rowCrossoverRate = new ParamRow("CROSSOVER_RATE");
    private ParamRow rowMutationRate = new ParamRow("MUTATION_RATE");
    private ParamRow rowMaxGenerations = new ParamRow("MAX_GENERATIONS");
    private ParamRow rowRenderTopN = new ParamRow("RENDER_TOP_N");

    // 多樣性保護
    private ParamRow rowImmigrantRate = new ParamRow("IMMIGRANT_RATE");
    private ParamRow rowMaxMutationMultiplier = new ParamRow("MAX_MUTATION_MULT");

    // 手臂關節 (array → comma-separated string)
    private ParamRow rowLinkLengths = new ParamRow("LINK_LENGTHS");
    private ParamRow rowJointMinAngles = new ParamRow("JOINT_MIN_ANGLES");
    private ParamRow rowJointMaxAngles = new ParamRow("JOINT_MAX_ANGLES");
    private ParamRow rowMaxDeltaAngles = new ParamRow("MAX_DELTA_ANGLES");

    // 地圖
    private ParamRow rowMapWidth = new ParamRow("MAP_WIDTH");
    private ParamRow rowMapHeight = new ParamRow("MAP_HEIGHT");
    private ParamRow rowObstacleCount = new ParamRow("OBSTACLE_COUNT");
    private ParamRow rowTargetCount = new ParamRow("TARGET_COUNT");
    private ParamRow rowObstacleRadius = new ParamRow("OBSTACLE_RADIUS");
    private ParamRow rowTargetRadius = new ParamRow("TARGET_RADIUS");
    private ParamRow rowBaseSafeDistance = new ParamRow("BASE_SAFE_DIST");
    private ParamRow rowObjectMinDistance = new ParamRow("OBJ_MIN_DIST");

    // 區域偵測
    private ParamRow rowRedZoneRadius = new ParamRow("RED_ZONE_R");
    private ParamRow rowYellowZoneRadius = new ParamRow("YELLOW_ZONE_R");
    private ParamRow rowGreenZoneRadius = new ParamRow("GREEN_ZONE_R");

    // 適應度權重
    private ParamRow rowWSurvival = new ParamRow("W_SURVIVAL");
    private ParamRow rowWTaskProgress = new ParamRow("W_TASK_PROGRESS");
    private ParamRow rowWGreenZone = new ParamRow("W_GREEN_ZONE");
    private ParamRow rowWRedZonePenalty = new ParamRow("W_RED_ZONE_PEN");
    private ParamRow rowWTaskComplete = new ParamRow("W_TASK_COMPLETE");
    private ParamRow rowWReturnHome = new ParamRow("W_RETURN_HOME");
    private ParamRow rowWEfficiency = new ParamRow("W_EFFICIENCY");
    private ParamRow rowWDistShaping = new ParamRow("W_DIST_SHAPING");
    private ParamRow rowWMinDistBonus = new ParamRow("W_MIN_DIST_BONUS");

    // 任務
    private ParamRow rowMoveToThreshold = new ParamRow("MOVE_THRESHOLD");
    private ParamRow rowReturnHomeTolerance = new ParamRow("RETURN_TOL");
    private ParamRow rowDefaultTaskCommands = new ParamRow("TASK_COMMANDS");

    // 持久化/背景
    private ParamRow rowAutoSaveInterval = new ParamRow("AUTO_SAVE_INT");
    private ParamRow rowSnapshotUpdateInterval = new ParamRow("SNAPSHOT_INT");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // 綁定所有行
        bindRow(R.id.rowPopulationSize, rowPopulationSize);
        bindRow(R.id.rowChromosomeLength, rowChromosomeLength);
        bindRow(R.id.rowMaxSteps, rowMaxSteps);
        bindRow(R.id.rowTournamentSize, rowTournamentSize);
        bindRow(R.id.rowEliteCount, rowEliteCount);
        bindRow(R.id.rowCrossoverRate, rowCrossoverRate);
        bindRow(R.id.rowMutationRate, rowMutationRate);
        bindRow(R.id.rowMaxGenerations, rowMaxGenerations);
        bindRow(R.id.rowRenderTopN, rowRenderTopN);

        bindRow(R.id.rowImmigrantRate, rowImmigrantRate);
        bindRow(R.id.rowMaxMutationMultiplier, rowMaxMutationMultiplier);

        bindRow(R.id.rowLinkLengths, rowLinkLengths);
        bindRow(R.id.rowJointMinAngles, rowJointMinAngles);
        bindRow(R.id.rowJointMaxAngles, rowJointMaxAngles);
        bindRow(R.id.rowMaxDeltaAngles, rowMaxDeltaAngles);

        bindRow(R.id.rowMapWidth, rowMapWidth);
        bindRow(R.id.rowMapHeight, rowMapHeight);
        bindRow(R.id.rowObstacleCount, rowObstacleCount);
        bindRow(R.id.rowTargetCount, rowTargetCount);
        bindRow(R.id.rowObstacleRadius, rowObstacleRadius);
        bindRow(R.id.rowTargetRadius, rowTargetRadius);
        bindRow(R.id.rowBaseSafeDistance, rowBaseSafeDistance);
        bindRow(R.id.rowObjectMinDistance, rowObjectMinDistance);

        bindRow(R.id.rowRedZoneRadius, rowRedZoneRadius);
        bindRow(R.id.rowYellowZoneRadius, rowYellowZoneRadius);
        bindRow(R.id.rowGreenZoneRadius, rowGreenZoneRadius);

        bindRow(R.id.rowWSurvival, rowWSurvival);
        bindRow(R.id.rowWTaskProgress, rowWTaskProgress);
        bindRow(R.id.rowWGreenZone, rowWGreenZone);
        bindRow(R.id.rowWRedZonePenalty, rowWRedZonePenalty);
        bindRow(R.id.rowWTaskComplete, rowWTaskComplete);
        bindRow(R.id.rowWReturnHome, rowWReturnHome);
        bindRow(R.id.rowWEfficiency, rowWEfficiency);
        bindRow(R.id.rowWDistShaping, rowWDistShaping);
        bindRow(R.id.rowWMinDistBonus, rowWMinDistBonus);

        bindRow(R.id.rowMoveToThreshold, rowMoveToThreshold);
        bindRow(R.id.rowReturnHomeTolerance, rowReturnHomeTolerance);
        bindRow(R.id.rowDefaultTaskCommands, rowDefaultTaskCommands);

        bindRow(R.id.rowAutoSaveInterval, rowAutoSaveInterval);
        bindRow(R.id.rowSnapshotUpdateInterval, rowSnapshotUpdateInterval);

        // 設定 array 類型的 EditText 為 text 輸入（因為是逗號分隔）
        rowLinkLengths.editText.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        rowJointMinAngles.editText.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        rowJointMaxAngles.editText.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        rowMaxDeltaAngles.editText.setInputType(android.text.InputType.TYPE_CLASS_TEXT);

        // 載入當前值
        loadValues();

        // 按鈕事件
        findViewById(R.id.btnSettingsBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnResetDefaults).setOnClickListener(v -> {
            GAConfig.resetDefaults();
            loadValues();
            Toast.makeText(this, "已重置為預設值", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btnSettingsSave).setOnClickListener(v -> saveSettings());
    }

    private void bindRow(int rowId, ParamRow row) {
        View rowView = findViewById(rowId);
        TextView tvName = rowView.findViewById(R.id.tvParamName);
        tvName.setText(row.name);
        row.editText = rowView.findViewById(R.id.etParamValue);
    }

    private void loadValues() {
        // GA 核心
        rowPopulationSize.editText.setText(String.valueOf(GAConfig.POPULATION_SIZE));
        rowChromosomeLength.editText.setText(String.valueOf(GAConfig.CHROMOSOME_LENGTH));
        rowMaxSteps.editText.setText(String.valueOf(GAConfig.MAX_STEPS));
        rowTournamentSize.editText.setText(String.valueOf(GAConfig.TOURNAMENT_SIZE));
        rowEliteCount.editText.setText(String.valueOf(GAConfig.ELITE_COUNT));
        rowCrossoverRate.editText.setText(String.valueOf(GAConfig.CROSSOVER_RATE));
        rowMutationRate.editText.setText(String.valueOf(GAConfig.MUTATION_RATE));
        rowMaxGenerations.editText.setText(String.valueOf(GAConfig.MAX_GENERATIONS));
        rowRenderTopN.editText.setText(String.valueOf(GAConfig.RENDER_TOP_N));

        // 多樣性保護
        rowImmigrantRate.editText.setText(String.valueOf(GAConfig.IMMIGRANT_RATE));
        rowMaxMutationMultiplier.editText.setText(String.valueOf(GAConfig.MAX_MUTATION_MULTIPLIER));

        // 手臂關節 (array → comma-separated)
        rowLinkLengths.editText.setText(floatArrayToString(GAConfig.LINK_LENGTHS));
        rowJointMinAngles.editText.setText(floatArrayToString(GAConfig.JOINT_MIN_ANGLES));
        rowJointMaxAngles.editText.setText(floatArrayToString(GAConfig.JOINT_MAX_ANGLES));
        rowMaxDeltaAngles.editText.setText(floatArrayToString(GAConfig.MAX_DELTA_ANGLES));

        // 地圖
        rowMapWidth.editText.setText(String.valueOf(GAConfig.MAP_WIDTH));
        rowMapHeight.editText.setText(String.valueOf(GAConfig.MAP_HEIGHT));
        rowObstacleCount.editText.setText(String.valueOf(GAConfig.OBSTACLE_COUNT));
        rowTargetCount.editText.setText(String.valueOf(GAConfig.TARGET_COUNT));
        rowObstacleRadius.editText.setText(String.valueOf(GAConfig.OBSTACLE_RADIUS));
        rowTargetRadius.editText.setText(String.valueOf(GAConfig.TARGET_RADIUS));
        rowBaseSafeDistance.editText.setText(String.valueOf(GAConfig.BASE_SAFE_DISTANCE));
        rowObjectMinDistance.editText.setText(String.valueOf(GAConfig.OBJECT_MIN_DISTANCE));

        // 區域偵測
        rowRedZoneRadius.editText.setText(String.valueOf(GAConfig.RED_ZONE_RADIUS));
        rowYellowZoneRadius.editText.setText(String.valueOf(GAConfig.YELLOW_ZONE_RADIUS));
        rowGreenZoneRadius.editText.setText(String.valueOf(GAConfig.GREEN_ZONE_RADIUS));

        // 適應度權重
        rowWSurvival.editText.setText(String.valueOf(GAConfig.W_SURVIVAL));
        rowWTaskProgress.editText.setText(String.valueOf(GAConfig.W_TASK_PROGRESS));
        rowWGreenZone.editText.setText(String.valueOf(GAConfig.W_GREEN_ZONE));
        rowWRedZonePenalty.editText.setText(String.valueOf(GAConfig.W_RED_ZONE_PENALTY));
        rowWTaskComplete.editText.setText(String.valueOf(GAConfig.W_TASK_COMPLETE));
        rowWReturnHome.editText.setText(String.valueOf(GAConfig.W_RETURN_HOME));
        rowWEfficiency.editText.setText(String.valueOf(GAConfig.W_EFFICIENCY));
        rowWDistShaping.editText.setText(String.valueOf(GAConfig.W_DISTANCE_SHAPING));
        rowWMinDistBonus.editText.setText(String.valueOf(GAConfig.W_MIN_DISTANCE_BONUS));

        // 任務
        rowMoveToThreshold.editText.setText(String.valueOf(GAConfig.MOVE_TO_THRESHOLD));
        rowReturnHomeTolerance.editText.setText(String.valueOf(GAConfig.RETURN_HOME_TOLERANCE));
        rowDefaultTaskCommands.editText.setText(String.valueOf(GAConfig.DEFAULT_TASK_COMMANDS));

        // 持久化/背景
        rowAutoSaveInterval.editText.setText(String.valueOf(GAConfig.AUTO_SAVE_INTERVAL));
        rowSnapshotUpdateInterval.editText.setText(String.valueOf(GAConfig.SNAPSHOT_UPDATE_INTERVAL));
    }

    private void saveSettings() {
        try {
            // GA 核心
            GAConfig.POPULATION_SIZE = parseInt(rowPopulationSize);
            GAConfig.CHROMOSOME_LENGTH = parseInt(rowChromosomeLength);
            GAConfig.MAX_STEPS = parseInt(rowMaxSteps);
            GAConfig.TOURNAMENT_SIZE = parseInt(rowTournamentSize);
            GAConfig.ELITE_COUNT = parseInt(rowEliteCount);
            GAConfig.CROSSOVER_RATE = parseFloat(rowCrossoverRate);
            GAConfig.MUTATION_RATE = parseFloat(rowMutationRate);
            GAConfig.MAX_GENERATIONS = parseInt(rowMaxGenerations);
            GAConfig.RENDER_TOP_N = parseInt(rowRenderTopN);

            // 多樣性保護
            GAConfig.IMMIGRANT_RATE = parseFloat(rowImmigrantRate);
            GAConfig.MAX_MUTATION_MULTIPLIER = parseFloat(rowMaxMutationMultiplier);

            // 手臂關節
            GAConfig.LINK_LENGTHS = parseFloatArray(rowLinkLengths, GAConfig.JOINT_COUNT);
            GAConfig.JOINT_MIN_ANGLES = parseFloatArray(rowJointMinAngles, GAConfig.JOINT_COUNT);
            GAConfig.JOINT_MAX_ANGLES = parseFloatArray(rowJointMaxAngles, GAConfig.JOINT_COUNT);
            GAConfig.MAX_DELTA_ANGLES = parseFloatArray(rowMaxDeltaAngles, GAConfig.JOINT_COUNT);

            // 地圖
            GAConfig.MAP_WIDTH = parseFloat(rowMapWidth);
            GAConfig.MAP_HEIGHT = parseFloat(rowMapHeight);
            GAConfig.OBSTACLE_COUNT = parseInt(rowObstacleCount);
            GAConfig.TARGET_COUNT = parseInt(rowTargetCount);
            GAConfig.OBSTACLE_RADIUS = parseFloat(rowObstacleRadius);
            GAConfig.TARGET_RADIUS = parseFloat(rowTargetRadius);
            GAConfig.BASE_SAFE_DISTANCE = parseFloat(rowBaseSafeDistance);
            GAConfig.OBJECT_MIN_DISTANCE = parseFloat(rowObjectMinDistance);

            // 區域偵測
            GAConfig.RED_ZONE_RADIUS = parseFloat(rowRedZoneRadius);
            GAConfig.YELLOW_ZONE_RADIUS = parseFloat(rowYellowZoneRadius);
            GAConfig.GREEN_ZONE_RADIUS = parseFloat(rowGreenZoneRadius);

            // 適應度權重
            GAConfig.W_SURVIVAL = parseFloat(rowWSurvival);
            GAConfig.W_TASK_PROGRESS = parseFloat(rowWTaskProgress);
            GAConfig.W_GREEN_ZONE = parseFloat(rowWGreenZone);
            GAConfig.W_RED_ZONE_PENALTY = parseFloat(rowWRedZonePenalty);
            GAConfig.W_TASK_COMPLETE = parseFloat(rowWTaskComplete);
            GAConfig.W_RETURN_HOME = parseFloat(rowWReturnHome);
            GAConfig.W_EFFICIENCY = parseFloat(rowWEfficiency);
            GAConfig.W_DISTANCE_SHAPING = parseFloat(rowWDistShaping);
            GAConfig.W_MIN_DISTANCE_BONUS = parseFloat(rowWMinDistBonus);

            // 任務
            GAConfig.MOVE_TO_THRESHOLD = parseFloat(rowMoveToThreshold);
            GAConfig.RETURN_HOME_TOLERANCE = parseFloat(rowReturnHomeTolerance);
            GAConfig.DEFAULT_TASK_COMMANDS = parseInt(rowDefaultTaskCommands);

            // 持久化/背景
            GAConfig.AUTO_SAVE_INTERVAL = parseInt(rowAutoSaveInterval);
            GAConfig.SNAPSHOT_UPDATE_INTERVAL = parseInt(rowSnapshotUpdateInterval);

            Toast.makeText(this, "設定已儲存，下次訓練時生效", Toast.LENGTH_SHORT).show();
            finish();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "輸入格式錯誤: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // ===== 工具方法 =====

    private int parseInt(ParamRow row) {
        return Integer.parseInt(row.editText.getText().toString().trim());
    }

    private float parseFloat(ParamRow row) {
        return Float.parseFloat(row.editText.getText().toString().trim());
    }

    private float[] parseFloatArray(ParamRow row, int expectedLength) {
        String text = row.editText.getText().toString().trim();
        String[] parts = text.split(",");
        if (parts.length != expectedLength) {
            throw new NumberFormatException(
                    row.name + " 需要 " + expectedLength + " 個值，但得到 " + parts.length + " 個");
        }
        float[] result = new float[expectedLength];
        for (int i = 0; i < expectedLength; i++) {
            result[i] = Float.parseFloat(parts[i].trim());
        }
        return result;
    }

    private String floatArrayToString(float[] arr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) sb.append(", ");
            // 整數就不顯示小數點
            if (arr[i] == (int) arr[i]) {
                sb.append((int) arr[i]);
            } else {
                sb.append(arr[i]);
            }
        }
        return sb.toString();
    }
}
