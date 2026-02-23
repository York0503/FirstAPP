package com.example.firstapp;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.Random;

/**
 * 模擬管理器 — 協調 Engine + Renderer
 * 狀態機：INIT → RUNNING → EVALUATING → EVOLVING → 循環
 * 管理 UI 線程與背景線程之間的同步
 */
public class SimulationManager {

    public enum SimState {
        INIT, RUNNING, PAUSED, COMPLETED
    }

    /**
     * 狀態變更回呼（UI 線程）
     */
    public interface StateCallback {
        void onStateChanged(SimState newState);
        void onStatsUpdated(int generation, float bestFitness, int aliveCount);
        void onTrainingComplete();
    }

    private final Context context;
    private final StateCallback stateCallback;
    private final Handler uiHandler;

    // 模擬組件
    private SimulationMap map;
    private RobotArm templateArm;
    private TaskCommand[] tasks;
    private GeneticAlgorithm ga;
    private SimulationEngine engine;

    private SimState currentState = SimState.INIT;

    public SimulationManager(Context context, StateCallback stateCallback) {
        this.context = context;
        this.stateCallback = stateCallback;
        this.uiHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * 初始化模擬環境
     */
    public void init() {
        Random random = new Random();

        // 1. 建立地圖
        map = new SimulationMap(GAConfig.MAP_WIDTH, GAConfig.MAP_HEIGHT);
        map.generate(random);

        // 2. 建立模板手臂（底座在地圖中央）
        JointDef[] jointDefs = JointDef.createDefaults();
        templateArm = new RobotArm(jointDefs, map.getBaseCenterX(), map.getBaseCenterY());
        templateArm.saveInitialAngles();

        // 3. 生成任務
        TaskGenerator taskGen = new TaskGenerator();
        tasks = taskGen.generateDefault(map);

        // 4. 建立 GA
        ga = new GeneticAlgorithm(templateArm, tasks, map);

        // 5. 建立引擎
        engine = new SimulationEngine(ga, new SimulationEngine.Callback() {
            @Override
            public void onGenerationComplete(int generation, float bestFitness, int aliveCount) {
                uiHandler.post(() -> {
                    if (stateCallback != null) {
                        stateCallback.onStatsUpdated(generation, bestFitness, aliveCount);
                    }
                });
            }

            @Override
            public void onSnapshotUpdate(Individual[] topN, int generation, int step) {
                // 快照由 engine 內部管理，UI 線程透過 getTopNSnapshot() 讀取
            }

            @Override
            public void onTrainingComplete(int totalGenerations, float bestFitness) {
                uiHandler.post(() -> {
                    currentState = SimState.COMPLETED;
                    if (stateCallback != null) {
                        stateCallback.onStateChanged(SimState.COMPLETED);
                        stateCallback.onTrainingComplete();
                    }
                });
            }
        });

        currentState = SimState.INIT;
        if (stateCallback != null) {
            stateCallback.onStateChanged(SimState.INIT);
        }
    }

    /**
     * 開始訓練
     */
    public void startTraining() {
        if (engine == null) return;
        currentState = SimState.RUNNING;
        engine.start();
        if (stateCallback != null) {
            stateCallback.onStateChanged(SimState.RUNNING);
        }
    }

    /**
     * 暫停訓練
     */
    public void pauseTraining() {
        if (engine == null) return;
        currentState = SimState.PAUSED;
        engine.pause();
        if (stateCallback != null) {
            stateCallback.onStateChanged(SimState.PAUSED);
        }
    }

    /**
     * 恢復訓練
     */
    public void resumeTraining() {
        if (engine == null) return;
        currentState = SimState.RUNNING;
        engine.resume();
        if (stateCallback != null) {
            stateCallback.onStateChanged(SimState.RUNNING);
        }
    }

    /**
     * 停止並釋放資源
     */
    public void destroy() {
        if (engine != null) {
            engine.stop();
        }
    }

    // ===== Getters =====

    public SimState getCurrentState() {
        return currentState;
    }

    public SimulationMap getMap() {
        return map;
    }

    public SimulationEngine getEngine() {
        return engine;
    }

    public RobotArm getTemplateArm() {
        return templateArm;
    }

    public TaskCommand[] getTasks() {
        return tasks;
    }

    public GeneticAlgorithm getGA() {
        return ga;
    }
}
