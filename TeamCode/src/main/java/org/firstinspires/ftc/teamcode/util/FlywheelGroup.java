package org.firstinspires.ftc.teamcode.util;

import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.subsystems.Flywheel;

public class FlywheelGroup {
    private final Flywheel[] flywheels;

    public FlywheelGroup(Flywheel... flywheels) {
        this.flywheels = flywheels;
    }

    public void init(HardwareMap hwMap) {
        for (Flywheel flywheel : flywheels) {
            flywheel.init(hwMap);
        }
    }

    public void on() {
        for (Flywheel flywheel : flywheels) {
            flywheel.on();
        }
    }

    public void off() {
        for (Flywheel flywheel : flywheels) {
            flywheel.off();
        }
    }

    public void toggle() {
        for (Flywheel flywheel : flywheels) {
            flywheel.toggle();
        }
    }

    public void periodic() {
        for (Flywheel flywheel : flywheels) {
            flywheel.periodic();
        }
    }

    public void setTarget(double target) {
        for (Flywheel flywheel : flywheels) {
            flywheel.setTarget(target);
        }
    }

    public boolean withinTolerance() {
        for (Flywheel flywheel : flywheels) {
            if (!flywheel.withinTolerance()) return false;
        }
        return true;
    }

    public Command spinUp() {
        return Command.build()
                .setStart(this::on)
                .setDone(this::withinTolerance);
    }

    public Command cutPower() {
        return instant(this::off);
    }
}
