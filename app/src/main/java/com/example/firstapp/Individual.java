package com.example.firstapp;

import java.util.List;
import java.util.Random;

/**
 * GA 個體
 * 持有：染色體（基因）、RobotArm 副本、任務進度、適應度累計器
 */
public class Individual implements Simulatable {

    private final float[][] genes;       // [CHROMOSOME_LENGTH][JOINT_COUNT] 各步各關節角度變化量
    private final RobotArm arm;          // 獨立的手臂副本
    private final TaskCommand[] tasks;   // 任務指令序列
    private final SimulationMap map;

    // 狀態
    private boolean alive;
    private int currentStep;
    private int currentTaskIndex;        // 當前任務指令索引
    private boolean holdingObject;       // 是否正在持有物件

    // 適應度累計器
    private float fitness;
    private int survivalSteps;
    private int greenZoneFrames;
    private int redZoneEntries;
    private boolean taskFullyCompleted;
    private boolean returnedHome;

    // 距離塑形獎勵
    private float cumulativeDistanceReward;  // 累積每步歸一化逆距離
    private float minDistanceToTarget;       // 對當前目標的最近距離（px）

    public Individual(float[][] genes, RobotArm templateArm,
                      TaskCommand[] tasks, SimulationMap map) {
        this.genes = genes;
        this.arm = templateArm.copy();
        this.arm.saveInitialAngles();
        this.tasks = tasks;
        this.map = map;
        this.alive = true;
        this.currentStep = 0;
        this.currentTaskIndex = 0;
        this.holdingObject = false;
        this.fitness = 0;
        this.survivalSteps = 0;
        this.greenZoneFrames = 0;
        this.redZoneEntries = 0;
        this.taskFullyCompleted = false;
        this.returnedHome = false;
        this.cumulativeDistanceReward = 0f;
        this.minDistanceToTarget = Float.MAX_VALUE;
    }

    @Override
    public void step() {
        if (!alive || currentStep >= GAConfig.MAX_STEPS || taskFullyCompleted) {
            alive = false;
            return;
        }

        // 1. 套用基因：基因循環（超出基因長度時取模）
        int geneIndex = currentStep % genes.length;
        arm.applyDeltaAngles(genes[geneIndex]);

        // 2. 碰撞偵測：手臂任何線段碰障礙物 = 死亡
        if (ArmCollisionDetector.checkCollision(arm, map.getObstacles())) {
            alive = false;
            return;
        }

        // 3. 邊界檢查
        if (ArmCollisionDetector.checkOutOfBounds(arm, map.getWidth(), map.getHeight())) {
            alive = false;
            return;
        }

        // 4. 區域偵測累計
        List<MapObject> allObjects = map.getObjects();
        for (MapObject obj : allObjects) {
            int zone = ArmCollisionDetector.getClosestZone(arm, obj);
            if (zone == ArmCollisionDetector.ZONE_GREEN) {
                greenZoneFrames++;
            } else if (zone == ArmCollisionDetector.ZONE_RED && obj.type == MapObject.ObjectType.OBSTACLE) {
                redZoneEntries++;
            }
        }

        // 5. 任務指令檢查
        checkTaskProgress();

        // 6. 距離塑形獎勵累積
        accumulateDistanceReward();

        survivalSteps++;
        currentStep++;
    }

    /**
     * 檢查當前任務指令是否完成，若完成則推進到下一個
     */
    private void checkTaskProgress() {
        if (currentTaskIndex >= tasks.length) return;

        TaskCommand cmd = tasks[currentTaskIndex];

        if (cmd.isCompleted(arm, map)) {
            // 處理夾取/放置狀態
            if (cmd.getType() == TaskCommand.Type.PICK) {
                holdingObject = true;
            } else if (cmd.getType() == TaskCommand.Type.PLACE) {
                holdingObject = false;
            } else if (cmd.getType() == TaskCommand.Type.RETURN_HOME) {
                returnedHome = true;
            }

            currentTaskIndex++;
            minDistanceToTarget = Float.MAX_VALUE; // 為下一個目標重新計算

            // 檢查是否全部完成
            if (currentTaskIndex >= tasks.length) {
                taskFullyCompleted = true;
            }
        }
    }

    /**
     * 計算當前步到目標的距離獎勵，累積到 cumulativeDistanceReward
     */
    private void accumulateDistanceReward() {
        if (currentTaskIndex >= tasks.length) return;
        TaskCommand cmd = tasks[currentTaskIndex];
        float targetX = cmd.getTargetX(arm, map);
        float targetY = cmd.getTargetY(arm, map);
        float dx = arm.getEndEffectorX() - targetX;
        float dy = arm.getEndEffectorY() - targetY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance < minDistanceToTarget) {
            minDistanceToTarget = distance;
        }

        // 歸一化逆距離：在目標處=1.0，在最遠處≈0.0
        float normalizedReward = 1.0f - Math.min(distance / GAConfig.REACHABLE_RADIUS, 1.0f);
        cumulativeDistanceReward += normalizedReward;
    }

    @Override
    public boolean isAlive() {
        return alive;
    }

    @Override
    public float getFitness() {
        return fitness;
    }

    @Override
    public void reset() {
        arm.reset();
        alive = true;
        currentStep = 0;
        currentTaskIndex = 0;
        holdingObject = false;
        fitness = 0;
        survivalSteps = 0;
        greenZoneFrames = 0;
        redZoneEntries = 0;
        taskFullyCompleted = false;
        returnedHome = false;
        cumulativeDistanceReward = 0f;
        minDistanceToTarget = Float.MAX_VALUE;
    }

    /**
     * 計算最終適應度（由 FitnessEvaluator 呼叫）
     */
    public void evaluate() {
        fitness = FitnessEvaluator.evaluate(this);
    }

    // ===== Getters =====

    public float[][] getGenes() {
        return genes;
    }

    public RobotArm getArm() {
        return arm;
    }

    public int getCurrentStep() {
        return currentStep;
    }

    public int getCurrentTaskIndex() {
        return currentTaskIndex;
    }

    public int getTotalTasks() {
        return tasks.length;
    }

    public float getTaskProgress() {
        return tasks.length > 0 ? (float) currentTaskIndex / tasks.length : 0f;
    }

    public int getSurvivalSteps() {
        return survivalSteps;
    }

    public int getGreenZoneFrames() {
        return greenZoneFrames;
    }

    public int getRedZoneEntries() {
        return redZoneEntries;
    }

    public boolean isTaskFullyCompleted() {
        return taskFullyCompleted;
    }

    public boolean hasReturnedHome() {
        return returnedHome;
    }

    public boolean isHoldingObject() {
        return holdingObject;
    }

    public float getCumulativeDistanceReward() {
        return cumulativeDistanceReward;
    }

    public float getMinDistanceToTarget() {
        return minDistanceToTarget;
    }

    /**
     * 建立隨機個體
     */
    public static Individual createRandom(Random random, RobotArm templateArm,
                                           TaskCommand[] tasks, SimulationMap map) {
        float[][] genes = new float[GAConfig.CHROMOSOME_LENGTH][GAConfig.JOINT_COUNT];
        JointDef[] defs = templateArm.getJointDefs();

        for (int step = 0; step < GAConfig.CHROMOSOME_LENGTH; step++) {
            for (int j = 0; j < GAConfig.JOINT_COUNT; j++) {
                genes[step][j] = (random.nextFloat() * 2f - 1f) * defs[j].maxDelta;
            }
        }

        return new Individual(genes, templateArm, tasks, map);
    }
}
