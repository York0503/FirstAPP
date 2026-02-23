package com.example.firstapp;

/**
 * 關節定義資料類別
 * 描述機械手臂的單個關節屬性
 */
public class JointDef {

    public final String name;        // 關節名稱
    public final float minAngle;     // 最小角度 (degrees)
    public final float maxAngle;     // 最大角度 (degrees)
    public final float linkLength;   // 連桿長度 (px)
    public final boolean isXY;       // true = XY 水平旋轉, false = XZ 垂直旋轉
    public final float maxDelta;     // 每步最大角度變化量 (degrees)

    public JointDef(String name, float minAngle, float maxAngle,
                    float linkLength, boolean isXY, float maxDelta) {
        this.name = name;
        this.minAngle = minAngle;
        this.maxAngle = maxAngle;
        this.linkLength = linkLength;
        this.isXY = isXY;
        this.maxDelta = maxDelta;
    }

    /**
     * 從 GAConfig 建立所有 6 個關節定義
     */
    public static JointDef[] createDefaults() {
        JointDef[] joints = new JointDef[GAConfig.JOINT_COUNT];
        for (int i = 0; i < GAConfig.JOINT_COUNT; i++) {
            joints[i] = new JointDef(
                    GAConfig.JOINT_NAMES[i],
                    GAConfig.JOINT_MIN_ANGLES[i],
                    GAConfig.JOINT_MAX_ANGLES[i],
                    GAConfig.LINK_LENGTHS[i],
                    GAConfig.JOINT_IS_XY[i],
                    GAConfig.MAX_DELTA_ANGLES[i]
            );
        }
        return joints;
    }

    /**
     * 將角度限制在關節範圍內
     */
    public float clampAngle(float angle) {
        return Math.max(minAngle, Math.min(maxAngle, angle));
    }
}
