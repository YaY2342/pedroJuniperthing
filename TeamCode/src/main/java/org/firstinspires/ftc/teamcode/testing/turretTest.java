package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name="turretTest", group= "testing")
public class turretTest extends LinearOpMode {
    private Servo turret;
    private Servo turret1;
    private double postoang = .27/90;
    private double angtopos = 90/.28;

    @Override
    public void runOpMode() {
        turret = hardwareMap.get(Servo.class, "servo");
        turret1 = hardwareMap.get(Servo.class, "servo1");
       double start = .03;

       double targetAngle = 0;
       double currentAngle = 0;

        waitForStart();

        if (isStopRequested()) return;

        while (opModeIsActive()) {
            if (gamepad1.dpadUpWasPressed()){
                targetAngle += 5;
            }
            if (gamepad1.dpadDownWasPressed()){
                targetAngle -= 5;
            }
            if (gamepad1.dpadLeftWasPressed()){
                targetAngle -= 1;
            }
            if (gamepad1.dpadRightWasPressed()){
                targetAngle += 1;
            }
            if (gamepad1.circleWasPressed()){
                turret.setPosition(start + (targetAngle * postoang));
                turret1.setPosition(start + (targetAngle * postoang));
                currentAngle = targetAngle;
            }
            telemetry.addLine("Target Angle = " + targetAngle);
            telemetry.addLine("Current Angle = " + currentAngle);
            telemetry.update();



        }
    }
}