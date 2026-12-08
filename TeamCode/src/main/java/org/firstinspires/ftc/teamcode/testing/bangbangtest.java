package org.firstinspires.ftc.teamcode.testing;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.juniperlib.util.PIDF;
import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.function.Supplier;

@Config
@TeleOp(name="bangbang tuning", group="tuning")
public class bangbangtest extends LinearOpMode {

    public static double vel = 0;

    public static double tolerance = 20;

    private DcMotorEx shooter;
    private DcMotor transfer;
    private DcMotor intake;
    private Servo pto;
    private Servo blocker;
    private Servo pivot1;
    private Servo pivot2;
    private Follower follower;
    private Servo turret;
    private Servo turret1;
    private double postoang = .27/90;
    private double angtopos = 90/.28;

    @Override
    public void runOpMode() throws InterruptedException {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        transfer = hardwareMap.get(DcMotor.class, "transfer");
        intake = hardwareMap.get(DcMotor.class, "in");
        pto =  hardwareMap.get(Servo.class, "pto");
        blocker = hardwareMap.get(Servo.class, "blocker");
        pivot1 = hardwareMap.get(Servo.class, "p1");
        pivot2 = hardwareMap.get(Servo.class, "p2");

        waitForStart();

        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        VoltageSensor voltage = hardwareMap.get(VoltageSensor.class, "Control Hub");
        pto.setPosition(0.37);
        double target = 0.37;
        pivot1.setPosition(.53);
        pivot2.setPosition(.47);
        double start = .03;
        follower = Constants.create(hardwareMap);
        follower.setPose(new Pose(0,0));
        follower.setHeading(90);

        waitForStart();

        if(isStopRequested()) return;

        while(opModeIsActive()) {
            double currentVel = Utils.getRPM(shooter.getVelocity(), (29.0/45.0));

            double power = (currentVel <= vel) ? 1 : 0;

            shooter.setPower(power);

            telemetry.addData("power", power);
            telemetry.addData("target velocity", vel);
            telemetry.addData("actual velocity", currentVel);
            telemetry.update();
            if (gamepad1.dpadUpWasPressed()) {
                target += 0.05;
            } else if (gamepad1.dpadDownWasPressed()) {
                target -= 0.05;
            } else if (gamepad1.dpadRightWasPressed()) {
                target += 0.01;
            } else if (gamepad1.dpadLeftWasPressed()) {
                target -= 0.01;
            }

            target = Utils.minMaxClip(target, 0, 1);

            if(gamepad1.y) {
                intake.setPower(.8);
            }
            else if(gamepad1.b){
                intake.setPower(-.8);
            }
            else {
                intake.setPower(0);
            }

            if(gamepad1.x) {
                transfer.setPower(.8);
            }
            else if(gamepad1.a){
                transfer.setPower(-.8);
            }
            else {
                transfer.setPower(0);
            }

            if (gamepad1.circleWasPressed()) {
                pto.setPosition(target);
            }
            if (gamepad1.right_bumper){
                blocker.setPosition(.37);
            }
            if (gamepad1.left_bumper){
                blocker.setPosition(.08);
            }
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
            double turretAngle = ((offset % 360) + 360) % 360;
            turret.setPosition(start + (turretAngle *postoang));
            turret1.setPosition(start + (turretAngle * postoang));





            telemetry.addData("Robot X", robotPose.x());
            telemetry.addData("Robot Y", robotPose.y());
            telemetry.addData("Robot Heading", Math.toDegrees(robotPose.heading()));
            telemetry.addLine("Goal Pose: X = 57.03 Y = 56.20");
            telemetry.addLine("turret angle =" + turretAngle);
            telemetry.addLine("distance = " + Math.hypot(goalPose.y() - robotPose.y(), goalPose.x() - robotPose.x()));
            telemetry.update();
            // Math.toDegrees() is a built-in java method



            follower.update();



            telemetry.addLine("Functions & Instructions");
            telemetry.addLine("Names:");
            telemetry.addLine(" Motors: rightIntake, leftIntake; Servos: sevo");
            telemetry.addLine("Functions:");
            telemetry.addLine(" rightIntake: gamepad1.y = setPower to 1; gamepad1.b = setPower to -1");
            telemetry.addLine(" leftIntake: gamepad1.x = setPower to 1; gamepad1.a = setPower to -1");
            telemetry.addLine(" servo: dpadUp = target + .05; dpadDown = target - .05");
            telemetry.addLine(" servo(pt2): dpadLeft = target + .01; dpadRight = target - .01");
            telemetry.addLine(" servp(pt3): circleWasPressed = Set to Target Variable Position");
            telemetry.addLine("");
            telemetry.addData("target: ", target);
            telemetry.addData("current servo pos: ", pto.getPosition());
            telemetry.addData("right intake direction: ", intake.getPower());
            telemetry.addData("left intake direction: ", transfer.getPower());
            telemetry.update();
        }
    }
}
