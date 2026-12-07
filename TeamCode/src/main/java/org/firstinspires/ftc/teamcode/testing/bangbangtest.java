package org.firstinspires.ftc.teamcode.testing;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.juniperlib.util.PIDF;
import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;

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

    @Override
    public void runOpMode() throws InterruptedException {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        transfer = hardwareMap.get(DcMotor.class, "transfer");
        intake = hardwareMap.get(DcMotor.class, "in");
        pto =  hardwareMap.get(Servo.class, "servo");
        blocker = hardwareMap.get(Servo.class, "blocker");
        pivot1 = hardwareMap.get(Servo.class, "p1");
        pivot2 = hardwareMap.get(Servo.class, "p2");
        DcMotor frontLeftMotor = hardwareMap.dcMotor.get("fl");
        DcMotor backLeftMotor = hardwareMap.dcMotor.get("bl");
        DcMotor frontRightMotor = hardwareMap.dcMotor.get("fr");
        DcMotor backRightMotor = hardwareMap.dcMotor.get("br");

        // Reverse the right side motors. This may be wrong for your setup.
        // If your robot moves backwards when commanded to go forwards,
        // reverse the left side instead.
        // See the note about this earlier on this page.
        frontLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        waitForStart();

        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        VoltageSensor voltage = hardwareMap.get(VoltageSensor.class, "Control Hub");
        pto.setPosition(0.37);
        double target = 0.37;
        pivot1.setPosition(.53);
        pivot2.setPosition(.47);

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
            double y = -gamepad1.left_stick_y; // Remember, Y stick value is reversed
            double x = gamepad1.left_stick_x * 1.1; // Counteract imperfect strafing
            double rx = gamepad1.right_stick_x;

            // Denominator is the largest motor power (absolute value) or 1
            // This ensures all the powers maintain the same ratio,
            // but only if at least one is out of the range [-1, 1]
            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
            double frontLeftPower = (y + x + rx) / denominator;
            double backLeftPower = (y - x + rx) / denominator;
            double frontRightPower = (y - x - rx) / denominator;
            double backRightPower = (y + x - rx) / denominator;

            frontLeftMotor.setPower(frontLeftPower);
            backLeftMotor.setPower(backLeftPower);
            frontRightMotor.setPower(frontRightPower);
            backRightMotor.setPower(backRightPower);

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
