package org.firstinspires.ftc.teamcode.opmodes;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.juniperlib.statemachine.StateMachine;
import org.firstinspires.ftc.teamcode.robot.subsystems.Blocker;
import org.firstinspires.ftc.teamcode.robot.subsystems.Flywheel;
import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.Transfer;
import org.firstinspires.ftc.teamcode.robot.subsystems.Turret;

@Autonomous
public class three_tip extends OpMode {

    private StateMachine fsm;
    private Intake in;
    private Transfer tr;
    private Flywheel shooter;
    private Turret turret;
    private Blocker blocker;

    @Override
    public void init() {

    }

    public StateMachine createFSM() {
        StateMachine states = new StateMachine();

        return new StateMachine();
    }

    @Override
    public void loop() {

    }
}

class ThreeTipPaths {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56.8511, 8, 90);
    private final Pose firstflower = poseFactory.of(16.1672, 47.4051, 180);
    private final Pose firstflowerControl1 = poseFactory.of(57.0531, 45.2821, 0);
    private final Pose firstflowerintakeStart = poseFactory.of(16.1672, 47.4051, 180);
    private final Pose firstflowerintake = poseFactory.of(7.4083, 46.9793, 180);
    private final Pose secondhalfflowerout = poseFactory.of(46.5327, 126.2284, 87.9988);
    private final Pose secondhalffloweroutControl1 = poseFactory.of(42.1812, 52.9989, 0);
    private final Pose secondhalffloweroutControl2 = poseFactory.of(24.4166, 107.6464, 0);
    private final Pose secondhalffloweroutControl3 = poseFactory.of(45.1301, 86.0866, 0);
    private final Pose secondhalffloweroutSegment1Start = poseFactory.of(46.5327, 126.2284, 180);
    private final Pose secondhalffloweroutSegment1End = poseFactory.of(46.5327, 126.2284, 90);
    private final Pose intakesecondflowerStart = poseFactory.of(46.5327, 126.2284, 90);
    private final Pose intakesecondflower = poseFactory.of(46.5398, 134.5004, 90);
    private final Pose reversesecondflower = poseFactory.of(46.5136, 127.2548, 89.7929);
    private final Pose partnerpreloadpush = poseFactory.of(8.9913, 103.4131, -96.1333);
    private final Pose partnerpreloadpushControl1 = poseFactory.of(12.3109, 134.3047, 0);
    private final Pose partnerpreloadpushSegment1Start = poseFactory.of(8.9913, 103.4131, 90);
    private final Pose partnerpreloadpushSegment1End = poseFactory.of(8.9913, 103.4131, 180);
    private final Pose firstsideStart = poseFactory.of(8.9913, 103.4131, 270);
    private final Pose firstside = poseFactory.of(56.6521, 7.8847, 180);
    private final Pose firstsideControl1 = poseFactory.of(18.4433, 43.5534, 0);
    private final Pose gardenStart = poseFactory.of(56.6521, 7.8847, 180);
    private final Pose garden = poseFactory.of(9.5269, 7.858, 180);
    private final Pose gardenshoot = poseFactory.of(57.1048, 7.5297, 180);
    private final Pose park = poseFactory.of(8.345, 96.4234, 91.3069);
    private final Pose parkControl1 = poseFactory.of(9.9774, 24.8694, 0);
    private final Pose parkSegment1Start = poseFactory.of(8.345, 96.4234, 180);
    private final Pose parkSegment1End = poseFactory.of(8.345, 96.4234, 135);

    public Path firstflower() {
        return Paths.curve(start, firstflowerControl1, firstflower).linear(start, firstflower);
    }

    public Path firstflowerintake() {
        return Paths.line(firstflowerintakeStart, firstflowerintake).linear(firstflowerintakeStart, firstflowerintake);
    }

    public Path secondhalfflowerout() {
        return Paths.curve(firstflowerintake, secondhalffloweroutControl1, secondhalffloweroutControl2, secondhalffloweroutControl3, secondhalfflowerout).heading(Interpolator.piecewise().until(0.3486, Interpolator.linear(secondhalffloweroutSegment1Start, secondhalffloweroutSegment1End)).until(1, Interpolator.tangent));
    }

    public Path intakesecondflower() {
        return Paths.line(intakesecondflowerStart, intakesecondflower).linear(intakesecondflowerStart, intakesecondflower);
    }

    public Path reversesecondflower() {
        return Paths.line(intakesecondflower, reversesecondflower).reverseTangent();
    }

    public Path partnerpreloadpush() {
        return Paths.curve(reversesecondflower, partnerpreloadpushControl1, partnerpreloadpush).heading(Interpolator.piecewise().until(0.3204, Interpolator.linear(partnerpreloadpushSegment1Start, partnerpreloadpushSegment1End)).until(1, Interpolator.tangent));
    }

    public Path firstside() {
        return Paths.curve(firstsideStart, firstsideControl1, firstside).linear(firstsideStart, firstside);
    }

    public Path garden() {
        return Paths.line(gardenStart, garden).linear(gardenStart, garden);
    }

    public Path gardenshoot() {
        return Paths.line(garden, gardenshoot).constant(gardenshoot);
    }

    public Path park() {
        return Paths.curve(gardenshoot, parkControl1, park).heading(Interpolator.piecewise().until(0.0951, Interpolator.linear(parkSegment1Start, parkSegment1End)).until(1, Interpolator.tangent));
    }
}
