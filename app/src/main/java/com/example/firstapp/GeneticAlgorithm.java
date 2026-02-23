package com.example.firstapp;

import android.util.Log;

import java.util.Arrays;
import java.util.Random;

/**
 * 基因演算法核心
 * 錦標賽選擇、單點交叉、高斯突變、菁英保留
 */
public class GeneticAlgorithm {

    private static final String TAG = "GeneticAlgorithm";

    private final Random random;
    private final RobotArm templateArm;
    private final TaskCommand[] tasks;
    private final SimulationMap map;

    private Individual[] population;
    private int generation;
    private float lastDiversity;
    private float lastEffectiveMutationRate;

    public GeneticAlgorithm(RobotArm templateArm, TaskCommand[] tasks,
                             SimulationMap map) {
        this.random = new Random();
        this.templateArm = templateArm;
        this.tasks = tasks;
        this.map = map;
        this.generation = 0;
    }

    /**
     * 初始化族群（隨機產生）
     */
    public void initPopulation() {
        population = new Individual[GAConfig.POPULATION_SIZE];
        for (int i = 0; i < GAConfig.POPULATION_SIZE; i++) {
            population[i] = Individual.createRandom(random, templateArm, tasks, map);
        }
        generation = 0;
    }

    /**
     * 模擬一整代：所有個體跑完所有步驟
     * @param snapshotCallback 每 N 步回呼更新 Top N 快照（可為 null）
     */
    public void simulateGeneration(SnapshotCallback snapshotCallback) {
        // 重置所有個體
        for (Individual ind : population) {
            ind.reset();
        }

        // 模擬每一步（使用 MAX_STEPS 安全上限，支援提前結束）
        for (int step = 0; step < GAConfig.MAX_STEPS; step++) {
            boolean anyAlive = false;
            for (Individual ind : population) {
                if (ind.isAlive()) {
                    ind.step();
                    anyAlive = true;
                }
            }

            // 全部死亡/完成 → 提前結束
            if (!anyAlive) break;

            // 定期更新快照
            if (snapshotCallback != null && step % GAConfig.SNAPSHOT_UPDATE_INTERVAL == 0) {
                snapshotCallback.onSnapshotUpdate(getTopN(GAConfig.RENDER_TOP_N), step);
            }
        }

        // 評估所有個體適應度
        for (Individual ind : population) {
            ind.evaluate();
        }
    }

    /**
     * 演化：產生下一代族群
     */
    public void evolve() {
        // 按適應度排序（降序）
        Arrays.sort(population, (a, b) -> Float.compare(b.getFitness(), a.getFitness()));

        // 計算自適應突變率
        float effectiveMutationRate = computeEffectiveMutationRate();

        Individual[] newPopulation = new Individual[GAConfig.POPULATION_SIZE];

        // 菁英保留：直接複製 Top N
        for (int i = 0; i < GAConfig.ELITE_COUNT; i++) {
            newPopulation[i] = cloneIndividual(population[i]);
        }

        // 隨機移民：注入全新隨機個體
        int immigrantCount = (int) (GAConfig.POPULATION_SIZE * GAConfig.IMMIGRANT_RATE);
        int immigrantStart = GAConfig.ELITE_COUNT;
        int immigrantEnd = immigrantStart + immigrantCount;
        for (int i = immigrantStart; i < immigrantEnd; i++) {
            newPopulation[i] = Individual.createRandom(random, templateArm, tasks, map);
        }

        // 交叉 + 突變產生其餘個體
        for (int i = immigrantEnd; i < GAConfig.POPULATION_SIZE; i++) {
            Individual parent1 = tournamentSelect();
            Individual parent2 = tournamentSelect();

            float[][] childGenes;
            if (random.nextFloat() < GAConfig.CROSSOVER_RATE) {
                childGenes = crossover(parent1.getGenes(), parent2.getGenes());
            } else {
                childGenes = copyGenes(parent1.getGenes());
            }

            mutate(childGenes, effectiveMutationRate);
            newPopulation[i] = new Individual(childGenes, templateArm, tasks, map);
        }

        population = newPopulation;
        generation++;

        Log.d(TAG, String.format("Gen %d | diversity=%.4f | mutRate=%.4f | immigrants=%d",
                generation, lastDiversity, lastEffectiveMutationRate, immigrantCount));
    }

    /**
     * 錦標賽選擇
     */
    private Individual tournamentSelect() {
        Individual best = null;
        for (int i = 0; i < GAConfig.TOURNAMENT_SIZE; i++) {
            Individual candidate = population[random.nextInt(population.length)];
            if (best == null || candidate.getFitness() > best.getFitness()) {
                best = candidate;
            }
        }
        return best;
    }

