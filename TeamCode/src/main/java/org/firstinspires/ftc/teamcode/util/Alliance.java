package org.firstinspires.ftc.teamcode.util;

import static org.firstinspires.ftc.teamcode.Constants.GoalPoses.*;

import com.pedropathing.math.Pose;

public enum Alliance {
    RED,
    BLUE;

    public static Pose getGoalUp(Alliance alliance) {
        return alliance == Alliance.RED
                ? RED_UP
                : BLUE_UP;
    }

    public static Pose getGoalDown(Alliance alliance) {
        return alliance == Alliance.RED
                ? RED_DOWN
                : BLUE_DOWN;
    }

    public static Pose getCornerPose(Alliance alliance) {
        return alliance == Alliance.RED
                ? new Pose(10.5, 10.5, Math.toRadians(270)) // Bottom Left Corner
                : new Pose(131, 131, Math.toRadians(90)); // Top Right Corner
    }

}