package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;

@TeleOp(name="servo test", group= "testing")
public class servoTest extends LinearOpMode {
    private Servo servo;
    private Servo servo1;

    @Override
    public void runOpMode () {
        servo = hardwareMap.get(Servo.class, "servo");
        servo1 = hardwareMap.get(Servo.class, "servo1");

        servo.setPosition(0.5);
        servo1.setPosition(.5);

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

            if (gamepad1.circleWasPressed()) {
                servo.setPosition(target);
                servo1.setPosition(target);
            }

            telemetry.addLine("Functions & Instructions");
            telemetry.addLine("Names:");
            telemetry.addLine(" Servo: servo");
            telemetry.addLine("Functions:");
            telemetry.addLine(" servo: dpadUp = target + .05; dpadDown = target - .05");
            telemetry.addLine(" servo(pt2): dpadLeft = target + .01; dpadRight = target - .01");
            telemetry.addLine(" servp(pt3): circleWasPressed = Set to Target Variable Position");
            telemetry.addLine("");
            telemetry.addData("target: ", target);
            telemetry.addData("current servo pos: ", servo.getPosition());
            telemetry.update();
        }
    }
}
