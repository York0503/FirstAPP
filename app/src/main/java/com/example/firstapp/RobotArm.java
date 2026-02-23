package com.example.firstapp;

/**
 * 6 軸機械手臂模型
 *
 * 負責：
 * - 儲存各關節角度
 * - 正運動學 (FK) 計算 → 2D 俯視投影
 * - 提供每個關節端點座標（用於碰撞偵測和繪製）
 */
public class RobotArm {

    private final JointDef[] jointDefs;
    private final float[] angles;          // 各關節當前角度 (degrees)
    private final float[] initialAngles;   // 初始角度（用於 RETURN_HOME 判定）
    private float initialEndEffectorX;     // 初始末端座標（用於 RETURN_HOME 距離獎勵）
    private float initialEndEffectorY;

    // FK 計算結果：各關節端點的 2D 投影座標
    // jointPositions[i] = {x, y}，i=0 是底座，i=6 是夾爪末端
    private final float[][] jointPositions;

    // 底座位置（地圖中央）
    private float baseX;
    private float baseY;

    public RobotArm(JointDef[] jointDefs, float baseX, float baseY) {
        this.jointDefs = jointDefs;
        this.angles = new float[jointDefs.length];
        this.initialAngles = new float[jointDefs.length];
        this.jointPositions = new float[jointDefs.length + 1][2]; // +1 for end effector
        this.baseX = baseX;
        this.baseY = baseY;
        computeFK();
    }

    /**
     * 套用角度變化量（一步的基因）
     * @param deltaAngles 各關節的角度變化量 (degrees)
     */
    public void applyDeltaAngles(float[] deltaAngles) {
        for (int i = 0; i < jointDefs.length; i++) {
            angles[i] += deltaAngles[i];
            angles[i] = jointDefs[i].clampAngle(angles[i]);
        }
        computeFK();
    }

    /**
     * 正運動學：計算所有關節端點的 2D 俯視投影座標
     *
     * XZ 垂直軸的關節改變手臂仰角 → 俯視圖中體現為「縮短」（cos 投影）
     * XY 水平軸的關節直接改變俯視圖中的方向
     */
    public void computeFK() {
        float cumulativeAngle = 0f;    // XY 平面累計方向角 (radians)
        float cumulativeElevation = 0f; // XZ 平面累計仰角 (radians)

        // 底座位置
        jointPositions[0][0] = baseX;
        jointPositions[0][1] = baseY;

        for (int i = 0; i < jointDefs.length; i++) {
            float angleRad = (float) Math.toRadians(angles[i]);

            if (jointDefs[i].isXY) {
                cumulativeAngle += angleRad;
            } else {
                cumulativeElevation += angleRad;
            }

            float projectedLength = jointDefs[i].linkLength * (float) Math.cos(cumulativeElevation);
            jointPositions[i + 1][0] = jointPositions[i][0] + projectedLength * (float) Math.cos(cumulativeAngle);
            jointPositions[i + 1][1] = jointPositions[i][1] + projectedLength * (float) Math.sin(cumulativeAngle);
        }
    }

    /**
     * 取得夾爪末端位置
     */
    public float getEndEffectorX() {
        return jointPositions[jointDefs.length][0];
    }

    public float getEndEffectorY() {
        return jointPositions[jointDefs.length][1];
    }

    /**
     * 取得指定關節端點位置
     * @param index 0=底座, 1~6=各關節端點
     */
    public float getJointX(int index) {
        return jointPositions[index][0];
    }

    public float getJointY(int index) {
        return jointPositions[index][1];
    }

    /**
     * 取得所有關節端點（用於繪製和碰撞偵測）
     * @return [jointCount+1][2] 陣列
     */
    public float[][] getJointPositions() {
        return jointPositions;
    }

    /**
     * 取得關節數量
     */
    public int getJointCount() {
        return jointDefs.length;
    }

    /**
     * 取得各關節當前角度
     */
    public float[] getAngles() {
        return angles;
    }

    /**
     * 取得關節定義
     */
    public JointDef[] getJointDefs() {
        return jointDefs;
    }

    /**
     * 設定初始角度（記錄當前角度為初始值）
     */
    public void saveInitialAngles() {
        System.arraycopy(angles, 0, initialAngles, 0, angles.length);
        initialEndEffectorX = getEndEffectorX();
        initialEndEffectorY = getEndEffectorY();
    }

    /**
     * 判斷是否已回到初始位置（所有關節角度在容差範圍內）
     */
    public boolean isAtHome(float tolerance) {
        for (int i = 0; i < angles.length; i++) {
            if (Math.abs(angles[i] - initialAngles[i]) > tolerance) {
                return false;
            }
        }
        return true;
    }

    /**
     * 重置到初始角度
     */
    public void reset() {
        System.arraycopy(initialAngles, 0, angles, 0, angles.length);
        computeFK();
    }

    /**
     * 設定所有關節角度
     */
    public void setAngles(float[] newAngles) {
        System.arraycopy(newAngles, 0, angles, 0, Math.min(newAngles.length, angles.length));
        computeFK();
    }

    /**
     * 深拷貝（用於 GA 個體各自持有獨立手臂）
     */
    public RobotArm copy() {
        RobotArm copy = new RobotArm(jointDefs, baseX, baseY);
        System.arraycopy(this.angles, 0, copy.angles, 0, angles.length);
        System.arraycopy(this.initialAngles, 0, copy.initialAngles, 0, initialAngles.length);
        copy.initialEndEffectorX = this.initialEndEffectorX;
        copy.initialEndEffectorY = this.initialEndEffectorY;
        copy.computeFK();
        return copy;
    }

    public float getInitialEndEffectorX() {
        return initialEndEffectorX;
    }

    public float getInitialEndEffectorY() {
        return initialEndEffectorY;
    }

    public float getBaseX() {
        return baseX;
    }

    public float getBaseY() {
        return baseY;
    }
}
