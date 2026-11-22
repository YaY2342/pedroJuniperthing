package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name="motor test", group= "testing")
public class motorTest extends LinearOpMode {
    private DcMotor motor;

    @Override
    public void runOpMode() {
        motor = hardwareMap.get(DcMotor.class, "motor");

        double speed = 0;

        waitForStart();

        if (isStopRequested()) return;

        while (opModeIsActive()) {

            if (gamepad1.y) {
                speed += .1;
            }
            if (gamepad1.a) {
                speed -= .1;
            }
            if (gamepad1.x) {
                speed = 0;
            }
            motor.setPower(speed);

            telemetry.addLine("Functions & Instructions");
            telemetry.addLine("Names:");
            telemetry.addLine(" Motor: motor");
            telemetry.addLine("Functions:");
            telemetry.addLine(" motor: gamepad1.y = setPower to 1; gamepad1.a = setPower to -1");
            telemetry.addLine(" motor(pt2): gamepad1.x = setPower to 0");
            telemetry.addLine("");
            telemetry.addData("Motor Power: ", speed);
            telemetry.update();
        }
    }
}