package org.firstinspires.ftc.teamcode.testing;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Example TeleOp")
public class ExampleTeleOp extends OpMode {

    private Follower follower;
    private Servo turret;
    private Servo turret1;
    private double postoang = .27/90;
    private double angtopos = 90/.28;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(new Pose(0,0));
        follower.setHeading(90);
    }

    double start = .03;





    @Override
    public void loop() {
        follower.manual(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x
        );
        follower.update();
        turret = hardwareMap.get(Servo .class, "servo");
        turret1 = hardwareMap.get(Servo.class, "servo1");

        Pose robotPose = follower.pose(); // returns a Pose object
        Pose goalPose = new Pose(57.03, 56.20);
        double targetAngle = Math.atan2(goalPose.y() - robotPose.y(), goalPose.x() - robotPose.x());
        double offset = Math.toDegrees((targetAngle - robotPose.heading())) - 90;
        double turretAngle = (offset+360) % 360;
        turret.setPosition(start + (turretAngle *postoang));
        turret1.setPosition(start + (turretAngle * postoang));





        telemetry.addData("Robot X", robotPose.x());
        telemetry.addData("Robot Y", robotPose.y());
        telemetry.addData("Robot Heading", Math.toDegrees(robotPose.heading()));
        telemetry.addLine("Goal Pose: X = 57.03 Y = 56.20");
        telemetry.addLine("turret angle =" + turretAngle);
        telemetry.update();
        // Math.toDegrees() is a built-in java method



        follower.update();
    }
}