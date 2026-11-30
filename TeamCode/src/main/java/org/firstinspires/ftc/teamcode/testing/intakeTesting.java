package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;

@TeleOp(name="intake testing", group="testing")
public class intakeTesting extends LinearOpMode{

    private DcMotor rightIntake;
    private DcMotor leftIntake;
    private Servo servo;
    private DcMotor shooter;
    private Servo blocker;

    @Override
    public void runOpMode()
    {
        rightIntake = hardwareMap.get(DcMotor.class, "rightIntake");
        leftIntake = hardwareMap.get(DcMotor.class, "leftIntake");
        shooter = hardwareMap.get(DcMotor.class, "shooter");
        servo = hardwareMap.get(Servo.class, "servo");
        blocker = hardwareMap.get(Servo.class, "blocker");

        servo.setPosition(0.03);

        double target = 0;

        waitForStart();

        if (isStopRequested()) return;

        while (opModeIsActive()) {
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
                rightIntake.setPower(1);
                shooter.setPower(-.8);
            }
            else if(gamepad1.b){
                rightIntake.setPower(-1);
            }
            else {
                rightIntake.setPower(0);
            }

            if(gamepad1.x) {
                leftIntake.setPower(1);
            }
            else if(gamepad1.a){
                leftIntake.setPower(-1);
            }
            else {
                leftIntake.setPower(0);
            }

            if (gamepad1.circleWasPressed()) {
                servo.setPosition(target);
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
            telemetry.addData("current servo pos: ", servo.getPosition());
            telemetry.addData("right intake direction: ", rightIntake.getPower());
            telemetry.addData("left intake direction: ", leftIntake.getPower());
            telemetry.update();
        }

    }

}
