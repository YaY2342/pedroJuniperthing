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
@TeleOp(name="shooter tuning", group="tuning")
public class shooterTuning extends LinearOpMode {

    public static double P = 0.4, D = 0.0, kV = 0.000006, vel = 0;
    private Supplier<Double> targetVel = () -> Math.max(0, vel);
    private PIDF velPID = new PIDF(P, D, () -> (targetVel.get() * kV));

    public static double tolerance = 20;

    private DcMotorEx shooter;
    private DcMotor transfer;
    private DcMotor intake;
    private Servo pto;
    private Servo blocker;

    @Override
    public void runOpMode() throws InterruptedException {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        VoltageSensor voltage = hardwareMap.get(VoltageSensor.class, "Control Hub");
        transfer = hardwareMap.get(DcMotor.class, "transfer");
        intake = hardwareMap.get(DcMotor.class, "in");
        pto =  hardwareMap.get(Servo.class, "servo");
        blocker = hardwareMap.get(Servo.class, "blocker");
        pto.setPosition(0.37);
        double target = 0.37;


        waitForStart();

        if(isStopRequested()) return;

        while(opModeIsActive()) {
            double currentVel = Utils.getRPM(shooter.getVelocity(), (29.0/45.0));

            velPID.setP(P);
            velPID.setD(D);

            double power = velPID.calculate(currentVel, targetVel.get());
            power /= voltage.getVoltage();

            shooter.setPower(power);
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
                intake.setPower(.7);
            }
            else if(gamepad1.b){
                intake.setPower(-.7);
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

            telemetry.addData("power", power);
            telemetry.addData("target velocity", targetVel.get());
            telemetry.addData("actual velocity", currentVel);
            telemetry.update();
            velPID.setTolerance(tolerance);
        }
    }
}
