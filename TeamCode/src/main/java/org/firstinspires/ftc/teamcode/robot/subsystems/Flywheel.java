package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;
import org.firstinspires.ftc.teamcode.juniperlib.wrappers.nMotor;

import org.firstinspires.ftc.teamcode.robot.RobotConstants.shooting;

import java.util.ArrayList;

public class Flywheel extends Feature {

    private nMotor motor;
    private double targetVelocity, currentVelocity, power;

    public Flywheel(HardwareMap map) {
        super("Flywheel", new ArrayList<>());

        motor = new nMotor(shooting.FLYWHEEL_MOTOR, map);
        motor.setDirection(DcMotorSimple.Direction.REVERSE);
        motor.setZPB(DcMotor.ZeroPowerBehavior.FLOAT);

        targetVelocity = 0;
        currentVelocity = 0;
        power = 0;

        hw.add(motor);
    }

    @Override
    protected void updateCall() {
        currentVelocity = Utils.getRPM(motor.getVelocity(), shooting.FLYWHEEL_GEAR_RATIO);
        power = targetVelocity > 0 && currentVelocity < targetVelocity ? 1 : 0;

        motor.setPower(power);
    }

    public void stop() {
        targetVelocity = 0;
        power = 0;
        motor.setPower(0);
        motor.update();
    }

    public void setTarget(double targetVelocity) {
        if (targetVelocity == 0 && this.targetVelocity > 0) {
            stop();
        } else {
            this.targetVelocity = targetVelocity;
        }
    }

    public boolean atVelocity(double targetVelocity, double tol) {
        return Math.abs(currentVelocity - targetVelocity) < tol;
    }
    public boolean atVelocity(double targetVelocity) {
        return atVelocity(targetVelocity, 50);
    }
    public boolean atVelocity() {
        return atVelocity(targetVelocity);
    }

    public double getCurrentVelocity() {
        return currentVelocity;
    }
    public double getPower() {
        return power;
    }
    public double getTargetVelocity() {
        return targetVelocity;
    }

    @Override
    public String toString() {
        return "Target Velocity: " + targetVelocity
            + "\nCurrent Velocity: " + currentVelocity
            + "\nPower Applied: " + power;
    }
}
