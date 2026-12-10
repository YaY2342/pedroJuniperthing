package org.firstinspires.ftc.teamcode.testing;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.robot.subsystems.Blocker;

@Config
@TeleOp(name = "Intake Transfer Current Test", group = "testing")
public class IntakeTransferStallTest extends LinearOpMode {
    public static double intakePower = 0.4;
    public static double transferPower = 0.4;
    private static final double TRANSFER_CUTOFF_AMPS = 5.0;

    @Override
    public void runOpMode() throws InterruptedException {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        DcMotor intake = hardwareMap.get(DcMotor.class, "in");
        DcMotorEx transfer = hardwareMap.get(DcMotorEx.class, "transfer");
        Blocker blocker = new Blocker(hardwareMap);

        telemetry.addLine("Gamepad 1: Hold RB for intake, hold X for transfer, press LB for blocker.");
        telemetry.update();
        waitForStart();

        if (isStopRequested()) {
            return;
        }

        try {
            blocker.setState(Blocker.STATE.ENGAGED);
            boolean cutoff = false;
            while (opModeIsActive()) {
                boolean runIntake = gamepad1.right_bumper;
                boolean runTransfer = gamepad1.x;
                double transferAmps = transfer.getCurrent(CurrentUnit.AMPS);
                if (transferAmps > TRANSFER_CUTOFF_AMPS) {
                    cutoff = true;
                } else if (!runIntake && !runTransfer) {
                    cutoff = false;
                }

                intake.setPower(!cutoff && runIntake ? intakePower : 0.0);
                transfer.setPower(!cutoff && runTransfer ? transferPower : 0.0);

                if (gamepad1.leftBumperWasPressed()) {
                    blocker.setState(blocker.getState() == Blocker.STATE.ENGAGED
                            ? Blocker.STATE.DISENGAGED : Blocker.STATE.ENGAGED);
                }

                telemetry.addData("Transfer current (A)", "%.2f", transferAmps);
                if (cutoff) {
                    telemetry.addLine("Transfer exceeded 5 A. Release RB and X to reset.");
                }
                telemetry.addData("Blocker", blocker.getState());
                telemetry.update();
            }
        } finally {
            intake.setPower(0.0);
            transfer.setPower(0.0);
        }
    }
}
