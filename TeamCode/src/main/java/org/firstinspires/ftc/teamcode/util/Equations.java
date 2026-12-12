package org.firstinspires.ftc.teamcode.util;

public class Equations {
    public static double smoothDrive(double input) {
        return 0.3 * Math.tan(input * 1.2792);
    }
}
