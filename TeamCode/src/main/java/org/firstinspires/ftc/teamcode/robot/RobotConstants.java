package org.firstinspires.ftc.teamcode.robot;

public class RobotConstants {
    public static void requireServoCalibration(String name, double... positions) {
        for (double position : positions) {
            if (!(position >= 0.0 && position <= 1.0)) {
                throw new IllegalArgumentException("Set the " + name + " servo endpoints in RobotConstants.");
            }
        }
    }


    public class intake {
        public class pivot {
            public static final String LEFT_SERVO = "p1";
            public static final String RIGHT_SERVO = "p2";
            public static final double LEFT_UP = 0.53;
            public static final double RIGHT_UP = 0.47;
            public static final double LEFT_DOWN = Double.NaN;
            public static final double RIGHT_DOWN = Double.NaN;
        }

        public class flower {
            public static final String SERVO = "flowertake";
            public static final double UP = Double.NaN;
            public static final double INIT = Double.NaN;
            public static final double INTAKING = Double.NaN;
            public static final double ENGAGED = Double.NaN;
            public static final double SHOOTING = Double.NaN;
        }

        public class motor {
            public static final String NAME = "in";
            public static final double INTAKE_SPEED = 1.0;
            public static final double SHOOTING_SPEED = 0.8;
        }
    }

    public static final class turret {
        public static final String LEFT_SERVO = "servo";
        public static final String RIGHT_SERVO = "servo1";
        public static final double FRONT = 0.40;
        public static final double RIGHT = 0.65;
        public static final double BACK = 0.91;
        public static final double LEFT = 0.14;
    }

    public static final class teleOp {
        public static final double START_X = 8.0;
        public static final double START_Y = 8.0;
        public static final double START_HEADING_DEGREES = 90.0;
    }

    public static final class shooting {
        public static final String FLYWHEEL_MOTOR = "shooter";
        public static final double FLYWHEEL_RPM = 3000.0;
        public static final double FLYWHEEL_GEAR_RATIO = 29.0 / 45.0;
        public static final long PREP_MS = 500;
        public static final long SHOOT_MS = 750;
        public static final double FIRST_GOAL_X = 57.03;
        public static final double SECOND_GOAL_X = 86.97;
        public static final double GOAL_Y = 54.20;
        public static final double OFFSET_STEP = 0.5;
    }

    public class transfer {
        public static final String MOTOR_NAME = "transfer";
        public static final double CURRENT_ALERT_AMPS = 8.0;
        public static final double NEUTRAL_POWER = 0.2;
        public static final double INTAKE_POWER = 1.0;
        public static final double REJECT_POWER = -1.0;
        public static final double SHOOT_POWER = 0.8;
        public class pto {
            public static final String SERVO = "pto";
            public static final double ENGAGED = Double.NaN;
            public static final double DISENGAGED = Double.NaN;
        }
    }
}
