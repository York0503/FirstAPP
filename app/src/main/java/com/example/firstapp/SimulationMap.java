package com.example.firstapp;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 模擬地圖
 * 隨機生成障礙物和目標物，確保不重疊且與底座保持安全距離
 */
public class SimulationMap {

    private final float width;
    private final float height;
    private final float baseCenterX;
    private final float baseCenterY;
    private final List<MapObject> objects;
    private final List<MapObject> obstacles;
    private final List<MapObject> targets;

    public SimulationMap(float width, float height) {
        this.width = width;
        this.height = height;
        this.baseCenterX = width / 2f;
        this.baseCenterY = height / 2f;
        this.objects = new ArrayList<>();
        this.obstacles = new ArrayList<>();
        this.targets = new ArrayList<>();
    }

    /**
     * 隨機生成地圖物件
     */
    public void generate(Random random) {
        objects.clear();
        obstacles.clear();
        targets.clear();

        int idCounter = 0;

        // 生成障礙物
        for (int i = 0; i < GAConfig.OBSTACLE_COUNT; i++) {
            MapObject obj = tryPlaceObject(random, idCounter++,
                    MapObject.ObjectType.OBSTACLE, GAConfig.OBSTACLE_RADIUS);
            if (obj != null) {
                objects.add(obj);
                obstacles.add(obj);
            }
        }

        // 生成目標物
        for (int i = 0; i < GAConfig.TARGET_COUNT; i++) {
            MapObject obj = tryPlaceObject(random, idCounter++,
                    MapObject.ObjectType.TARGET, GAConfig.TARGET_RADIUS);
            if (obj != null) {
                objects.add(obj);
                targets.add(obj);
            }
        }
    }

    /**
     * 嘗試放置物件，確保不與已有物件重疊、不在底座安全範圍內
     * 最多嘗試 100 次
     */
    private MapObject tryPlaceObject(Random random, int id,
                                      MapObject.ObjectType type, float radius) {
        float margin = radius + 10f;

        for (int attempt = 0; attempt < 100; attempt++) {
            float x = margin + random.nextFloat() * (width - 2 * margin);
            float y = margin + random.nextFloat() * (height - 2 * margin);

            // 檢查與底座的安全距離（太近）
            float dx = x - baseCenterX;
            float dy = y - baseCenterY;
            float distSq = dx * dx + dy * dy;
            if (distSq < GAConfig.BASE_SAFE_DISTANCE * GAConfig.BASE_SAFE_DISTANCE) {
                continue;
            }

            // 檢查是否超出手臂可達範圍（太遠）
            if (distSq > GAConfig.REACHABLE_RADIUS * GAConfig.REACHABLE_RADIUS) {
                continue;
            }

            // 檢查與已有物件的最小距離
            boolean tooClose = false;
            for (MapObject existing : objects) {
                float edx = x - existing.x;
                float edy = y - existing.y;
                if (edx * edx + edy * edy < GAConfig.OBJECT_MIN_DISTANCE * GAConfig.OBJECT_MIN_DISTANCE) {
                    tooClose = true;
                    break;
                }
            }

            if (!tooClose) {
                return new MapObject(id, type, x, y, radius);
            }
        }

        return null; // 放置失敗
    }

    // ===== Getters =====

    public List<MapObject> getObjects() {
        return objects;
    }

    public List<MapObject> getObstacles() {
        return obstacles;
    }

    public List<MapObject> getTargets() {
        return targets;
    }

    /**
     * 透過 ID 取得目標物
     */
    public MapObject getTargetById(int id) {
        for (MapObject obj : objects) {
            if (obj.id == id) {
                return obj;
            }
        }
        return null;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public float getBaseCenterX() {
        return baseCenterX;
    }

    public float getBaseCenterY() {
        return baseCenterY;
    }
}
