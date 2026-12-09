package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;
import org.firstinspires.ftc.teamcode.juniperlib.wrappers.nServo;

import java.util.ArrayList;

public class Turret extends Feature {
    private Servo left, right;
    private double targetAngle, currentAngle;
    public static final double zero = 0.03, posPerAngle = 0.27/90; //TODO: link to constants

    public Turret (HardwareMap map) {
        super("turret", new ArrayList<>());

        //TODO: link name to constants
        left = map.get(Servo.class, "turret1");
        right = map.get(Servo.class, "turret");
    }

    public void init(double targetAngle) {
        setTargetAngle(targetAngle);
        //TODO: double check that this is all thats needed for init
    }

    @Override
    public void updateCall() {
        //TODO: current angle = pos -> angle of the servos
    }

    public void setTargetAngle(double angle) {
        targetAngle = angle;
        double targetPos = angleToPos(targetAngle);
        left.setPosition(targetPos);
        right.setPosition(targetPos);
    }

    public double posToAngle (double pos) {
        return 0.0; //TODO: implement!!
    }
    public double angleToPos (double angle) {
        return Utils.minMaxClip((zero + angle * posPerAngle), 0, 1);
    }

    //TODO: get cur angle
}
