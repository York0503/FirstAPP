package com.example.firstapp;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * 模擬渲染器
 * 只負責繪製 Top N 手臂 + 物件 + 區域 + HUD
 */
public class SimulationRenderer {

    // 繪圖用 Paint
    private final Paint armPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint jointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint obstaclePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint targetPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint zonePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hudBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressFgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // 畫面縮放（地圖座標 → 螢幕座標）
    private float scaleX = 1f;
    private float scaleY = 1f;
    private float offsetX = 0f;
    private float offsetY = 0f;

    public SimulationRenderer() {
        armPaint.setStrokeWidth(4f);
        armPaint.setStyle(Paint.Style.STROKE);
        armPaint.setStrokeCap(Paint.Cap.ROUND);

        jointPaint.setStyle(Paint.Style.FILL);

        obstaclePaint.setColor(Color.RED);
        obstaclePaint.setStyle(Paint.Style.FILL);

        targetPaint.setColor(Color.BLUE);
        targetPaint.setStyle(Paint.Style.FILL);

        zonePaint.setStyle(Paint.Style.STROKE);
        zonePaint.setStrokeWidth(1.5f);

        hudPaint.setColor(Color.WHITE);
        hudPaint.setTextSize(32f);
        hudPaint.setStyle(Paint.Style.FILL);

        hudBgPaint.setColor(Color.argb(160, 0, 0, 0));
        hudBgPaint.setStyle(Paint.Style.FILL);

        basePaint.setColor(Color.DKGRAY);
        basePaint.setStyle(Paint.Style.FILL);

        gridPaint.setColor(Color.argb(30, 255, 255, 255));
        gridPaint.setStrokeWidth(1f);

        progressBgPaint.setColor(Color.argb(100, 255, 255, 255));
        progressBgPaint.setStyle(Paint.Style.FILL);

        progressFgPaint.setColor(Color.argb(200, 0, 200, 100));
        progressFgPaint.setStyle(Paint.Style.FILL);
    }

    /**
     * 計算縮放比例（地圖座標 → 螢幕座標）
     */
    public void updateScale(int canvasWidth, int canvasHeight, float mapWidth, float mapHeight) {
        float scale = Math.min((float) canvasWidth / mapWidth, (float) canvasHeight / mapHeight);
        scaleX = scale;
        scaleY = scale;
        offsetX = (canvasWidth - mapWidth * scale) / 2f;
        offsetY = (canvasHeight - mapHeight * scale) / 2f;
    }

    private float toScreenX(float mapX) {
        return mapX * scaleX + offsetX;
    }

    private float toScreenY(float mapY) {
        return mapY * scaleY + offsetY;
    }

    private float toScreenSize(float mapSize) {
        return mapSize * scaleX;
    }

    /**
     * 繪製完整場景
     */
    public void draw(Canvas canvas, SimulationMap map, Individual[] topN,
                     int generation, float bestFitness, int aliveCount,
                     int totalPopulation, TaskCommand[] tasks) {
        // 背景
        canvas.drawColor(Color.rgb(20, 20, 30));

        if (map == null) return;

        // 繪製網格
        drawGrid(canvas, map);

        // 繪製區域圓（只為最佳手臂顯示）
        if (topN != null && topN.length > 0) {
            drawZones(canvas, topN[0], map);
        }

        // 繪製地圖物件
        drawMapObjects(canvas, map);

        // 繪製底座
        drawBase(canvas, map);

        // 繪製 Top N 手臂
        if (topN != null) {
            drawArms(canvas, topN);
        }

        // 繪製 HUD
        drawHUD(canvas, generation, bestFitness, aliveCount, totalPopulation, tasks, topN);
    }

    /**
     * 繪製背景網格
     */
    private void drawGrid(Canvas canvas, SimulationMap map) {
        float gridSize = 50f;
        for (float x = 0; x <= map.getWidth(); x += gridSize) {
            canvas.drawLine(toScreenX(x), toScreenY(0),
                    toScreenX(x), toScreenY(map.getHeight()), gridPaint);
        }
        for (float y = 0; y <= map.getHeight(); y += gridSize) {
            canvas.drawLine(toScreenX(0), toScreenY(y),
                    toScreenX(map.getWidth()), toScreenY(y), gridPaint);
        }
    }

