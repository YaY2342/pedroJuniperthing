package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;
<<<<<<< Updated upstream
import org.firstinspires.ftc.teamcode.juniperlib.wrappers.nServo;
=======
import org.firstinspires.ftc.teamcode.robot.RobotConstants.turret;
>>>>>>> Stashed changes

import java.util.ArrayList;

public class Turret extends Feature {
<<<<<<< Updated upstream
    private Servo left, right;
    private double targetAngle, currentAngle;
    public static final double zero = 0.03, posPerAngle = 0.27/90; //TODO: link to constants
=======
    // Unwrap the calibrated servo positions for interpolation through the PWM seam.
    private static final double[] QUADRANT_POSITIONS = {
            turret.FRONT, turret.RIGHT, turret.BACK, turret.LEFT + 1.0, turret.FRONT + 1.0
    };
>>>>>>> Stashed changes

    private final Servo left;
    private final Servo right;

    public Turret(HardwareMap map) {
        super("turret", new ArrayList<>());
<<<<<<< Updated upstream

        //TODO: link name to constants
        left = map.get(Servo.class, "turret1");
        right = map.get(Servo.class, "turret");
=======
        left = map.get(Servo.class, turret.LEFT_SERVO);
        right = map.get(Servo.class, turret.RIGHT_SERVO);
>>>>>>> Stashed changes
    }

    public void init(double targetAngle) {
        setTargetAngle(targetAngle);
<<<<<<< Updated upstream
        //TODO: double check that this is all thats needed for init
=======
>>>>>>> Stashed changes
    }

    @Override
    public void updateCall() {
        // Commands are applied when a target is set.
    }

    /** Aim clockwise from the robot's front, in degrees. */
    public void setTargetAngle(double angle) {
<<<<<<< Updated upstream
        targetAngle = angle;
        double targetPos = angleToPos(targetAngle);
        left.setPosition(targetPos);
        right.setPosition(targetPos);
    }

    public double posToAngle (double pos) {
        return 0.0; //TODO: implement!!
    }
    public double angleToPos (double angle) {
        return Utils.minMaxClip((zero + angle * posPerAngle), 0, 1);
=======
        double position = angleToPos(angle);
        left.setPosition(position);
        right.setPosition(position);
    }

    /** Aim at a field point using a robot heading in radians. Return the signed offset in degrees. */
    public double aimAt(double robotX, double robotY, double heading, double goalX, double goalY) {
        double dx = goalX - robotX;
        double dy = goalY - robotY;
        if (dx == 0 && dy == 0) {
            return Math.toDegrees(Utils.angleWrap(Math.toRadians(posToAngle(getPosition()))));
        }

        double bearing = Math.atan2(dy, dx);
        double clockwiseDegrees = Math.toDegrees(Utils.angleWrap(heading - bearing));
        setTargetAngle(clockwiseDegrees);
        return clockwiseDegrees;
>>>>>>> Stashed changes
    }

    /** Return the commanded position. The servo provides no angle feedback here. */
    public double getPosition() {
        return left.getPosition();
    }

    /** Convert a servo position to clockwise degrees in [0, 360). */
    public double posToAngle(double pos) {
        if (!(pos >= 0.0 && pos <= 1.0)) {
            throw new IllegalArgumentException("Servo position must be between 0 and 1");
        }
        double position = pos < turret.FRONT ? pos + 1.0 : pos;
        int segment = 0;
        while (segment < QUADRANT_POSITIONS.length - 2
                && position > QUADRANT_POSITIONS[segment + 1]) {
            segment++;
        }
        double start = QUADRANT_POSITIONS[segment];
        double end = QUADRANT_POSITIONS[segment + 1];
        return normalizeDegrees((segment + (position - start) / (end - start)) * 90.0);
    }

    /** Convert clockwise degrees from the front to a servo position in [0, 1). */
    public double angleToPos(double angle) {
        if (!Double.isFinite(angle)) {
            throw new IllegalArgumentException("Turret angle must be finite");
        }
        double quadrant = normalizeDegrees(angle) / 90.0;
        int segment = (int) quadrant;
        double fraction = quadrant - segment;
        double start = QUADRANT_POSITIONS[segment];
        double end = QUADRANT_POSITIONS[segment + 1];
        double position = start + fraction * (end - start);
        return position >= 1.0 ? position - 1.0 : position;
    }

    private static double normalizeDegrees(double angle) {
        double normalized = angle % 360.0;
        if (normalized < 0.0) {
            normalized += 360.0;
        }
        return normalized == 360.0 ? 0.0 : normalized;
    }
}
