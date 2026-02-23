package com.example.firstapp;

/**
 * GA 機械手臂模擬所有常數集中管理
 * 可調參數為 static（非 final），可在 SettingsActivity 中修改
 */
public final class GAConfig {

    // ===== 畫面更新 =====
    public static final int FRAME_DELAY_MS = 16;  // ~60 FPS

    // ===== GA 參數 =====
    public static int POPULATION_SIZE = 10000;
    public static int CHROMOSOME_LENGTH = 100;
    public static int MAX_STEPS = 1000;         // 模擬步數安全上限（獨立於基因長度）
    public static int TOURNAMENT_SIZE = 7;
    public static int ELITE_COUNT = 50;
    public static float CROSSOVER_RATE = 0.85f;
    public static float MUTATION_RATE = 0.05f;
    public static int MAX_GENERATIONS = 300;
    public static int RENDER_TOP_N = 30;

    // ===== 手臂關節定義 =====
    public static final int JOINT_COUNT = 6;

    public static float[] LINK_LENGTHS = {0f, 120f, 100f, 60f, 40f, 30f};
    public static float[] JOINT_MIN_ANGLES = {-180f, -90f, -135f, -180f, -180f, -180f};
    public static float[] JOINT_MAX_ANGLES = {180f, 90f, 135f, 180f, 180f, 180f};
    public static float[] MAX_DELTA_ANGLES = {10f, 8f, 8f, 6f, 6f, 5f};

    // 結構性不可變
    public static final boolean[] JOINT_IS_XY = {true, false, false, false, true, false};
    public static final String[] JOINT_NAMES = {"Base", "Shoulder", "Elbow", "Wrist1", "Wrist2", "Wrist3"};
    public static final float MAX_REACH = 350f;
    public static float REACHABLE_RADIUS = MAX_REACH * 0.85f;  // ≈297px，考慮 XZ cos 投影的安全係數

    // ===== 地圖 =====
    public static float MAP_WIDTH = 800f;
    public static float MAP_HEIGHT = 800f;
    public static int OBSTACLE_COUNT = 5;
    public static int TARGET_COUNT = 3;
    public static float OBSTACLE_RADIUS = 20f;
    public static float TARGET_RADIUS = 15f;
    public static float BASE_SAFE_DISTANCE = 80f;
    public static float OBJECT_MIN_DISTANCE = 50f;

    // ===== 區域偵測半徑 =====
    public static float RED_ZONE_RADIUS = 25f;
    public static float YELLOW_ZONE_RADIUS = 50f;
    public static float GREEN_ZONE_RADIUS = 80f;

    // ===== 適應度權重 =====
    public static float W_SURVIVAL = 1.0f;
    public static float W_TASK_PROGRESS = 100.0f;
    public static float W_GREEN_ZONE = 0.5f;
    public static float W_RED_ZONE_PENALTY = 10.0f;
    public static float W_TASK_COMPLETE = 500.0f;
    public static float W_RETURN_HOME = 200.0f;
    public static float W_EFFICIENCY = 0.1f;
    public static float W_DISTANCE_SHAPING = 2.0f;     // 每步累積距離獎勵
    public static float W_MIN_DISTANCE_BONUS = 50.0f;   // 最近接近目標的獎勵

    // ===== 任務 =====
    public static float MOVE_TO_THRESHOLD = 15f;
    public static float RETURN_HOME_TOLERANCE = 5f;
    public static int DEFAULT_TASK_COMMANDS = 6;

    // ===== 模型持久化 =====
    public static int AUTO_SAVE_INTERVAL = 50;
    public static final String MODEL_DIR = "models";
    public static final String MODEL_PREFIX = "ga_model_";

    // ===== 多樣性保護 =====
    public static float IMMIGRANT_RATE = 0.05f;
    public static float MAX_MUTATION_MULTIPLIER = 3.0f;

    // ===== 背景線程 =====
    public static int SNAPSHOT_UPDATE_INTERVAL = 5;

    /**
     * 將所有可調參數重置為預設值
     */
    public static void resetDefaults() {
        // GA 核心
        POPULATION_SIZE = 10000;
        CHROMOSOME_LENGTH = 100;
        MAX_STEPS = 1000;
        TOURNAMENT_SIZE = 7;
        ELITE_COUNT = 50;
        CROSSOVER_RATE = 0.85f;
        MUTATION_RATE = 0.05f;
        MAX_GENERATIONS = 300;
        RENDER_TOP_N = 30;

        // 手臂關節
        LINK_LENGTHS = new float[]{0f, 120f, 100f, 60f, 40f, 30f};
        JOINT_MIN_ANGLES = new float[]{-180f, -90f, -135f, -180f, -180f, -180f};
        JOINT_MAX_ANGLES = new float[]{180f, 90f, 135f, 180f, 180f, 180f};
        MAX_DELTA_ANGLES = new float[]{10f, 8f, 8f, 6f, 6f, 5f};

        // 地圖
        MAP_WIDTH = 800f;
        MAP_HEIGHT = 800f;
        OBSTACLE_COUNT = 5;
        TARGET_COUNT = 3;
        OBSTACLE_RADIUS = 20f;
        TARGET_RADIUS = 15f;
        BASE_SAFE_DISTANCE = 80f;
        OBJECT_MIN_DISTANCE = 50f;

        // 區域偵測
        RED_ZONE_RADIUS = 25f;
        YELLOW_ZONE_RADIUS = 50f;
        GREEN_ZONE_RADIUS = 80f;

        // 適應度權重
        W_SURVIVAL = 1.0f;
        W_TASK_PROGRESS = 100.0f;
        W_GREEN_ZONE = 0.5f;
        W_RED_ZONE_PENALTY = 10.0f;
        W_TASK_COMPLETE = 500.0f;
        W_RETURN_HOME = 200.0f;
        W_EFFICIENCY = 0.1f;
        W_DISTANCE_SHAPING = 2.0f;
        W_MIN_DISTANCE_BONUS = 50.0f;

        // 任務
        MOVE_TO_THRESHOLD = 15f;
        RETURN_HOME_TOLERANCE = 5f;
        DEFAULT_TASK_COMMANDS = 3;

        // 持久化
        AUTO_SAVE_INTERVAL = 50;

        // 多樣性保護
        IMMIGRANT_RATE = 0.05f;
        MAX_MUTATION_MULTIPLIER = 3.0f;

        // 可達半徑
        REACHABLE_RADIUS = MAX_REACH * 0.85f;

        // 背景線程
        SNAPSHOT_UPDATE_INTERVAL = 5;
    }

    private GAConfig() {}
}