    /**
     * 繪製區域同心圓（只為最佳個體的目標物件繪製）
     */
    private void drawZones(Canvas canvas, Individual bestIndividual, SimulationMap map) {
        for (MapObject obj : map.getObjects()) {
            float cx = toScreenX(obj.x);
            float cy = toScreenY(obj.y);

            // 綠區
            zonePaint.setColor(Color.argb(40, 0, 255, 0));
            zonePaint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(cx, cy, toScreenSize(obj.greenZoneRadius), zonePaint);

            // 黃區
            zonePaint.setColor(Color.argb(50, 255, 255, 0));
            canvas.drawCircle(cx, cy, toScreenSize(obj.yellowZoneRadius), zonePaint);

            // 紅區
            zonePaint.setColor(Color.argb(60, 255, 0, 0));
            canvas.drawCircle(cx, cy, toScreenSize(obj.redZoneRadius), zonePaint);
        }
    }

    /**
     * 繪製地圖物件（障礙物/目標物）
     */
    private void drawMapObjects(Canvas canvas, SimulationMap map) {
        for (MapObject obj : map.getObjects()) {
            float cx = toScreenX(obj.x);
            float cy = toScreenY(obj.y);
            float r = toScreenSize(obj.radius);

            switch (obj.type) {
                case OBSTACLE:
                    obstaclePaint.setColor(Color.rgb(220, 50, 50));
                    canvas.drawCircle(cx, cy, r, obstaclePaint);
                    // 十字標記
                    obstaclePaint.setColor(Color.WHITE);
                    obstaclePaint.setStrokeWidth(2f);
                    obstaclePaint.setStyle(Paint.Style.STROKE);
                    canvas.drawLine(cx - r * 0.5f, cy, cx + r * 0.5f, cy, obstaclePaint);
                    canvas.drawLine(cx, cy - r * 0.5f, cx, cy + r * 0.5f, obstaclePaint);
                    obstaclePaint.setStyle(Paint.Style.FILL);
                    break;

                case TARGET:
                    targetPaint.setColor(Color.rgb(50, 120, 220));
                    canvas.drawCircle(cx, cy, r, targetPaint);
                    break;

                case PLACE_POINT:
                    Paint placePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                    placePaint.setColor(Color.rgb(220, 200, 50));
                    placePaint.setStyle(Paint.Style.STROKE);
                    placePaint.setStrokeWidth(3f);
                    canvas.drawCircle(cx, cy, r, placePaint);
                    break;
            }
        }
    }

    /**
     * 繪製底座
     */
    private void drawBase(Canvas canvas, SimulationMap map) {
        float bx = toScreenX(map.getBaseCenterX());
        float by = toScreenY(map.getBaseCenterY());
        float br = toScreenSize(15f);

        basePaint.setColor(Color.rgb(100, 100, 100));
        canvas.drawCircle(bx, by, br, basePaint);

        // 底座內圈
        basePaint.setColor(Color.rgb(60, 60, 60));
        canvas.drawCircle(bx, by, br * 0.6f, basePaint);
    }

    /**
     * 繪製 Top N 手臂
     * 最佳全不透明 + 鮮明顏色，其餘半透明
     */
    private void drawArms(Canvas canvas, Individual[] topN) {
        // 從後往前繪製（最佳的最後繪製，在最上層）
        for (int i = topN.length - 1; i >= 0; i--) {
            Individual ind = topN[i];
            if (ind == null) continue;

            RobotArm arm = ind.getArm();
            float[][] positions = arm.getJointPositions();
            int jointCount = arm.getJointCount();

            // 顏色與透明度
            int alpha;
            int armColor;
            float strokeWidth;

            if (i == 0) {
                // 最佳個體：全不透明，亮綠色，粗線
                alpha = 255;
                armColor = Color.rgb(0, 255, 100);
                strokeWidth = 6f;
            } else if (i < 5) {
                // Top 5：較高透明度，漸變色
                alpha = 180;
                armColor = Color.rgb(0, 200, 200);
                strokeWidth = 4f;
            } else {
                // 其餘：半透明
                alpha = 60 + (int) (40f * (1f - (float) i / topN.length));
                armColor = Color.rgb(100, 150, 255);
                strokeWidth = 2f;
            }

            armPaint.setColor(Color.argb(alpha,
                    Color.red(armColor), Color.green(armColor), Color.blue(armColor)));
            armPaint.setStrokeWidth(strokeWidth);

            jointPaint.setColor(Color.argb(alpha, 255, 255, 255));

            // 繪製手臂線段
            for (int j = 0; j < jointCount; j++) {
                float x1 = toScreenX(positions[j][0]);
                float y1 = toScreenY(positions[j][1]);
                float x2 = toScreenX(positions[j + 1][0]);
                float y2 = toScreenY(positions[j + 1][1]);

                canvas.drawLine(x1, y1, x2, y2, armPaint);
            }

            // 繪製關節圓點
            for (int j = 0; j <= jointCount; j++) {
                float x = toScreenX(positions[j][0]);
                float y = toScreenY(positions[j][1]);
                float r = (j == 0) ? 8f : (j == jointCount ? 6f : 4f);
                canvas.drawCircle(x, y, r, jointPaint);
            }

            // 最佳個體：標記夾爪末端
            if (i == 0) {
                float ex = toScreenX(arm.getEndEffectorX());
                float ey = toScreenY(arm.getEndEffectorY());
                Paint gripPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                gripPaint.setColor(Color.YELLOW);
                gripPaint.setStyle(Paint.Style.STROKE);
                gripPaint.setStrokeWidth(2f);
                canvas.drawCircle(ex, ey, 10f, gripPaint);
            }
        }
    }

