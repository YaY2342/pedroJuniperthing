package org.firstinspires.ftc.teamcode.robot;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotConstants.shooting;
import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.robot.subsystems.Transfer;

import java.util.function.BooleanSupplier;

public class Robot {
    public enum State {
        WAITING_FOR_START, REST, INTAKING, FLOWERTAKE, REJECT,
        TIMED_PREP, MANUAL_PREP, SHOOTING, STOPPED
    }

    private final Intake intake;
    private final Transfer transfer;
    private final Shooter shooter;
    private final Follower drive;
    private final ElapsedTime phaseTimer = new ElapsedTime();

    private final Button reject = new Button();
    private final Button intakeRequest = new Button();
    private final Button flower = new Button();
    private final Button prep = new Button();
    private final Button shoot = new Button();
    private final Button switchGoal = new Button();
    private final Button offsetUp = new Button();
    private final Button offsetDown = new Button();
    private final Button offsetLeft = new Button();
    private final Button offsetRight = new Button();

    private State state = State.WAITING_FOR_START;
    private boolean initialized;
    private boolean ptoTimerStarted;
    private boolean manualShotRequested;
    private boolean returnToFlower;
    private boolean secondGoal;
    private double offsetX;
    private double offsetY;

    public Robot(HardwareMap map) {
        intake = new Intake(map);
        transfer = new Transfer(map);
        shooter = new Shooter(map);
        drive = Constants.create(map);

        intake.bindIntake(() -> state == State.INTAKING);
        intake.bindFlower(() -> state == State.FLOWERTAKE
                || (returnToFlower && (isPreparing() || state == State.SHOOTING)));
        intake.bindReject(() -> state == State.REJECT);
        intake.bindPTO(this::wantsPto);
        intake.bindShoot(() -> state == State.SHOOTING);

        transfer.bindIntake(() -> state == State.INTAKING || state == State.FLOWERTAKE);
        transfer.bindReject(() -> state == State.REJECT);
        transfer.bindPTO(this::wantsPto);
        transfer.bindShoot(() -> state == State.SHOOTING);

        shooter.bindPrep(this::isPreparing);
        shooter.bindShoot(() -> state == State.SHOOTING);
    }

    public void init(boolean teleOp) {
        intake.init(teleOp);
        transfer.init(teleOp);
        shooter.init(teleOp);
        initialized = true;
    }

    public void start() {
        if (!initialized || state != State.WAITING_FOR_START) {
            return;
        }

        intake.start();
        transfer.start();
        shooter.start();
        transitionTo(State.REST);
    }

    public void update() {
        if (state == State.WAITING_FOR_START || state == State.STOPPED) {
            return;
        }

        drive.update();
        readControls();
        advanceState();
        shooter.updatePoses(drive.pose(), getGoalPose());
        shooter.update();
        intake.update();
        transfer.update();
    }

    public void stop() {
        state = State.STOPPED;
        intake.stop();
        transfer.stop();
        shooter.stop();
        drive.manual(0, 0, 0);
        drive.update();
    }

    public State getState() {
        return state;
    }

    public Follower getDrive() {
        return drive;
    }

    public String getTransferState() {
        return transfer.currentState();
    }

    public Pose getGoalPose() {
        double goalX = secondGoal ? shooting.SECOND_GOAL_X : shooting.FIRST_GOAL_X;
        return new Pose(goalX + offsetX, shooting.GOAL_Y + offsetY);
    }

    public void bindReject(BooleanSupplier input) { reject.input = input; }
    public void bindIntake(BooleanSupplier input) { intakeRequest.input = input; }
    public void bindFlowerTake(BooleanSupplier input) { flower.input = input; }
    public void bindPrepShot(BooleanSupplier input) { prep.input = input; }
    public void bindShoot(BooleanSupplier input) { shoot.input = input; }
    public void bindSwitchGoal(BooleanSupplier input) { switchGoal.input = input; }
    public void bindOffsetUp(BooleanSupplier input) { offsetUp.input = input; }
    public void bindOffsetDown(BooleanSupplier input) { offsetDown.input = input; }
    public void bindOffsetLeft(BooleanSupplier input) { offsetLeft.input = input; }
    public void bindOffsetRight(BooleanSupplier input) { offsetRight.input = input; }

