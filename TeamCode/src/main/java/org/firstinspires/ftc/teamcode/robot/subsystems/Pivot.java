package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.robot.RobotConstants;

import java.util.ArrayList;

public class Pivot extends Feature {
    public enum STATE {
        UP(RobotConstants.intake.pivot.LEFT_UP, RobotConstants.intake.pivot.RIGHT_UP),
        DOWN(RobotConstants.intake.pivot.LEFT_DOWN, RobotConstants.intake.pivot.RIGHT_DOWN),
        INIT(RobotConstants.intake.pivot.LEFT_UP, RobotConstants.intake.pivot.RIGHT_UP);

        private final double leftPosition;
        private final double rightPosition;

        STATE(double leftPosition, double rightPosition) {
            this.leftPosition = leftPosition;
            this.rightPosition = rightPosition;
        }

        public double getPos() {
            return leftPosition;
        }

        public String getName() {
            return name();
        }

        @Override
        public String toString() {
            return getName();
        }
    }

    private final Servo left, right;
    private STATE curState;

    public Pivot (HardwareMap map) {
        super("pivot", new ArrayList<>());

        RobotConstants.requireServoCalibration("pivot", STATE.UP.leftPosition, STATE.UP.rightPosition,
                STATE.DOWN.leftPosition, STATE.DOWN.rightPosition);
        left = map.get(Servo.class, RobotConstants.intake.pivot.LEFT_SERVO);
        right = map.get(Servo.class, RobotConstants.intake.pivot.RIGHT_SERVO);
    }

    @Override
    protected void updateCall() {

    }

    public void setState(STATE newState) {
        left.setPosition(newState.leftPosition);
        right.setPosition(newState.rightPosition);
        this.curState = newState;
    }

    public String getStateNAME() {
        return curState.getName();
    }

    public STATE getState() {
        return curState;
    }

    @Override
    public String toString() {
        if (curState == null) return "PIVOT NOT YET INITIALIZED";
        return "Pivot State: " + curState;
    }
}