    /**
     * 單點交叉
     */
    private float[][] crossover(float[][] parent1, float[][] parent2) {
        int crossPoint = random.nextInt(GAConfig.CHROMOSOME_LENGTH);
        float[][] child = new float[GAConfig.CHROMOSOME_LENGTH][GAConfig.JOINT_COUNT];

        for (int step = 0; step < GAConfig.CHROMOSOME_LENGTH; step++) {
            if (step < crossPoint) {
                System.arraycopy(parent1[step], 0, child[step], 0, GAConfig.JOINT_COUNT);
            } else {
                System.arraycopy(parent2[step], 0, child[step], 0, GAConfig.JOINT_COUNT);
            }
        }

        return child;
    }

    /**
     * 高斯突變（自適應突變率）
     */
    private void mutate(float[][] genes, float mutationRate) {
        JointDef[] defs = templateArm.getJointDefs();

        for (int step = 0; step < genes.length; step++) {
            for (int j = 0; j < GAConfig.JOINT_COUNT; j++) {
                if (random.nextFloat() < mutationRate) {
                    // 高斯突變：在當前值附近加上隨機偏移
                    float mutation = (float) (random.nextGaussian() * defs[j].maxDelta * 0.3);
                    genes[step][j] += mutation;
                    // 限制在最大 delta 範圍內
                    genes[step][j] = Math.max(-defs[j].maxDelta, Math.min(defs[j].maxDelta, genes[step][j]));
                }
            }
        }
    }

    /**
     * 複製基因
     */
    private float[][] copyGenes(float[][] source) {
        float[][] copy = new float[source.length][GAConfig.JOINT_COUNT];
        for (int i = 0; i < source.length; i++) {
            System.arraycopy(source[i], 0, copy[i], 0, GAConfig.JOINT_COUNT);
        }
        return copy;
    }

    /**
     * 複製個體（菁英保留用）
     */
    private Individual cloneIndividual(Individual original) {
        float[][] genesCopy = copyGenes(original.getGenes());
        return new Individual(genesCopy, templateArm, tasks, map);
    }

    /**
     * 計算族群多樣性並回傳自適應突變率
     * 族群趨同 → diversity→0 → 突變率升高（最高 MUTATION_RATE × MAX_MUTATION_MULTIPLIER）
     * 族群多樣 → diversity→1 → 突變率維持基礎值
     */
    private float computeEffectiveMutationRate() {
        // 取前 100 名個體的 fitness 計算多樣性
        int sampleSize = Math.min(100, population.length);
        float sum = 0f;
        for (int i = 0; i < sampleSize; i++) {
            sum += population[i].getFitness();
        }
        float meanFitness = sum / sampleSize;

        float sumSqDiff = 0f;
        for (int i = 0; i < sampleSize; i++) {
            float diff = population[i].getFitness() - meanFitness;
            sumSqDiff += diff * diff;
        }
        float stdDev = (float) Math.sqrt(sumSqDiff / sampleSize);

        // diversity ∈ [0, 1]：標準差相對於平均值的比例
        float diversity = Math.max(0f, Math.min(1f, stdDev / (Math.abs(meanFitness) + 1e-6f)));

        // 族群趨同(diversity→0) → 倍數→MAX，族群多樣(diversity→1) → 倍數→1
        float multiplier = 1f + (GAConfig.MAX_MUTATION_MULTIPLIER - 1f) * (1f - diversity);
        float effectiveRate = GAConfig.MUTATION_RATE * multiplier;

        lastDiversity = diversity;
        lastEffectiveMutationRate = effectiveRate;

        return effectiveRate;
    }

    /**
     * 取得 Top N 個體（按適應度排序）
     */
    public Individual[] getTopN(int n) {
        Individual[] sorted = Arrays.copyOf(population, population.length);
        Arrays.sort(sorted, (a, b) -> Float.compare(b.getFitness(), a.getFitness()));
        return Arrays.copyOf(sorted, Math.min(n, sorted.length));
    }

    /**
     * 取得當前最佳適應度
     */
    public float getBestFitness() {
        float best = Float.NEGATIVE_INFINITY;
        for (Individual ind : population) {
            if (ind.getFitness() > best) {
                best = ind.getFitness();
            }
        }
        return best;
    }

    /**
     * 取得存活個體數量
     */
    public int getAliveCount() {
        int count = 0;
        for (Individual ind : population) {
            if (ind.isAlive()) count++;
        }
        return count;
    }

    public int getGeneration() {
        return generation;
    }

    public Individual[] getPopulation() {
        return population;
    }

    /**
     * 快照回呼介面
     */
    public interface SnapshotCallback {
        void onSnapshotUpdate(Individual[] topN, int currentStep);
    }
}
