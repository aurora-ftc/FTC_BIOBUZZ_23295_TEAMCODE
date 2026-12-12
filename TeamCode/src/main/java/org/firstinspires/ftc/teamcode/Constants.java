package org.firstinspires.ftc.teamcode;


import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.controllers.Controller;
import com.pedropathing.math.Pose;

import dev.frozenmilk.sinister.loading.Pinned;

@Configurable
@Pinned
public class Constants {
    public static final boolean DEBUG = false;
    public static final double MAX_DRIVE_SPEED = 1.0;
    public static final double FLYWHEEL_TARGET_RPM = 3461;

    public static final class GoalPoses {
        public static final Pose RED_UP = new Pose(57.70, 51.15);
        public static final Pose RED_DOWN = new Pose(57.70, 88.15);
        public static final Pose BLUE_UP = new Pose(83.93, 90.19);
        public static final Pose BLUE_DOWN = new Pose(84.24, 52.51);
    }
    
    public static final class HWNames {
        public static final String FL_MOTOR = "front_left";
        public static final String FR_MOTOR = "front_right";
        public static final String BL_MOTOR = "back_left";
        public static final String BR_MOTOR = "back_right";
        public static final String ODO = "odo";
        public static final String INTAKE_MOTOR = "intake";
        public static final String LAUNCHER_RIGHT_MOTOR = "launcher_pollen";
        public static final String LAUNCHER_LEFT_MOTOR = "launcher_nectar";
        public static final String AGITATOR_LEFT = "agitator_left";
        public static final String AGITATOR_RIGHT = "agitator_right";
        public static final String GATE_SERVO = "wall_servo";
        public static final String TRANSFER_MOTOR = "shooter";
    }

    @Configurable
    public static class PID {
        @Configurable
        public static class RightFlywheel {
            public static double kP = 0.001;//5.0;
            public static double kI = 0;//0.001;
            public static double kD = 0;//0.000001;//0.3;
            public static double kS = 0;//0.03;
            public static double kV = 0.000188;//0.00015;
            public static Controller PID_CONTROLLER = Controller.sum(
                    Controller.pid(kP, kI, kD),
                    Controller.proportionalFeedforward(kV),
                    Controller.staticFeedforward(kS));
        }
        @Configurable
        public static class LeftFlywheel {
            public static double kP = 0.001;//5.0;
            public static double kI = 0;//0.001;
            public static double kD = 0;//0.000001;//0.3;
            public static double kS = 0;//0.03;
            public static double kV = 0.000188;//0.00015;
            public static Controller PID_CONTROLLER = Controller.sum(
                    Controller.pid(kP, kI, kD),
                    Controller.proportionalFeedforward(kV),
                    Controller.staticFeedforward(kS));
        }
        @Configurable
        public static class Drive {
            public static double kP = 0;//5.0;
            public static double kI = 0;//0.001;
            public static double kD = 0;//0.000001;//0.3;
            public static Controller PID_CONTROLLER = Controller.pid(kP, kI, kD);
        }
    }
}
