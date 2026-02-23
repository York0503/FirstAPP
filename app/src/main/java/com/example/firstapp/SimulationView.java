package com.example.firstapp;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.View;

/**
 * 模擬 View — 協調者
 * 整合 SimulationManager + SimulationRenderer
 * 使用 GameLoop 驅動 UI 刷新
 */
public class SimulationView extends View implements GameLoop.Callback {

    private GameLoop gameLoop;
    private SimulationManager manager;
    private SimulationRenderer renderer;

    private boolean initialized = false;

    // UI 線程的快照資料
    private Individual[] displayTopN;
    private int displayGeneration;
    private float displayBestFitness;
    private int displayAliveCount;

    public SimulationView(Context context) {
        super(context);
        init();
    }

    public SimulationView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SimulationView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        gameLoop = new GameLoop(this, this);
        renderer = new SimulationRenderer();
    }

    /**
     * 設定 SimulationManager（由 Activity 注入）
     */
    public void setManager(SimulationManager manager) {
        this.manager = manager;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (manager != null && manager.getMap() != null) {
            renderer.updateScale(w, h, manager.getMap().getWidth(), manager.getMap().getHeight());
        }
        initialized = true;
    }

    /**
     * GameLoop 回呼：每幀更新
     * 從 Engine 讀取 Top N 快照
     */
    @Override
    public void onUpdate() {
        if (manager == null || manager.getEngine() == null) return;

        SimulationEngine engine = manager.getEngine();

        // 讀取快照（synchronized 在 engine 內部）
        displayTopN = engine.getTopNSnapshot();
        displayGeneration = engine.getCurrentGeneration();
        displayBestFitness = engine.getCurrentBestFitness();
        displayAliveCount = engine.getCurrentAliveCount();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (!initialized || manager == null) return;

        // 更新縮放（支援螢幕旋轉）
        if (manager.getMap() != null) {
            renderer.updateScale(getWidth(), getHeight(),
                    manager.getMap().getWidth(), manager.getMap().getHeight());
        }

        renderer.draw(canvas,
                manager.getMap(),
                displayTopN,
                displayGeneration,
                displayBestFitness,
                displayAliveCount,
                GAConfig.POPULATION_SIZE,
                manager.getTasks());
    }

    /**
     * 恢復渲染迴圈
     */
    public void resume() {
        gameLoop.start();
    }

    /**
     * 暫停渲染迴圈
     */
    public void pause() {
        gameLoop.stop();
    }
}
