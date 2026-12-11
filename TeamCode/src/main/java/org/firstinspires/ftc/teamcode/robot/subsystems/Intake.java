package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.statemachine.BaseState;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.StateMachine;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.Transition;
import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.juniperlib.templates.Subsystem;
import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;
import org.firstinspires.ftc.teamcode.juniperlib.wrappers.nMotor;
import org.firstinspires.ftc.teamcode.robot.RobotConstants;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;

public class Intake extends Subsystem {
    private StateMachine state;

    private Pivot pivot;
    private Flowertake flower;
    private IntakeMotor motor;

    private boolean startBool;
    private BooleanSupplier requestIntake, requestFlower, requestReject, requestPTO, requestShoot;
    public Intake (HardwareMap map) {
        super("intake", new ArrayList<>());

        pivot = new Pivot(map);
        flower = new Flowertake(map);
        motor = new IntakeMotor(map);

        features.add(pivot);
        features.add(flower);
        features.add(motor);
        startBool = false;

        requestIntake = () -> false;
        requestFlower = () -> false;
        requestReject = () -> false;
        requestPTO = () -> false;
        requestShoot = () -> false;

        state = createStates();
    }

    private StateMachine createStates() {
        StateMachine states = new StateMachine();

        BaseState init = new BaseState("INIT").setEntry(() -> {
            pivot.setState(Pivot.STATE.UP);
            flower.setState(Flowertake.STATE.INIT);
            motor.setPower(0);
        });
        BaseState wait = new BaseState("WAITING FOR START");
        BaseState neutral = new BaseState("NEUTRAL").setEntry(this::neutralPosition);
        BaseState intaking = new BaseState("INTAKING").setEntry(() -> {
            pivot.setState(Pivot.STATE.DOWN);
            flower.setState(Flowertake.STATE.INTAKING);
            motor.setPower(RobotConstants.intake.motor.INTAKE_SPEED);
        });
        BaseState flowerTaking = new BaseState("FLOWER").setEntry(() -> {
            pivot.setState(Pivot.STATE.DOWN);
            flower.setState(Flowertake.STATE.ENGAGED);
            motor.setPower(RobotConstants.intake.motor.INTAKE_SPEED);
        });
        BaseState reject = new BaseState("REJECT").setEntry(() -> {
            neutralPosition();
            motor.setPower(-RobotConstants.intake.motor.INTAKE_SPEED);
        });
        BaseState prep = new BaseState("PTO PREP").setEntry(() -> {
            pivot.setState(Pivot.STATE.UP);
            prepareFlowerForShot();
        });
        BaseState flowerPrep = new BaseState("PTO FLOWER").setEntry(this::prepareFlowerForShot);
        BaseState shooting = new BaseState("SHOOTING")
                .setEntry(() -> motor.setPower(RobotConstants.intake.motor.SHOOTING_SPEED));

        // Startup: init or waiting to neutral.
        init.addTransition(new Transition(() -> startBool, neutral));
        wait.addTransition(new Transition(() -> startBool, neutral));

        // Leave neutral. The first matching request wins.
        neutral.addTransition(new Transition(() -> requestPTO.getAsBoolean(), prep));
        neutral.addTransition(new Transition(() -> requestReject.getAsBoolean(), reject));
        neutral.addTransition(new Transition(() -> requestFlower.getAsBoolean(), flowerTaking));
        neutral.addTransition(new Transition(() -> requestIntake.getAsBoolean(), intaking));

        // Intake and reject: return to neutral on release.
        intaking.addTransition(new Transition(() -> !requestIntake.getAsBoolean(), neutral));
        reject.addTransition(new Transition(() -> !requestReject.getAsBoolean(), neutral));

        // Flower: start shot prep or return to neutral on release.
        flowerTaking.addTransition(new Transition(() -> requestPTO.getAsBoolean(), flowerPrep));
        flowerTaking.addTransition(new Transition(() -> !requestFlower.getAsBoolean(), neutral));

        // Prep from neutral: shoot on request or return to neutral if canceled.
        prep.addTransition(new Transition(() -> requestShoot.getAsBoolean(), shooting));
        prep.addTransition(new Transition(() -> !requestPTO.getAsBoolean(), neutral));

        // Prep from flower: shoot on request or return to flower if still held.
        flowerPrep.addTransition(new Transition(() -> requestShoot.getAsBoolean(), shooting));
        flowerPrep.addTransition(new Transition(
                () -> !requestPTO.getAsBoolean() && requestFlower.getAsBoolean(), flowerTaking));
        flowerPrep.addTransition(new Transition(() -> !requestPTO.getAsBoolean(), neutral));

        // Shot complete: resume flower if still held, otherwise return to neutral.
        shooting.addTransition(new Transition(
                () -> !requestShoot.getAsBoolean() && requestFlower.getAsBoolean(), flowerTaking));
        shooting.addTransition(new Transition(() -> !requestShoot.getAsBoolean(), neutral));

        states.addState(init, wait, neutral, intaking, flowerTaking, reject, prep, flowerPrep, shooting);
        return states;
    }

