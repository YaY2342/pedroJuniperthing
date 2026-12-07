package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.statemachine.BaseState;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.StateMachine;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.Transition;
import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.juniperlib.templates.Subsystem;
import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;
import org.firstinspires.ftc.teamcode.juniperlib.wrappers.nMotor;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;

public class Intake extends Subsystem {
    private StateMachine state;

    private Pivot pivot;
    private Flowertake flower;
    private IntakeMotor motor;

    private final long SHOOTING_TIME = (long) 0.0, PTO_TIME = (long) 0.0; //TODO: set constant
    private boolean startBool;
    private BooleanSupplier requestIntake, requestFlower, requestReject, requestPTO, requestShoot;
    public Intake (HardwareMap map) {
        super("intake", new ArrayList<>());

        pivot = new Pivot(map);
        flower = new Flowertake(map);
        motor = new IntakeMotor(map);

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

        //TODO:
        //  - INIT (init position, etc etc)
        //  - DISENGAGED (intake not running, up position, flower up)
        //  - ENGAGED (pivot down, intake running, flower up)
        //  - FLOWER (engaged but with flower down)
        //  - REJECT (pivot down, intake reversed, flower up)
        //  - ENGAGE PTO (intake off, pivot up)
        //  - SHOOTING (pivot up, intake on at transfer speed)

        BaseState init, wait, disengaged, engaged, flower_take, reject, engage_pto, engage_pto_flower, shooting, shooting_done;

        init = new BaseState("INIT")
                .setEntry(() -> {
                    pivot.setState(Pivot.STATE.UP);
                    flower.setState(Flowertake.STATE.UP);
                    motor.setPower(0);
                });

        wait = new BaseState("WAITING FOR START")
                .setExit(() -> {
                    pivot.setState(Pivot.STATE.UP);
                    flower.setState(Flowertake.STATE.UP);
                    motor.setPower(0);
                });

        disengaged = new BaseState("DISENGAGED")
                .setEntry(() -> {
                    pivot.setState(Pivot.STATE.UP);
                    flower.setState(Flowertake.STATE.UP);
                    motor.setPower(0);
                });

        engaged = new BaseState("ENGAGED")
                .setEntry(() -> {
                    pivot.setState(Pivot.STATE.DOWN);
                    flower.setState(Flowertake.STATE.UP);
                    motor.setPower(IntakeMotor.INTAKE_SPEED);
                });

        flower_take = new BaseState("FLOWER")
                .setEntry(() -> {
                    flower.setState(Flowertake.STATE.DOWN);
                })
                .setExit(() -> {
                    flower.setState(Flowertake.STATE.UP);
                });

        reject = new BaseState("REJECT")
                .setEntry(() -> {
                    pivot.setState(Pivot.STATE.UP);
                    flower.setState(Flowertake.STATE.UP);
                    motor.setPower(-1 * IntakeMotor.INTAKE_SPEED);
                });

        engage_pto = new BaseState("PTO PREP")
                .setEntry(() -> {
                    pivot.setState(Pivot.STATE.INIT);
                    flower.setState(Flowertake.STATE.INIT);
                    motor.setPower(0);
                })
                .setMinTimeMS(PTO_TIME);

        engage_pto_flower = new BaseState("PTO FLOWER")
                .setEntry(() -> {
                    motor.setPower(0);
                })
                .setMinTimeMS(PTO_TIME);

        shooting = new BaseState("SHOOTING")
                .setEntry(() -> {
                    motor.setPower(IntakeMotor.SHOOT_SPEED);
                })
                .setExit(() -> {
                    motor.setPower(0);
                })
                .setMinTimeMS((long) SHOOTING_TIME);

        shooting_done = new BaseState("DISENGAGE PTO")
                .setMinTimeMS(PTO_TIME)
                .setMaxTimeMS(PTO_TIME);

        // STARTING TRANSITIONS, going into disengage
        init.addTransition(new Transition(() -> startBool, disengaged));
        wait.addTransition(new Transition(() -> startBool, disengaged));

        // FORCE A REJECTION
        disengaged.addTransition(new Transition(requestReject, reject));
        engaged.addTransition(new Transition(requestReject, reject));
        reject.addTransition(new Transition(() -> !requestReject.getAsBoolean(), disengaged));

        // intake -> flower pathway
        disengaged.addTransition(new Transition(requestIntake, engaged));
        engaged.addTransition(new Transition(requestFlower, flower_take));
        flower_take.addTransition(new Transition(requestPTO, engage_pto_flower));
        flower_take.addTransition(new Transition(() -> !requestFlower.getAsBoolean(), engaged));
        engaged.addTransition(new Transition(() -> !requestIntake.getAsBoolean(), disengaged));

        // shooting
        engage_pto.addTransition(new Transition(requestShoot, shooting));
        engage_pto_flower.addTransition(new Transition(requestShoot, shooting));
        shooting.addTransition(new Transition(() -> !requestShoot.getAsBoolean(), shooting_done));
        shooting_done
                .setFallbackState(disengaged)
                .addTransition(new Transition(requestFlower, flower_take));


        states.addState(init, wait, disengaged, engaged, flower_take, reject, engage_pto, engage_pto_flower, shooting, shooting_done);

        return states;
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
    protected void updateCall() {
        state.run();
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
        return motor.getPower() == IntakeMotor.INTAKE_SPEED && (
                    state.currentState().equals("SHOOTING") ||
                            state.currentState().equals("FLOWER")
                );
    }
    public boolean isFlowerDeployed() {
        return flower.getState() == Flowertake.STATE.DOWN;
    }
    public boolean isDisengaged() {
        return pivot.getState() == Pivot.STATE.UP;
    }
    public boolean isShooting() {
        return motor.getPower() == IntakeMotor.SHOOT_SPEED && state.currentState().equals("SHOOTING");
    }
}


class IntakeMotor extends Feature {

    private nMotor m;
    public static final double INTAKE_SPEED = 0.0, SHOOT_SPEED = 0.0; //TODO: link to constants
    public IntakeMotor (HardwareMap map) {
        super("intake motor", new ArrayList<>());

        //TODO: m = new nMotor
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