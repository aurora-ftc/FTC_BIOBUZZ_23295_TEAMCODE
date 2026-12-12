package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class Turret {
    private Servo turret;
    private Pose targetGoal;
    private boolean autoAimOn = false;

    private static final double MAX_SWEEP_DEGREES = 317.0 * 22.0 / 55.0; //(servo sweep deg) * (gear ratio)
    private static final double OFFSET_X = -1.5; // Inches (forward is positive)
    private static final double OFFSET_Y = 0; // Inches (left is positive)
    private static final double FORWARD = 0.5; // Inches (left is positive)

    public void init(HardwareMap hwMap) {
        turret = hwMap.get(Servo.class, "turret");
        setAutoAimOff();
    }

    public void setTarget(Pose target) {
        this.targetGoal = target;
    }

    public void update(Pose currentPose) {
        if (autoAimOn) {
            double pos = calcServoPos(targetGoal, currentPose);
            turret.setPosition(pos);
        } else {
            turret.setPosition(0.50);
        }
    }

    public double getPosition() {
        return turret.getPosition();
    }

    public void setAutoAimOn() {
        autoAimOn = true;
    }

    public void setAutoAimOff() {
        autoAimOn = false;
    }

    public boolean getAutoAimOn() {
        return autoAimOn;
    }

    public void toggleAutoAim() {
        autoAimOn = !autoAimOn;
    }

    public static double calcServoPos(Pose target, Pose current) {
        double heading = AngleUnit.normalizeRadians(current.heading() - Math.PI);
        double cos = Math.cos(heading);
        double sin = Math.sin(heading);

        // Use heading and offsets to find X position of turrets
        double turretX = current.x() + (OFFSET_X * cos - OFFSET_Y * sin);
        double turretY = current.y() + (OFFSET_X * sin + OFFSET_Y * cos);

        // Calculate offsets with those positions
        double dX = target.x() - turretX;
        double dY = target.y() - turretY;

        double dTheta = Math.toDegrees(Math.atan2(dY, dX) - heading);

        double wrappedDeg = AngleUnit.normalizeDegrees(dTheta);
        double clampedDeg = Range.clip(wrappedDeg, -MAX_SWEEP_DEGREES / 2.0, MAX_SWEEP_DEGREES / 2.0);
        return Range.clip(FORWARD + (clampedDeg / MAX_SWEEP_DEGREES), 0.02, 0.98);
    }

    public Command trackGoal(Follower follower) {
        return Command.build()
                .setExecute(() -> update(follower.pose()))
                .requiring(turret);
    }
}
