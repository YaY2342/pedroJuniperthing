package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.statemachine.BaseState;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.StateMachine;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.Transition;
import org.firstinspires.ftc.teamcode.juniperlib.templates.Subsystem;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;

public class Shooter extends Subsystem {

    private StateMachine state;

    private Blocker blocker;
    private Flywheel flywheel;
    private Turret turret;
    private Pose robotPose, goalPose;

    private boolean startBool, track;
    private BooleanSupplier requestShot;
    public Shooter (HardwareMap map) {
        super("shooter", new ArrayList<>());

        blocker = new Blocker(map);
        flywheel = new Flywheel(map);
        turret = new Turret(map);

        startBool = false;
        track = false;

        state = createStates();
    }

    private StateMachine createStates() {
        StateMachine states = new StateMachine();

        BaseState init, neutral, shooting;

        init = new BaseState("init")
                .setEntry(() -> blocker.setState(Blocker.STATE.ENGAGED))
                .setExit(() -> track = true);

        neutral = new BaseState("neutral")
                .setEntry(() -> blocker.setState(Blocker.STATE.ENGAGED));

        shooting = new BaseState("shooting")
                .setEntry(() -> blocker.setState(Blocker.STATE.DISENGAGED));

        init.addTransition(new Transition(() -> startBool, neutral));

        neutral.addTransition(new Transition(requestShot, shooting));
        shooting.addTransition(new Transition(() -> !requestShot.getAsBoolean(), neutral));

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

        if (track) {
            double dx = goalPose.x() - robotPose.x();
            double dy = goalPose.y() - robotPose.y();
            double distance = Math.hypot(dx, dy);

            if (distance > 0) {
                double offset = Math.toDegrees(Math.atan2(dy, dx) - robotPose.heading()) - 90;
                double turretAngle = ((offset % 360) + 360) % 360;
                turret.setTargetAngle(turretAngle);
            }

            flywheel.setTarget(3000); //TODO: interplut
        } else {
            turret.setTargetAngle(270); //TODO: this is forward, fix if we change to axon
        }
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
