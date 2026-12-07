package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.juniperlib.wrappers.nServo;

import java.util.ArrayList;

public class Turret extends Feature {
    private nServo left, right;
    private double targetAngle, currentAngle;

    public Turret (HardwareMap map) {
        super("turret", new ArrayList<>());

        //TODO: set up servos

        hw.add(left);
        hw.add(right);
    }

    public void init(double targetAngle) {
        this.targetAngle = targetAngle;
        //TODO: adjust position with the new angle
    }

    @Override
    public void updateCall() {
        //TODO: current angle = pos -> angle of the servos
    }

    public void setTargetAngle(double angle) {
        targetAngle = angle;
        //TODO: make the servos go to new angle
    }

    public double posToAngle (double pos) {
        return 0.0; //TODO: implement!!
    }
    public double angleToPos (double angle) {
        return 0.0; //TODO: implement!!
    }

    //TODO: get cur angle
}
