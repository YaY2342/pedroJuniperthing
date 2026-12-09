package org.firstinspires.ftc.teamcode.robot;

import static org.firstinspires.ftc.teamcode.robot.RobotConstants.transfer.INTAKE_POWER;
import static org.firstinspires.ftc.teamcode.robot.RobotConstants.transfer.REJECT_POWER;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

public class Robot {
    public enum State {
        WAITING_FOR_START, REST, INTAKING, FLOWERTAKE, REJECTING,
        TIMED_PREP, MANUAL_PREP, SHOOTING, STOPPED
    }

    /** Calibrated positions for the two ends of a servo's logical travel. */
    public static final class ServoPositions {
        private final Servo servo;
        private final double inactive;
        private final double active;

        public ServoPositions(Servo servo, double inactive, double active) {
            this.servo = servo;
            this.inactive = inactive;
            this.active = active;
        }

        private void apply(boolean enabled) {
            apply(enabled ? 1.0 : 0.0);
        }

        private void apply(double fraction) {
            servo.setPosition(inactive + fraction * (active - inactive));
        }
    }

    private final Follower drive;
    private final DcMotor intake;
    private final DcMotor transfer;
    private final DcMotorEx flywheel;
    private final ServoPositions[] pivots;
    private final ServoPositions[] turret;
    private final ServoPositions flower;
    private final ServoPositions pto;
    private final ServoPositions blocker;
    private final double intakePower;
    private final double intakeShootPower;
    private final double transferShootPower;

    private State state = State.WAITING_FOR_START;
    private long stateEnteredNanos;
    private long prepNanos;
    private long shootingNanos;

    /**
     * Pass devices with their hardware directions already configured. Servo active positions
     * mean pivot down, flower deployed, PTO engaged, and blocker open, respectively.
     * For turret servos, the positions are the two calibrated aiming limits.
     */
    public Robot(Follower drive, DcMotor intake, DcMotor transfer, DcMotorEx flywheel,
                 ServoPositions[] pivots, ServoPositions flower, ServoPositions pto,
                 ServoPositions blocker, ServoPositions[] turret,
                 double intakePower, double intakeShootPower,
                 double transferShootPower) {
        this.drive = drive;
        this.intake = intake;
        this.transfer = transfer;
        this.flywheel = flywheel;
        this.pivots = pivots.clone();
        this.flower = flower;
        this.pto = pto;
        this.blocker = blocker;
        this.turret = turret.clone();
        this.intakePower = intakePower;
        this.intakeShootPower = intakeShootPower;
        this.transferShootPower = transferShootPower;
    }

    /** Set the initial mechanism positions during Auto init. TeleOp leaves them alone until start. */
    public void init(boolean teleOp) {
        if (!teleOp && state == State.WAITING_FOR_START) {
            applyIdle(0);
        }
    }

    public void start() {
        if (state == State.WAITING_FOR_START) {
            enter(State.REST);
        }
    }

    public State getState() {
        return state;
    }

    public Follower getDrive() {
        return drive;
    }

    /** Aim between the calibrated turret limits, where 0 and 1 are the endpoints. */
    public void aimTurret(double fraction) {
        if (!Double.isFinite(fraction) || fraction < 0 || fraction > 1) {
            throw new IllegalArgumentException("Turret fraction must be between 0 and 1");
        }
        if (state != State.WAITING_FOR_START && state != State.STOPPED) {
            for (ServoPositions servo : turret) {
                servo.apply(fraction);
            }
        }
    }

    public void intake() {
        if (state == State.REST || state == State.FLOWERTAKE) {
            enter(State.INTAKING);
        }
    }

    public void flowertake() {
        if (state == State.INTAKING) {
            enter(State.FLOWERTAKE);
        }
    }

    public void reject() {
        if (state == State.REST) {
            enter(State.REJECTING);
        }
    }

    public void rest() {
        if (state != State.WAITING_FOR_START && state != State.STOPPED && state != State.REST) {
            enter(State.REST);
        }
    }

    /** Prepare and fire automatically after the supplied delay. Velocity is in encoder ticks/sec. */
    public void prepareTimedShot(double velocity, long prepMs, long shootingMs) {
        if (state == State.REST) {
            prepareShot(State.TIMED_PREP, velocity, prepMs, shootingMs);
        }
    }

    /** Prepare for a shot that starts only when shoot() is called and the prep delay has elapsed. */
    public void prepareManualShot(double velocity, long prepMs, long shootingMs) {
        if (state == State.REST) {
            prepareShot(State.MANUAL_PREP, velocity, prepMs, shootingMs);
        }
    }

    public void shoot() {
        if (state == State.MANUAL_PREP && elapsedNanos() >= prepNanos) {
            enter(State.SHOOTING);
        }
    }

    /** Call once per active OpMode loop. */
    public void update() {
        if (state == State.WAITING_FOR_START || state == State.STOPPED) {
            return;
        }

        if (state == State.TIMED_PREP && elapsedNanos() >= prepNanos) {
            enter(State.SHOOTING);
        } else if (state == State.SHOOTING && elapsedNanos() >= shootingNanos) {
            enter(State.REST);
        }
        drive.update();
    }

    public void stop() {
        enter(State.STOPPED);
        drive.manual(0, 0, 0);
        drive.update();
    }

    private void prepareShot(State prepState, double velocity, long prepMs, long shootingMs) {
        if (!Double.isFinite(velocity) || velocity <= 0 || prepMs < 0 || shootingMs <= 0) {
            throw new IllegalArgumentException("Shot requires positive velocity and duration, and a nonnegative prep delay");
        }
        prepNanos = java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(prepMs);
        shootingNanos = java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(shootingMs);
        enter(prepState);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel.setVelocity(velocity);
    }

    private long elapsedNanos() {
        return System.nanoTime() - stateEnteredNanos;
    }

    private void enter(State next) {
        state = next;
        stateEnteredNanos = System.nanoTime();

        switch (next) {
            case REST:
                applyIdle(INTAKE_POWER);
                break;
            case INTAKING:
            case FLOWERTAKE:
                setIntakePosition(true, next == State.FLOWERTAKE);
                intake.setPower(intakePower);
                transfer.setPower(INTAKE_POWER);
                break;
            case REJECTING:
                setIntakePosition(false, false);
                intake.setPower(-intakePower);
                transfer.setPower(REJECT_POWER);
                break;
            case MANUAL_PREP:
            case TIMED_PREP:
                setIntakePosition(false, false);
                intake.setPower(0);
                transfer.setPower(0);
                pto.apply(true);
                blocker.apply(true);
                break;
            case SHOOTING:
                intake.setPower(intakeShootPower);
                transfer.setPower(transferShootPower);
                break;
            case STOPPED:
                applyIdle(0);
                break;
            default:
                break;
        }
    }

    private void applyIdle(double transferPower) {
        intake.setPower(0);
        transfer.setPower(0);
        flywheel.setPower(0);
        blocker.apply(false);
        pto.apply(false);
        setIntakePosition(false, false);
        transfer.setPower(transferPower);
    }

    private void setIntakePosition(boolean pivotDown, boolean flowerDown) {
        for (ServoPositions pivot : pivots) {
            pivot.apply(pivotDown);
        }
        flower.apply(flowerDown);
    }
}
