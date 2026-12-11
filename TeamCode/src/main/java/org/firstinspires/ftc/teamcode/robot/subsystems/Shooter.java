package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.statemachine.BaseState;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.StateMachine;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.Transition;
import org.firstinspires.ftc.teamcode.juniperlib.templates.Subsystem;

import org.firstinspires.ftc.teamcode.robot.RobotConstants.shooting;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;

public class Shooter extends Subsystem {

    private StateMachine state;

    private Blocker blocker;
    private Flywheel flywheel;
    private Turret turret;
    private Pose robotPose, goalPose;

    private boolean startBool, track;
    private BooleanSupplier requestShot = () -> false;
    private BooleanSupplier requestPrep = () -> false;
    public Shooter (HardwareMap map) {
        super("shooter", new ArrayList<>());

        blocker = new Blocker(map);
        flywheel = new Flywheel(map);
        turret = new Turret(map);

        features.add(blocker);
        features.add(flywheel);
        features.add(turret);
        startBool = false;
        track = false;

        state = createStates();
    }

    private StateMachine createStates() {
        StateMachine states = new StateMachine();

        BaseState init, wait, neutral, shooting;

        init = new BaseState("init")
                .setEntry(() -> blocker.setState(Blocker.STATE.ENGAGED))
                .setExit(() -> track = true);

        wait = new BaseState("waiting").setExit(() -> track = true);

        neutral = new BaseState("neutral")
                .setEntry(() -> blocker.setState(Blocker.STATE.ENGAGED));

        shooting = new BaseState("shooting")
                .setEntry(() -> blocker.setState(Blocker.STATE.DISENGAGED));

        init.addTransition(new Transition(() -> startBool, neutral));

        wait.addTransition(new Transition(() -> startBool, neutral));
        neutral.addTransition(new Transition(() -> requestShot.getAsBoolean(), shooting));
        shooting.addTransition(new Transition(() -> !requestShot.getAsBoolean(), neutral));

        states.addState(init, wait, neutral, shooting);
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

    @Override
    public void update() {
        state.run();
        flywheel.setTarget(requestPrep.getAsBoolean() || requestShot.getAsBoolean()
                ? shooting.FLYWHEEL_RPM : 0);
        super.update();
    }

    @Override
    protected void updateCall() {
        if (track && robotPose != null && goalPose != null) {
            turret.aimAt(robotPose.x(), robotPose.y(), robotPose.heading(), goalPose.x(), goalPose.y());
        }
    }

    public void bindPrep(BooleanSupplier request) {
        requestPrep = request;
    }

    public void stop() {
        flywheel.stop();
        blocker.setState(Blocker.STATE.ENGAGED);
    }

    public String currentState() {
        return state.currentState();
    }

    // FLAGS
    public void bindShoot(BooleanSupplier f) {
        requestShot = f;
    }
    public void forceShot() {
        bindShoot(() -> true);
    } // VERY RARELY USE - will not close blcoker
    public void forceBlock() {
        bindShoot(() -> false);
    } // end of auto use case

    public void toggleTrack() {
        track = !track;
    }
    public void forceTrack() {
        track = true;
    }
    public void turnOffTrack() {
        track = false;
    }

    public void updatePoses(Pose r, Pose g) {
        this.robotPose = r;
        this.goalPose = g;
    }
    public void updateRPose(Pose r) {
        updatePoses(r, goalPose);
    }
    public void updateGPose(Pose g) {
        updatePoses(robotPose, g);
    }
}
