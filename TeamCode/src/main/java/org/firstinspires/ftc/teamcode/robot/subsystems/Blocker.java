package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.juniperlib.wrappers.nServo;
import org.firstinspires.ftc.teamcode.robot.RobotConstants;

import java.util.ArrayList;

public class Blocker extends Feature {
    public enum STATE {
        //TODO: link to constants
        ENGAGED(0.0, "ENGAGED"),
        DISENGAGED(0.0, "DISENGAGED");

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

    private nServo servo;
    private STATE curState;

    public Blocker(HardwareMap map) {
        super("Blocker", new ArrayList<>());

        //TODO: init servo
        //servo = new nServo(

        hw.add(servo);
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
        if (curState == null) return "BLOCKER NOT YET INITIALIZED";
        return "Blocker State: " + curState;
    }
}
