package org.firstinspires.ftc.teamcode.testing;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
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

    @Override
    public void runOpMode() throws InterruptedException {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        VoltageSensor voltage = hardwareMap.get(VoltageSensor.class, "Control Hub");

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
        }
    }
}