    private void prepareFlowerForShot() {
        motor.setPower(0);
        flower.setState(Flowertake.STATE.SHOOTING);
    }

    private void neutralPosition() {
        pivot.setState(Pivot.STATE.UP);
        flower.setState(Flowertake.STATE.UP);
        motor.setPower(0);
    }

    public void stop() {
        motor.setPower(0);
        motor.update();
    }

    public void init() {
        init(true);
    }
    public void init(boolean tele) {
        state.start(tele ? 1 : 0);
    }

    public void start() {
        startBool = true;
    }

    @Override
    public void update() {
        state.run();
        super.update();
    }

    @Override
    protected void updateCall() {
    }

    //TODO: flags,

    public String currentState() {
        return state.currentState();
    }

    // FLAGS
    public void bindIntake(BooleanSupplier f) {
        requestIntake = f;
    }
    public void bindFlower(BooleanSupplier f) {
        requestFlower = f;
    }
    public void bindReject(BooleanSupplier f) {
        requestReject = f;
    }
    public void bindPTO(BooleanSupplier f) {
        requestPTO = f;
    }
    public void bindShoot(BooleanSupplier f) {
        requestShoot = f;
    }

    // MANUAL FLAGS
    public void intakeOn() {
        bindIntake(() -> true);
    }
    public void intakeOff() {
        bindIntake(() -> false);
    }
    public void flowerOn() {
        bindFlower(() -> true);
    }
    public void flowerOff() {
        bindFlower(() -> false);
    }
    public void rejectOn() {
        bindReject(() -> true);
    }
    public void rejectOff() {
        bindReject(() -> false);
    }
    public void PTO_ON() {
        bindPTO(() -> true);
    }
    public void PTO_OFF() {
        bindPTO(() -> false);
    }
    public void shootOn() {
        bindShoot(() -> true);
    }
    public void shootOff() {
        bindShoot(() -> false);
    }

    // STATE FLAGS
    public boolean isIntaking() {
        return "INTAKING".equals(currentState()) || "FLOWER".equals(currentState());
    }
    public boolean isFlowerDeployed() {
        return flower.getState() == Flowertake.STATE.ENGAGED;
    }
    public boolean isDisengaged() {
        return pivot.getState() == Pivot.STATE.UP;
    }
    public boolean isShooting() {
        return "SHOOTING".equals(currentState());
    }
}


class IntakeMotor extends Feature {

    private final nMotor m;
    public IntakeMotor (HardwareMap map) {
        super("intake motor", new ArrayList<>());

        m = new nMotor(RobotConstants.intake.motor.NAME, map);
        hw.add(m);
    }

    @Override
    protected void updateCall() {

    }

    public void setPower(double n) {
        m.setPower(Utils.minMaxClip(n, -1, 1));
    }

    public double getPower() {
        return m.getPower();
    }
}