    /**
     * 繪製 HUD（代數、最佳適應度、存活數、任務進度、訓練進度條）
     */
    private void drawHUD(Canvas canvas, int generation, float bestFitness,
                         int aliveCount, int totalPopulation,
                         TaskCommand[] tasks, Individual[] topN) {
        float padding = 16f;
        float lineHeight = 36f;
        float hudX = padding;
        float hudY = padding;

        // HUD 背景
        float hudWidth = 380f;
        float hudHeight = lineHeight * 8 + padding * 2;
        canvas.drawRoundRect(hudX, hudY, hudX + hudWidth, hudY + hudHeight,
                12f, 12f, hudBgPaint);

        hudY += padding + lineHeight;

        // 代數
        hudPaint.setTextSize(28f);
        hudPaint.setColor(Color.WHITE);
        canvas.drawText(String.format("Generation: %d / %d", generation, GAConfig.MAX_GENERATIONS),
                hudX + padding, hudY, hudPaint);
        hudY += lineHeight;

        // 最佳適應度
        hudPaint.setColor(Color.rgb(0, 255, 100));
        canvas.drawText(String.format("Best Fitness: %.1f", bestFitness),
                hudX + padding, hudY, hudPaint);
        hudY += lineHeight;

        // 存活數
        hudPaint.setColor(Color.rgb(200, 200, 200));
        canvas.drawText(String.format("Alive: %d / %d", aliveCount, totalPopulation),
                hudX + padding, hudY, hudPaint);
        hudY += lineHeight;

        // 任務進度
        if (topN != null && topN.length > 0 && tasks != null) {
            Individual best = topN[0];
            hudPaint.setColor(Color.rgb(100, 200, 255));
            canvas.drawText(String.format("Task: %d / %d",
                            best.getCurrentTaskIndex(), best.getTotalTasks()),
                    hudX + padding, hudY, hudPaint);
            hudY += lineHeight;

            // 當前任務描述
            hudPaint.setTextSize(22f);
            hudPaint.setColor(Color.rgb(180, 180, 180));
            if (best.getCurrentTaskIndex() < tasks.length) {
                canvas.drawText("→ " + tasks[best.getCurrentTaskIndex()].getDescription(),
                        hudX + padding, hudY, hudPaint);
            } else {
                canvas.drawText("→ All tasks completed!", hudX + padding, hudY, hudPaint);
            }
            hudY += lineHeight;
        }

        // 訓練進度條
        hudY += 8f;
        float barX = hudX + padding;
        float barWidth = hudWidth - padding * 2;
        float barHeight = 16f;
        float progress = (float) generation / GAConfig.MAX_GENERATIONS;

        canvas.drawRoundRect(barX, hudY, barX + barWidth, hudY + barHeight,
                4f, 4f, progressBgPaint);
        canvas.drawRoundRect(barX, hudY, barX + barWidth * progress, hudY + barHeight,
                4f, 4f, progressFgPaint);

        hudPaint.setTextSize(20f);
        hudPaint.setColor(Color.WHITE);
        canvas.drawText(String.format("%.1f%%", progress * 100),
                barX + barWidth + 8f, hudY + barHeight - 2f, hudPaint);
    }
}
