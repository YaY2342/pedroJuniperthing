package org.firstinspires.ftc.teamcode.opmodes;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.RobotConstants.teleOp;

@TeleOp(name = "Robot TeleOp")
public class RobotTeleOp extends OpMode {
    private Robot robot;

    @Override
    public void init() {
        try {
            robot = new Robot(hardwareMap);
        } catch (IllegalArgumentException e) {
            telemetry.addData("Robot setup", e.getMessage());
            telemetry.update();
            requestOpModeStop();
            return;
        }

        robot.getDrive().setPose(new Pose(teleOp.START_X, teleOp.START_Y,
                Math.toRadians(teleOp.START_HEADING_DEGREES)));
        robot.bindIntake(() -> gamepad1.right_bumper);
        robot.bindFlowerTake(() -> gamepad1.x);
        robot.bindReject(() -> gamepad1.b);
        robot.bindShoot(() -> gamepad1.y);
        robot.bindPrepShot(() -> gamepad2.right_bumper);
        robot.bindSwitchGoal(() -> gamepad2.y);
        robot.bindOffsetUp(() -> gamepad2.dpad_up);
        robot.bindOffsetDown(() -> gamepad2.dpad_down);
        robot.bindOffsetLeft(() -> gamepad2.dpad_left);
        robot.bindOffsetRight(() -> gamepad2.dpad_right);
        robot.init(true);

        telemetry.addLine("G1: Hold RB intake, X flower, B reject. Press Y to shoot.");
        telemetry.addLine("G2: RB manual prep, Y switch goal, D-pad adjust aim.");
        telemetry.update();
    }

    @Override
    public void start() {
        if (robot != null) {
            robot.start();
        }
    }

    @Override
    public void loop() {
        if (robot == null) {
            return;
        }
        robot.getDrive().manual(-gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);
        robot.update();
        telemetry.addData("Robot", robot.getState());
        telemetry.addData("Transfer", robot.getTransferState());
        Pose goal = robot.getGoalPose();
        telemetry.addData("Aim target", "(%.2f, %.2f)", goal.x(), goal.y());
        telemetry.update();
    }

    @Override
    public void stop() {
        if (robot != null) {
            robot.stop();
        }
    }
}
