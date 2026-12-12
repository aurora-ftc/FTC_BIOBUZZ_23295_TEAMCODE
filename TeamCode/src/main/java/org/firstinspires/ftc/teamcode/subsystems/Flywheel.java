package org.firstinspires.ftc.teamcode.subsystems;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.controllers.Controller;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Flywheel {
    private DcMotorEx flywheel;
    private final String motorName;
    private final DcMotorEx.Direction direction;
    private Controller pid;
    private double target;
    private boolean flywheelPowered;

    public Flywheel(Controller pid, String motorName, DcMotorEx.Direction direction) {
        this.pid = pid;
        this.motorName = motorName;
        setTarget(0);
        flywheelPowered = false;
        this.direction = direction;
    }

    public void init(HardwareMap hwMap) {
        pid.reset();

        flywheel = hwMap.get(DcMotorEx.class, motorName);
        flywheel.setDirection(direction);

        flywheel.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        flywheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);

        flywheel.setPower(0.0);
    }

    public void setPIDController(Controller pid) {
        this.pid = pid;
    }

    public Controller getPIDController() {
        return pid;
    }

    public void on() {
        flywheelPowered = true;
    }

    public void off() {
        flywheelPowered = false;
        flywheel.setPower(0.0);
    }

    public void toggle() {
        if (flywheelPowered)
            off();
        else
            on();
    }

    public double getRPM() {
        return flywheel.getVelocity() * 60.0 / 28.0;
    }

    public double getTarget() {
        return target;
    }

    public double getPower() {
        return pid.calculate(target, target - getRPM(), 0);
    }

    public void periodic() {
        if (!flywheelPowered) return;
        flywheel.setPower(getPower());
    }

    public void setTarget(double target) {
        this.target = target;
    }

    public boolean withinTolerance() {
        return Math.abs(target - getRPM()) < 30;
    }

    public Command spinUp() {
        return Command.build()
                .setStart(this::on)
                .setDone(this::withinTolerance)
                .requiring(flywheel);
    }

    public Command reverseLock() {
        flywheelPowered = false;
        return instant(() -> flywheel.setPower(-0.3));
    }

    public Command reverseLockOff() {
        flywheelPowered = true;
        return instant(() -> flywheel.setPower(0));

    }

    public Command cutPower() {
        return instant(this::off).requiring(flywheel);
    }

}
