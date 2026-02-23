package com.example.firstapp;

/**
 * 地圖物件資料類別
 * 障礙物(OBSTACLE)、目標物(TARGET)、放置點(PLACE_POINT)
 */
public class MapObject {

    public enum ObjectType {
        OBSTACLE,     // 障礙物（紅色）— 碰到 = 死亡
        TARGET,       // 目標物（藍色）— 夾爪進入紅區 = 成功夾取
        PLACE_POINT   // 放置點（黃色）— 放下物件的目的地
    }

    public final int id;
    public final ObjectType type;
    public float x;
    public float y;
    public final float radius;

    // 區域偵測半徑（同心圓）
    public final float redZoneRadius;
    public final float yellowZoneRadius;
    public final float greenZoneRadius;

    public MapObject(int id, ObjectType type, float x, float y, float radius) {
        this.id = id;
        this.type = type;
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.redZoneRadius = GAConfig.RED_ZONE_RADIUS;
        this.yellowZoneRadius = GAConfig.YELLOW_ZONE_RADIUS;
        this.greenZoneRadius = GAConfig.GREEN_ZONE_RADIUS;
    }

    /**
     * 計算到指定點的距離平方
     */
    public float distanceSquaredTo(float px, float py) {
        float dx = px - x;
        float dy = py - y;
        return dx * dx + dy * dy;
    }

    /**
     * 計算到指定點的距離
     */
    public float distanceTo(float px, float py) {
        return (float) Math.sqrt(distanceSquaredTo(px, py));
    }
}
