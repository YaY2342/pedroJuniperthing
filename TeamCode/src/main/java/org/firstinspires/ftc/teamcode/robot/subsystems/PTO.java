package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.robot.RobotConstants;

import java.util.ArrayList;

public class PTO extends Feature {
    public enum STATE {
        ENGAGED(RobotConstants.transfer.pto.ENGAGED, "ENGAGED"),
        DISENGAGED(RobotConstants.transfer.pto.DISENGAGED, "DISENGAGED");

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

    private final Servo servo;
    private STATE curState;

    public PTO(HardwareMap map) {
        super("PTO", new ArrayList<>());

        RobotConstants.requireServoCalibration("PTO", STATE.ENGAGED.pos, STATE.DISENGAGED.pos);
        if (STATE.ENGAGED.pos == STATE.DISENGAGED.pos) {
            throw new IllegalArgumentException("Set distinct PTO positions in RobotConstants.");
        }
        servo = map.get(Servo.class, RobotConstants.transfer.pto.SERVO);
    }

    @Override
    protected void updateCall() {

    }

    public void setState(STATE newState) {
        this.curState = newState;
        servo.setPosition(curState.pos);
    }

    public String getStateNAME() {
        return curState.getName();
    }

    public STATE getState() {
        return curState;
    }

    @Override
    public String toString() {
        if (curState == null) return "PTO NOT YET INITIALIZED";
        return "PTO State: " + curState;
    }
}
