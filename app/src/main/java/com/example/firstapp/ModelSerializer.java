package com.example.firstapp;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 模型持久化
 * 將訓練結果存檔/讀檔（JSON 格式存到 Internal Storage）
 */
public class ModelSerializer {

    private final File modelDir;

    public ModelSerializer(Context context) {
        modelDir = new File(context.getFilesDir(), GAConfig.MODEL_DIR);
        if (!modelDir.exists()) {
            modelDir.mkdirs();
        }
    }

    /**
     * 儲存訓練結果
     * @return 儲存的檔名
     */
    public String save(SimulationManager manager) throws JSONException, IOException {
        SimulationEngine engine = manager.getEngine();
        GeneticAlgorithm ga = engine.getGA();

        JSONObject root = new JSONObject();
        root.put("version", 1);
        root.put("timestamp", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(new Date()));
        root.put("generation", engine.getCurrentGeneration());
        root.put("bestFitness", engine.getCurrentBestFitness());

        // Config
        JSONObject config = new JSONObject();
        config.put("populationSize", GAConfig.POPULATION_SIZE);
        config.put("chromosomeLength", GAConfig.CHROMOSOME_LENGTH);

        JSONArray jointDefs = new JSONArray();
        for (int i = 0; i < GAConfig.JOINT_COUNT; i++) {
            JSONObject jd = new JSONObject();
            jd.put("name", GAConfig.JOINT_NAMES[i]);
            jd.put("minAngle", GAConfig.JOINT_MIN_ANGLES[i]);
            jd.put("maxAngle", GAConfig.JOINT_MAX_ANGLES[i]);
            jd.put("linkLength", GAConfig.LINK_LENGTHS[i]);
            jd.put("isXY", GAConfig.JOINT_IS_XY[i]);
            jd.put("maxDelta", GAConfig.MAX_DELTA_ANGLES[i]);
            jointDefs.put(jd);
        }
        config.put("jointDefs", jointDefs);
        root.put("config", config);

        // Top N 染色體
        Individual[] topN = engine.getTopNSnapshot();
        if (topN != null && topN.length > 0) {
            // 最佳染色體
            root.put("bestChromosome", genesToJSON(topN[0].getGenes()));

            // Top N
            JSONArray topNArray = new JSONArray();
            for (Individual ind : topN) {
                if (ind == null) continue;
                JSONObject entry = new JSONObject();
                entry.put("fitness", ind.getFitness());
                entry.put("genes", genesToJSON(ind.getGenes()));
                topNArray.put(entry);
            }
            root.put("topN", topNArray);
        }

        // 任務模板
        TaskCommand[] tasks = manager.getTasks();
        if (tasks != null) {
            JSONObject taskTemplate = new JSONObject();
            JSONArray commands = new JSONArray();
            for (TaskCommand cmd : tasks) {
                commands.put(cmd.getDescription());
            }
            taskTemplate.put("commands", commands);
            root.put("taskTemplate", taskTemplate);
        }

        // 寫入檔案
        String filename = GAConfig.MODEL_PREFIX
                + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date())
                + ".json";
        File file = new File(modelDir, filename);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(root.toString(2).getBytes(StandardCharsets.UTF_8));
        }

        return filename;
    }

    /**
     * 讀取模型檔案
     * @return JSONObject 包含所有模型資料
     */
    public JSONObject load(String filename) throws JSONException, IOException {
        File file = new File(modelDir, filename);
        byte[] bytes;
        try (FileInputStream fis = new FileInputStream(file)) {
            bytes = new byte[(int) file.length()];
            fis.read(bytes);
        }
        return new JSONObject(new String(bytes, StandardCharsets.UTF_8));
    }

    /**
     * 從 JSON 載入最佳染色體基因
     * @return float[steps][joints] 基因陣列
     */
    public float[][] loadBestGenes(String filename) throws JSONException, IOException {
        JSONObject root = load(filename);
        return genesFromJSON(root.getJSONArray("bestChromosome"));
    }

    /**
     * 列出所有已儲存的模型檔案
     */
    public String[] listModels() {
        String[] files = modelDir.list((dir, name) -> name.startsWith(GAConfig.MODEL_PREFIX) && name.endsWith(".json"));
        return files != null ? files : new String[0];
    }

    // ===== JSON 工具方法 =====

    private JSONArray genesToJSON(float[][] genes) throws JSONException {
        JSONArray stepsArray = new JSONArray();
        for (float[] step : genes) {
            JSONArray jointArray = new JSONArray();
            for (float val : step) {
                jointArray.put(val);
            }
            stepsArray.put(jointArray);
        }
        return stepsArray;
    }

    private float[][] genesFromJSON(JSONArray stepsArray) throws JSONException {
        float[][] genes = new float[stepsArray.length()][];
        for (int i = 0; i < stepsArray.length(); i++) {
            JSONArray jointArray = stepsArray.getJSONArray(i);
            genes[i] = new float[jointArray.length()];
            for (int j = 0; j < jointArray.length(); j++) {
                genes[i][j] = (float) jointArray.getDouble(j);
            }
        }
        return genes;
    }
}
