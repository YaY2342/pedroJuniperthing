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

public class Transfer extends Subsystem {

    private StateMachine state;

    private PTO pto;
    private TransferMotor motor;

    private boolean startBool;
    private BooleanSupplier requestPTO, requestShoot, requestReject;
    public Transfer (HardwareMap map) {
        super("transfer", new ArrayList<>());

        pto = new PTO(map);
        motor = new TransferMotor(map);

        startBool = false;

        state = createStates();
    }

    private StateMachine createStates() {
        StateMachine states = new StateMachine();

        //TODO:
        //  - INIT (not running, not engaged)
        //  - NEUTRAL (running at intake speed, pto disengaged)
        //  - ENGAGE PTO (running at intake speed, pto engaged)
        //  - SHOOTING (running at shoot speed, pto engaged)
        //  - REJECT (running in reverse, pto disengaged)

        BaseState init, neutral, engage, shooting, reject;

        init = new BaseState("INIT")
                .setEntry(() -> {
                    pto.setState(PTO.STATE.DISENGAGED);
                    motor.setPower(0);
                });

        neutral = new BaseState("NEUTRAL")
                .setEntry(() -> {
                    pto.setState(PTO.STATE.DISENGAGED);
                    motor.setPower(TransferMotor.INTAKE_SPEED);
                });

        engage = new BaseState("ENGAGE PTO")
                .setEntry(() -> {
                    pto.setState(PTO.STATE.ENGAGED);
                    motor.setPower(TransferMotor.INTAKE_SPEED);
                })
                .setMinTimeMS(Intake.PTO_TIME);

        shooting = new BaseState("SHOOTING")
                .setEntry(() -> {
                    motor.setPower(TransferMotor.SHOOT_SPEED);
                })
                .setMinTimeMS(Intake.SHOOTING_TIME);

        reject = new BaseState("REJECT")
                .setEntry(() -> motor.setPower(-1 * TransferMotor.INTAKE_SPEED));

        // START
        init.addTransition(new Transition(() -> startBool, neutral));

        // REJECT
        neutral.addTransition(new Transition(requestReject, reject));
        reject.addTransition(new Transition(() -> !requestReject.getAsBoolean(), neutral));

        // SHOOTING CYCLE
        neutral.addTransition(new Transition(requestPTO, engage));
        engage.addTransition(new Transition(requestShoot, shooting));
        shooting.addTransition(new Transition(() -> !requestShoot.getAsBoolean(), neutral));

        states.addState(init, neutral, engage, shooting, reject);

        return states;
    }

    public void init() {
        state.start();
    }
    public void start() {
        startBool = true;
    }

    @Override
    protected void updateCall() {
        state.run();
    }

    public String currentState() {
        return state.currentState();
    }

    // FLAGS
    public void bindPTO(BooleanSupplier f) {
        requestPTO = f;
    }
    public void bindShoot(BooleanSupplier f) {
        requestShoot = f;
    }
    public void bindReject(BooleanSupplier f) {
        requestReject = f;
    }

    // MANUAL FLAGS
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
    public void rejectOn() {
        bindReject(() -> true);
    }
    public void rejectOff() {
        bindReject(() -> false);
    }

    // STATE FLAGS
    public boolean isPTOEngaged() {
        return pto.getState() == PTO.STATE.ENGAGED;
    }
    public boolean isShooting() {
        return motor.getPower() == TransferMotor.SHOOT_SPEED && state.currentState().equals("SHOOTING");
    }
}

class TransferMotor extends Feature {
    private nMotor m;

    public static final double INTAKE_SPEED = 0.0, SHOOT_SPEED = 0.0; //TODO: link to constants
    public TransferMotor (HardwareMap map) {
        super("transfer motor", new ArrayList<>());

        //TODO: link name to constants
        m = new nMotor("transfer", map);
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