package com.example.firstapp;

import java.util.List;

/**
 * 手臂碰撞偵測
 * 線段-圓碰撞偵測，套用到手臂的 6 段線段 × 所有障礙物
 */
public class ArmCollisionDetector {

    /**
     * 區域常數
     */
    public static final int ZONE_NONE = 0;
    public static final int ZONE_GREEN = 1;
    public static final int ZONE_YELLOW = 2;
    public static final int ZONE_RED = 3;

    /**
     * 檢查手臂是否與任何障礙物碰撞
     * @return true = 碰撞（死亡）
     */
    public static boolean checkCollision(RobotArm arm, List<MapObject> obstacles) {
        float[][] positions = arm.getJointPositions();
        int segmentCount = arm.getJointCount();

        for (MapObject obstacle : obstacles) {
            for (int i = 0; i < segmentCount; i++) {
                if (segmentIntersectsCircle(
                        positions[i][0], positions[i][1],
                        positions[i + 1][0], positions[i + 1][1],
                        obstacle.x, obstacle.y, obstacle.radius)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 檢查手臂是否超出地圖邊界
     */
    public static boolean checkOutOfBounds(RobotArm arm, float mapWidth, float mapHeight) {
        float[][] positions = arm.getJointPositions();
        for (int i = 0; i <= arm.getJointCount(); i++) {
            float x = positions[i][0];
            float y = positions[i][1];
            if (x < 0 || x > mapWidth || y < 0 || y > mapHeight) {
                return true;
            }
        }
        return false;
    }

    /**
     * 取得整條手臂對某物件的最近區域
     * 計算所有線段到物件中心的最短距離，判定落入哪個區域
     * @return ZONE_NONE, ZONE_GREEN, ZONE_YELLOW, ZONE_RED
     */
    public static int getClosestZone(RobotArm arm, MapObject object) {
        float minDistSq = Float.MAX_VALUE;
        float[][] positions = arm.getJointPositions();
        int segmentCount = arm.getJointCount();

        for (int i = 0; i < segmentCount; i++) {
            float distSq = segmentToPointDistanceSq(
                    positions[i][0], positions[i][1],
                    positions[i + 1][0], positions[i + 1][1],
                    object.x, object.y);
            if (distSq < minDistSq) {
                minDistSq = distSq;
            }
        }

        float dist = (float) Math.sqrt(minDistSq);

        if (dist < object.redZoneRadius) return ZONE_RED;
        if (dist < object.yellowZoneRadius) return ZONE_YELLOW;
        if (dist < object.greenZoneRadius) return ZONE_GREEN;
        return ZONE_NONE;
    }

    /**
     * 線段-圓碰撞偵測
     *
     * 原理：找到線段 AB 上離圓心 C 最近的點，
     *       如果該點到圓心的距離 < 半徑，則碰撞
     *
     * @param ax, ay 線段起點
     * @param bx, by 線段終點
     * @param cx, cy 圓心
     * @param r 半徑
     * @return true = 碰撞
     */
    public static boolean segmentIntersectsCircle(
            float ax, float ay, float bx, float by,
            float cx, float cy, float r) {
        return segmentToPointDistanceSq(ax, ay, bx, by, cx, cy) < r * r;
    }

    /**
     * 線段到點的最短距離平方
     */
    public static float segmentToPointDistanceSq(
            float ax, float ay, float bx, float by,
            float px, float py) {
        float abx = bx - ax;
        float aby = by - ay;
        float apx = px - ax;
        float apy = py - ay;

        float dot = apx * abx + apy * aby;
        float lenSq = abx * abx + aby * aby;

        // 避免除以零（線段長度為 0 的退化情況）
        if (lenSq < 1e-10f) {
            return apx * apx + apy * apy;
        }

        float t = dot / lenSq;
        t = Math.max(0f, Math.min(1f, t));

        float closestX = ax + t * abx;
        float closestY = ay + t * aby;

        float dx = px - closestX;
        float dy = py - closestY;
        return dx * dx + dy * dy;
    }
}
