package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.robot.RobotConstants;

import java.util.ArrayList;

public class Flowertake extends Feature {
    public enum STATE {
        UP(RobotConstants.intake.flower.UP, "UP"),
        INIT(RobotConstants.intake.flower.INIT, "INIT"),
        INTAKING(RobotConstants.intake.flower.INTAKING, "INTAKING"),
        ENGAGED(RobotConstants.intake.flower.ENGAGED, "ENGAGED"),
        SHOOTING(RobotConstants.intake.flower.SHOOTING, "SHOOTING");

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

    private final Servo flowertake;
    private STATE curState;

    public Flowertake(HardwareMap map) {
        super("flowertake", new ArrayList<>());

        RobotConstants.requireServoCalibration("flower", STATE.UP.pos, STATE.INIT.pos,
                STATE.INTAKING.pos, STATE.ENGAGED.pos, STATE.SHOOTING.pos);
        flowertake = map.get(Servo.class, RobotConstants.intake.flower.SERVO);
    }

    @Override
    protected void updateCall() {

    }

    public void setState(STATE newState) {
        flowertake.setPosition(newState.pos);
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
        if (curState == null) return "FLOWERTAKE NOT YET INITIALIZED";
        return "Flowertake State: " + curState;
    }
}
