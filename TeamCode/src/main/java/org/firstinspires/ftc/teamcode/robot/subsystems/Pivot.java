package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.juniperlib.wrappers.Hardware;
import org.firstinspires.ftc.teamcode.juniperlib.wrappers.nServo;
import org.firstinspires.ftc.teamcode.robot.RobotConstants;

import java.util.ArrayList;

public class Pivot extends Feature {
    //TODO: make these two positions?
    public enum STATE {
        UP(RobotConstants.intake.pivot.UP, "UP"),
        DOWN(RobotConstants.intake.pivot.DOWN, "DOWN"),
        INIT(RobotConstants.intake.pivot.INIT, "INIT");

        private final double pos;
        private final String name;

        STATE(double pos, String name) {
            this.pos = pos;
            this.name = name;
        }

        public double getPos() {
            return pos;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return getName();
        }
    }

    private nServo left, right;
    private STATE curState;

    public Pivot (HardwareMap map) {
        super("pivot", new ArrayList<>());

        //TODO: set up servos
        //left = new nServo();
        // repeat on right

        hw.add(left);
        hw.add(right);
    }

    @Override
    protected void updateCall() {

    }

    public void setState(STATE newState) {
        //TODO: make this set the servos target to the new position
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