    public void switchGoal() { secondGoal = !secondGoal; }
    public void moveOffsetUp() { offsetY += shooting.OFFSET_STEP; }
    public void moveOffsetDown() { offsetY -= shooting.OFFSET_STEP; }
    public void moveOffsetLeft() { offsetX -= shooting.OFFSET_STEP; }
    public void moveOffsetRight() { offsetX += shooting.OFFSET_STEP; }

    private void readControls() {
        reject.sample();
        intakeRequest.sample();
        flower.sample();
        prep.sample();
        shoot.sample();

        if (switchGoal.sample()) switchGoal();
        if (offsetUp.sample()) moveOffsetUp();
        if (offsetDown.sample()) moveOffsetDown();
        if (offsetLeft.sample()) moveOffsetLeft();
        if (offsetRight.sample()) moveOffsetRight();
    }

    private void advanceState() {
        switch (state) {
            case REST:
                if (shoot.pressed) {
                    beginPrep(State.TIMED_PREP);
                } else if (prep.pressed) {
                    beginPrep(State.MANUAL_PREP);
                } else if (reject.held) {
                    transitionTo(State.REJECT);
                } else if (intakeRequest.held) {
                    transitionTo(State.INTAKING);
                } else if (flower.held) {
                    transitionTo(State.FLOWERTAKE);
                }
                break;
            case INTAKING:
                if (!intakeRequest.held) transitionTo(State.REST);
                break;
            case FLOWERTAKE:
                if (shoot.pressed) {
                    beginPrep(State.TIMED_PREP);
                } else if (prep.pressed) {
                    beginPrep(State.MANUAL_PREP);
                } else if (!flower.held) {
                    transitionTo(State.REST);
                }
                break;
            case REJECT:
                if (!reject.held) transitionTo(State.REST);
                break;
            case MANUAL_PREP:
                if (prep.pressed) {
                    finishShot();
                    break;
                }
                manualShotRequested |= shoot.pressed;
                if (ptoReady() && manualShotRequested) transitionTo(State.SHOOTING);
                break;
            case TIMED_PREP:
                if (ptoReady()) transitionTo(State.SHOOTING);
                break;
            case SHOOTING:
                if (phaseTimer.milliseconds() >= shooting.SHOOT_MS) finishShot();
                break;
            default:
                break;
        }
    }

    private void beginPrep(State next) {
        returnToFlower = state == State.FLOWERTAKE;
        ptoTimerStarted = false;
        manualShotRequested = false;
        transitionTo(next);
    }

    private boolean ptoReady() {
        if (!transfer.isPTOEngaged()) {
            return false;
        }
        if (!ptoTimerStarted) {
            ptoTimerStarted = true;
            phaseTimer.reset();
        }
        return phaseTimer.milliseconds() >= shooting.PREP_MS;
    }

    private void finishShot() {
        transitionTo(returnToFlower && flower.held ? State.FLOWERTAKE : State.REST);
        returnToFlower = false;
    }

    private boolean isPreparing() {
        return state == State.TIMED_PREP || state == State.MANUAL_PREP;
    }

    private boolean wantsPto() {
        return isPreparing() || state == State.SHOOTING;
    }

    private void transitionTo(State next) {
        state = next;
        phaseTimer.reset();
    }

    private static final class Button {
        private BooleanSupplier input = () -> false;
        private boolean held;
        private boolean pressed;

        private boolean sample() {
            boolean active = input.getAsBoolean();
            pressed = active && !held;
            held = active;
            return pressed;
        }
    }
}
