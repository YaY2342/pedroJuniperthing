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
@TeleOp(name="shooter tuning", group="tuning")
public class shooterTuning extends LinearOpMode {

    public static double P = 0.4, D = 0.0, kV = 0.000006, vel = 0;
    private Supplier<Double> targetVel = () -> Math.max(0, vel);
    private PIDF velPID = new PIDF(P, D, () -> (targetVel.get() * kV));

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

            velPID.setP(P);
            velPID.setD(D);

            double power = velPID.calculate(currentVel, targetVel.get());
            power /= voltage.getVoltage();

            shooter.setPower(power);

            telemetry.addData("power", power);
            telemetry.addData("target velocity", targetVel.get());
            telemetry.addData("actual velocity", currentVel);
            telemetry.update();
            velPID.setTolerance(tolerance);
        }
    }
}
