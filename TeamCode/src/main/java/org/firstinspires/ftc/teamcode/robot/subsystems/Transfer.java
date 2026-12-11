package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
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

public class Transfer extends Subsystem {

    private StateMachine state;

    private PTO pto;
    private TransferMotor motor;

    private boolean startBool;
    private BooleanSupplier requestPTO = () -> false;
    private BooleanSupplier requestShoot = () -> false;
    private BooleanSupplier requestReject = () -> false;
    private BooleanSupplier requestIntake = () -> false;
    private boolean intakeTripped;
    public Transfer (HardwareMap map) {
        super("transfer", new ArrayList<>());

        pto = new PTO(map);
        motor = new TransferMotor(map);

        features.add(pto);
        features.add(motor);
        startBool = false;

        state = createStates();
    }

    private StateMachine createStates() {
        StateMachine states = new StateMachine();

        BaseState init = new BaseState("INIT").setEntry(() -> {
            motor.setPower(0);
            pto.setState(PTO.STATE.DISENGAGED);
        });
        BaseState wait = new BaseState("WAITING FOR START");
        BaseState neutral = new BaseState("NEUTRAL").setEntry(() -> {
            pto.setState(PTO.STATE.DISENGAGED);
            motor.setPower(RobotConstants.transfer.NEUTRAL_POWER);
        });
        BaseState intaking = new BaseState("INTAKING")
                .setEntry(() -> motor.setPower(RobotConstants.transfer.INTAKE_POWER));
        BaseState reject = new BaseState("REJECT")
                .setEntry(() -> motor.setPower(RobotConstants.transfer.REJECT_POWER));
        BaseState prep = new BaseState("ENGAGE PTO").setEntry(() -> {
            motor.setPower(0);
            motor.update();
            pto.setState(PTO.STATE.ENGAGED);
        });
        BaseState shooting = new BaseState("SHOOTING")
                .setEntry(() -> motor.setPower(RobotConstants.transfer.SHOOT_POWER))
                .setExit(() -> {
                    motor.setPower(0);
                    motor.update();
                });

        init.addTransition(new Transition(() -> startBool, neutral));
        wait.addTransition(new Transition(() -> startBool, neutral));
        neutral.addTransition(new Transition(() -> requestPTO.getAsBoolean(), prep));
        neutral.addTransition(new Transition(() -> requestReject.getAsBoolean(), reject));
        neutral.addTransition(new Transition(
                () -> requestIntake.getAsBoolean() && !intakeTripped, intaking));
        intaking.addTransition(new Transition(() -> {
            if (motor.aboveCurrentAlert()) {
                intakeTripped = true;
            }
            return intakeTripped || !requestIntake.getAsBoolean();
        }, neutral));
        reject.addTransition(new Transition(() -> !requestReject.getAsBoolean(), neutral));
        prep.addTransition(new Transition(() -> requestShoot.getAsBoolean(), shooting));
        prep.addTransition(new Transition(() -> !requestPTO.getAsBoolean(), neutral));
        shooting.addTransition(new Transition(() -> !requestShoot.getAsBoolean(), neutral));

        states.addState(init, wait, neutral, intaking, reject, prep, shooting);
        return states;
    }

    public void init() {
        init(false);
    }

    public void init(boolean teleOp) {
        state.start(teleOp ? 1 : 0);
    }
    public void start() {
        startBool = true;
    }

    public void stop() {
        motor.setPower(0);
        motor.update();
        pto.setState(PTO.STATE.DISENGAGED);
    }

    @Override
    public void update() {
        if (!requestIntake.getAsBoolean()) {
            intakeTripped = false;
        }
        state.run();
        super.update();
    }

    @Override
    protected void updateCall() {
    }

    public void bindIntake(BooleanSupplier request) {
        requestIntake = request;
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
        return "SHOOTING".equals(currentState());
    }
}

class TransferMotor extends Feature {
    private final nMotor m;

    public TransferMotor (HardwareMap map) {
        super("transfer motor", new ArrayList<>());

        m = new nMotor(RobotConstants.transfer.MOTOR_NAME, map);
        m.setCurrentUnit(CurrentUnit.AMPS);
        m.setCurrentAlert(RobotConstants.transfer.CURRENT_ALERT_AMPS);
        hw.add(m);
    }

    @Override
    protected void updateCall() {

    }

    public void setPower(double n) {
        m.setPower(Utils.minMaxClip(n, -1, 1));
    }

    public boolean aboveCurrentAlert() {
        return m.aboveCurrentAlert();
    }
}