package com.example.firstapp;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 隨機任務生成器
 * 根據地圖上的目標物件生成合法的任務指令序列
 */
public class TaskGenerator {

    private final Random random;

    public TaskGenerator() {
        this.random = new Random();
    }

    public TaskGenerator(long seed) {
        this.random = new Random(seed);
    }

    /**
     * 根據地圖產生任務序列
     * @param map 地圖（含目標物件）
     * @param commandCount 指令數量（不含最後的 RETURN_HOME）
     * @return 任務指令序列
     */
    public TaskCommand[] generate(SimulationMap map, int commandCount) {
        List<TaskCommand> commands = new ArrayList<>();
        List<MapObject> targets = map.getTargets();

        if (targets.isEmpty()) {
            // 沒有目標物，只生成 MOVE_TO + RETURN_HOME
            float[] xy = randomInMapXY();
            commands.add(new TaskCommand.MoveToCommand(xy[0], xy[1]));
            commands.add(new TaskCommand.ReturnHomeCommand());
            return commands.toArray(new TaskCommand[0]);
        }

        // 生成一個共用放置點
        float[] placeXY = randomInMapXY();

        // 依序為每個目標生成 PICK → PLACE(共用放置點) 配對
        for (int i = 0; i < targets.size(); i++) {
            MapObject target = targets.get(i);
            commands.add(new TaskCommand.PickCommand(target.id));
            commands.add(new TaskCommand.PlaceCommand(placeXY[0], placeXY[1]));
        }

        // 最後加 RETURN_HOME
        commands.add(new TaskCommand.ReturnHomeCommand());

        return commands.toArray(new TaskCommand[0]);
    }

    /**
     * 生成預設任務
     */
    public TaskCommand[] generateDefault(SimulationMap map) {
        return generate(map, GAConfig.DEFAULT_TASK_COMMANDS);
    }

    /**
     * 在手臂可達範圍內生成隨機座標（極座標法）
     * 確保目標在可達圓形範圍內且避開底座
     */
    private float[] randomInMapXY() {
        float centerX = GAConfig.MAP_WIDTH / 2f;
        float centerY = GAConfig.MAP_HEIGHT / 2f;
        float minR = GAConfig.BASE_SAFE_DISTANCE + 50f;
        float maxR = GAConfig.REACHABLE_RADIUS;

        for (int i = 0; i < 100; i++) {
            float r = minR + random.nextFloat() * (maxR - minR);
            float theta = (float)(random.nextFloat() * 2 * Math.PI);
            float x = centerX + r * (float) Math.cos(theta);
            float y = centerY + r * (float) Math.sin(theta);

            // 確保在地圖邊界內
            if (x > 0 && x < GAConfig.MAP_WIDTH && y > 0 && y < GAConfig.MAP_HEIGHT) {
                return new float[]{x, y};
            }
        }
        // fallback：保守位置
        return new float[]{centerX + minR, centerY};
    }
}
