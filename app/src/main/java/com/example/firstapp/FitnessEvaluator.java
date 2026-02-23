package com.example.firstapp;

/**
 * 多目標加權適應度評估
 */
public class FitnessEvaluator {

    /**
     * 計算個體的適應度
     *
     * fitness = survivalTime × W1
     *         + taskProgress × W2
     *         + greenZoneFrames × W3
     *         - redZoneEntries × W4
     *         + taskFullyCompleted × W5
     *         + returnedHome × W6
     *         - totalStepsUsed × W7
     */
    public static float evaluate(Individual individual) {
        float fitness = 0f;

        // 存活時間獎勵
        fitness += individual.getSurvivalSteps() * GAConfig.W_SURVIVAL;

        // 任務進度獎勵
        fitness += individual.getTaskProgress() * GAConfig.W_TASK_PROGRESS;

        // 綠區停留獎勵
        fitness += individual.getGreenZoneFrames() * GAConfig.W_GREEN_ZONE;

        // 紅區進入懲罰
        fitness -= individual.getRedZoneEntries() * GAConfig.W_RED_ZONE_PENALTY;

        // 全部任務完成大獎勵
        if (individual.isTaskFullyCompleted()) {
            fitness += GAConfig.W_TASK_COMPLETE;
        }

        // 回到初始位置獎勵
        if (individual.hasReturnedHome()) {
            fitness += GAConfig.W_RETURN_HOME;
        }

        // 累積距離塑形獎勵
        fitness += individual.getCumulativeDistanceReward() * GAConfig.W_DISTANCE_SHAPING;

        // 最近接近目標獎勵
        float minDist = individual.getMinDistanceToTarget();
        if (minDist < Float.MAX_VALUE) {
            float normalizedCloseness = 1.0f - Math.min(minDist / GAConfig.REACHABLE_RADIUS, 1.0f);
            fitness += normalizedCloseness * GAConfig.W_MIN_DISTANCE_BONUS;
        }

        // 效率懲罰（鼓勵用更少步完成）
        fitness -= individual.getCurrentStep() * GAConfig.W_EFFICIENCY;

        return Math.max(0f, fitness); // 適應度不低於 0
    }
}
