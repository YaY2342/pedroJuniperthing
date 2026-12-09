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
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Config
@TeleOp(name = "Collecting Data Points", group = "testing")
public class CollectingDataPoints extends LinearOpMode {
    public static double targetRpm = 0;
    public static double goalX = 57.03;
    public static double goalY = 54.20;
    public static double startX = 0;
    public static double startY = 0;
    public static double startHeadingDegrees = 90;

    private static final double TURRET_ZERO = 0.03;
    private static final double TURRET_POSITION_PER_DEGREE = 0.27 / 90;
    private static final double SHOOTER_GEAR_RATIO = 29.0 / 45.0;

    @Override
    public void runOpMode() throws InterruptedException {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        DcMotorEx shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        DcMotor intake = hardwareMap.get(DcMotor.class, "in");
        DcMotor transfer = hardwareMap.get(DcMotor.class, "transfer");
        Servo pto = hardwareMap.get(Servo.class, "pto");
        Servo blocker = hardwareMap.get(Servo.class, "blocker");
        Servo pivot1 = hardwareMap.get(Servo.class, "p1");
        Servo pivot2 = hardwareMap.get(Servo.class, "p2");
        Servo turret = hardwareMap.get(Servo.class, "servo");
        Servo turret1 = hardwareMap.get(Servo.class, "servo1");

        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        shooter.setPower(0);

        Follower follower = Constants.create(hardwareMap);
        follower.setPose(new Pose(startX, startY));
        follower.setHeading(Math.toRadians(startHeadingDegrees));

        telemetry.addLine("Set targetRpm in FTC Dashboard. A zero target disables the shooter.");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) {
            return;
        }

        double ptoTarget = 0.40;
        try {
            pto.setPosition(ptoTarget);
            pivot1.setPosition(0.53);
            pivot2.setPosition(0.47);

            while (opModeIsActive()) {
                double measuredRpm = Utils.getRPM(shooter.getVelocity(), SHOOTER_GEAR_RATIO);
                double rpmSetpoint = targetRpm;
                double shooterPower = rpmSetpoint > 0 && measuredRpm < rpmSetpoint ? 1 : 0;
                shooter.setPower(shooterPower);

                intake.setPower(gamepad1.y ? 0.8 : gamepad1.b ? -0.8 : 0);
                transfer.setPower(gamepad1.x ? 0.8 : gamepad1.a ? -0.8 : 0);

                if (gamepad1.dpadUpWasPressed()) {
                    ptoTarget += 0.05;
                } else if (gamepad1.dpadDownWasPressed()) {
                    ptoTarget -= 0.05;
                } else if (gamepad1.dpadRightWasPressed()) {
                    ptoTarget += 0.01;
                } else if (gamepad1.dpadLeftWasPressed()) {
                    ptoTarget -= 0.01;
                }
                ptoTarget = Range.clip(ptoTarget, 0, 1);
                if (gamepad1.circleWasPressed()) {
                    pto.setPosition(ptoTarget);
                }

                if (gamepad1.right_bumper) {
                    blocker.setPosition(0.37);
                } else if (gamepad1.left_bumper) {
                    blocker.setPosition(0.08);
                }

                follower.manual(-gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);
                follower.update();

                Pose robotPose = follower.pose();
                double goalPositionX = goalX;
                double goalPositionY = goalY;
                double dx = goalPositionX - robotPose.x();
                double dy = goalPositionY - robotPose.y();
                double distance = Math.hypot(dx, dy);

                // At the goal itself there is no bearing, so keep the previous servo command.
                if (distance > 0) {
                    double offset = Math.toDegrees(Math.atan2(dy, dx) - robotPose.heading()) - 90;
                    double turretAngle = ((offset % 360) + 360) % 360;
                    double turretPosition = Range.clip(
                            TURRET_ZERO + turretAngle * TURRET_POSITION_PER_DEGREE, 0, 1);
                    turret.setPosition(turretPosition);
                    turret1.setPosition(turretPosition);
                }

                telemetry.addData("Robot pose (in, deg)", "X %.2f, Y %.2f, heading %.1f",
                        robotPose.x(), robotPose.y(), Math.toDegrees(robotPose.heading()));
                telemetry.addData("Goal pose (in)", "X %.2f, Y %.2f", goalPositionX, goalPositionY);
                telemetry.addData("Distance to goal (in)", "%.2f", distance);
                telemetry.addData("Shooter velocity (RPM)", "%.1f", measuredRpm);
                telemetry.addData("Shooter target (RPM)", "%.1f", rpmSetpoint);
                telemetry.addData("Shooter power", shooterPower);
                telemetry.addData("PTO target", "%.2f", ptoTarget);
                telemetry.addData("PTO position", "%.2f", pto.getPosition());
                telemetry.addData("Turret position", "%.3f", turret.getPosition());
                telemetry.update();
            }
        } finally {
            shooter.setPower(0);
            intake.setPower(0);
            transfer.setPower(0);
            follower.manual(0, 0, 0);
            follower.update();
        }
    }
}
