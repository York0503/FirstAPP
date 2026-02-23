package com.example.firstapp;

/**
 * 任務指令抽象類別
 * 子類別：PickCommand, PlaceCommand, MoveToCommand, ReturnHomeCommand
 */
public abstract class TaskCommand {

    public enum Type {
        MOVE_TO, PICK, PLACE, RETURN_HOME
    }

    protected final Type type;

    protected TaskCommand(Type type) {
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    /**
     * 判斷此指令是否已完成
     */
    public abstract boolean isCompleted(RobotArm arm, SimulationMap map);

    /**
     * 取得指令描述（用於 HUD 顯示）
     */
    public abstract String getDescription();

    /**
     * 取得此指令目標的 X 座標（用於距離塑形獎勵）
     */
    public abstract float getTargetX(RobotArm arm, SimulationMap map);

    /**
     * 取得此指令目標的 Y 座標（用於距離塑形獎勵）
     */
    public abstract float getTargetY(RobotArm arm, SimulationMap map);

    // ===== 具體指令子類別 =====

    /**
     * 移動到指定位置
     */
    public static class MoveToCommand extends TaskCommand {
        public final float targetX;
        public final float targetY;

        public MoveToCommand(float targetX, float targetY) {
            super(Type.MOVE_TO);
            this.targetX = targetX;
            this.targetY = targetY;
        }

        @Override
        public boolean isCompleted(RobotArm arm, SimulationMap map) {
            float dx = arm.getEndEffectorX() - targetX;
            float dy = arm.getEndEffectorY() - targetY;
            return (dx * dx + dy * dy) < GAConfig.MOVE_TO_THRESHOLD * GAConfig.MOVE_TO_THRESHOLD;
        }

        @Override
        public String getDescription() {
            return String.format("MOVE_TO(%.0f, %.0f)", targetX, targetY);
        }

        @Override
        public float getTargetX(RobotArm arm, SimulationMap map) { return targetX; }

        @Override
        public float getTargetY(RobotArm arm, SimulationMap map) { return targetY; }
    }

    /**
     * 夾取指定物件
     */
    public static class PickCommand extends TaskCommand {
        public final int objectId;

        public PickCommand(int objectId) {
            super(Type.PICK);
            this.objectId = objectId;
        }

        @Override
        public boolean isCompleted(RobotArm arm, SimulationMap map) {
            MapObject obj = map.getTargetById(objectId);
            if (obj == null) return false;
            float dx = arm.getEndEffectorX() - obj.x;
            float dy = arm.getEndEffectorY() - obj.y;
            return (dx * dx + dy * dy) < GAConfig.RED_ZONE_RADIUS * GAConfig.RED_ZONE_RADIUS;
        }

        @Override
        public String getDescription() {
            return String.format("PICK(obj_%d)", objectId);
        }

        @Override
        public float getTargetX(RobotArm arm, SimulationMap map) {
            MapObject obj = map.getTargetById(objectId);
            return obj != null ? obj.x : arm.getEndEffectorX();
        }

        @Override
        public float getTargetY(RobotArm arm, SimulationMap map) {
            MapObject obj = map.getTargetById(objectId);
            return obj != null ? obj.y : arm.getEndEffectorY();
        }
    }

    /**
     * 放置物件到指定位置
     */
    public static class PlaceCommand extends TaskCommand {
        public final float targetX;
        public final float targetY;

        public PlaceCommand(float targetX, float targetY) {
            super(Type.PLACE);
            this.targetX = targetX;
            this.targetY = targetY;
        }

        @Override
        public boolean isCompleted(RobotArm arm, SimulationMap map) {
            float dx = arm.getEndEffectorX() - targetX;
            float dy = arm.getEndEffectorY() - targetY;
            return (dx * dx + dy * dy) < GAConfig.MOVE_TO_THRESHOLD * GAConfig.MOVE_TO_THRESHOLD;
        }

        @Override
        public String getDescription() {
            return String.format("PLACE(%.0f, %.0f)", targetX, targetY);
        }

        @Override
        public float getTargetX(RobotArm arm, SimulationMap map) { return targetX; }

        @Override
        public float getTargetY(RobotArm arm, SimulationMap map) { return targetY; }
    }

    /**
     * 回到初始位置
     */
    public static class ReturnHomeCommand extends TaskCommand {

        public ReturnHomeCommand() {
            super(Type.RETURN_HOME);
        }

        @Override
        public boolean isCompleted(RobotArm arm, SimulationMap map) {
            return arm.isAtHome(GAConfig.RETURN_HOME_TOLERANCE);
        }

        @Override
        public String getDescription() {
            return "RETURN_HOME";
        }

        @Override
        public float getTargetX(RobotArm arm, SimulationMap map) {
            return arm.getInitialEndEffectorX();
        }

        @Override
        public float getTargetY(RobotArm arm, SimulationMap map) {
            return arm.getInitialEndEffectorY();
        }
    }
}
