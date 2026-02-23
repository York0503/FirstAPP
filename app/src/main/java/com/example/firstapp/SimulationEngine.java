package com.example.firstapp;

import android.os.Handler;
import android.os.HandlerThread;

/**
 * 模擬引擎 — 背景線程
 * 負責在背景執行 10,000 個體的 GA 模擬，不受 UI 幀率限制
 * 產出 Top N 快照給 UI 線程渲染
 */
public class SimulationEngine {

    public enum State {
        IDLE, RUNNING, PAUSED, COMPLETED
    }

    /**
     * 引擎事件回呼（在背景線程呼叫）
     */
    public interface Callback {
        void onGenerationComplete(int generation, float bestFitness, int aliveCount);
        void onSnapshotUpdate(Individual[] topN, int generation, int step);
        void onTrainingComplete(int totalGenerations, float bestFitness);
    }

    private final GeneticAlgorithm ga;
    private final Callback callback;

    private HandlerThread workerThread;
    private Handler workerHandler;

    private volatile State state = State.IDLE;
    private volatile Individual[] currentTopN;  // UI 線程讀取的 Top N 快照
    private volatile int currentGeneration;
    private volatile float currentBestFitness;
    private volatile int currentAliveCount;
    private volatile int currentStep;

    public SimulationEngine(GeneticAlgorithm ga, Callback callback) {
        this.ga = ga;
        this.callback = callback;
    }

    /**
     * 啟動訓練（在背景線程執行）
     */
    public void start() {
        if (state == State.RUNNING) return;

        workerThread = new HandlerThread("GA-SimulationEngine");
        workerThread.start();
        workerHandler = new Handler(workerThread.getLooper());

        state = State.RUNNING;

        workerHandler.post(this::runTrainingLoop);
    }

    /**
     * 訓練主迴圈
     */
    private void runTrainingLoop() {
        ga.initPopulation();

        for (int gen = 0; gen < GAConfig.MAX_GENERATIONS; gen++) {
            if (state != State.RUNNING) break;

            currentGeneration = gen;

            // 模擬一代（含快照回呼）
            ga.simulateGeneration((topN, step) -> {
                currentStep = step;
                synchronized (SimulationEngine.this) {
                    currentTopN = topN;
                }
                if (callback != null) {
                    callback.onSnapshotUpdate(topN, currentGeneration, step);
                }
            });

            // 演化
            ga.evolve();

            currentBestFitness = ga.getBestFitness();
            currentAliveCount = ga.getAliveCount();

            // 更新最終 Top N
            synchronized (this) {
                currentTopN = ga.getTopN(GAConfig.RENDER_TOP_N);
            }

            if (callback != null) {
                callback.onGenerationComplete(gen, currentBestFitness, currentAliveCount);
            }

            // 暫停支援
            while (state == State.PAUSED) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }

        state = State.COMPLETED;
        if (callback != null) {
            callback.onTrainingComplete(currentGeneration, currentBestFitness);
        }
    }

    /**
     * 暫停訓練
     */
    public void pause() {
        if (state == State.RUNNING) {
            state = State.PAUSED;
        }
    }

    /**
     * 恢復訓練
     */
    public void resume() {
        if (state == State.PAUSED) {
            state = State.RUNNING;
        }
    }

    /**
     * 停止訓練並釋放資源
     */
    public void stop() {
        state = State.IDLE;
        if (workerThread != null) {
            workerThread.quitSafely();
            workerThread = null;
            workerHandler = null;
        }
    }

    // ===== UI 線程安全讀取 =====

    /**
     * 取得 Top N 快照（synchronized 保護）
     */
    public synchronized Individual[] getTopNSnapshot() {
        return currentTopN;
    }

    public State getState() {
        return state;
    }

    public int getCurrentGeneration() {
        return currentGeneration;
    }

    public float getCurrentBestFitness() {
        return currentBestFitness;
    }

    public int getCurrentAliveCount() {
        return currentAliveCount;
    }

    public int getCurrentStep() {
        return currentStep;
    }

    public GeneticAlgorithm getGA() {
        return ga;
    }
}
