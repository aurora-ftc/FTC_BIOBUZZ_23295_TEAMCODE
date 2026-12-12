package org.firstinspires.ftc.teamcode.teleop;

import com.bylazar.configurables.PanelsConfigurables;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Agitator;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Flywheel;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.AgitatorGroup;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.FlywheelGroup;

import static org.firstinspires.ftc.teamcode.Constants.DEBUG;
import static org.firstinspires.ftc.teamcode.Constants.MAX_DRIVE_SPEED;
import static org.firstinspires.ftc.teamcode.Constants.PID.*;
import static org.firstinspires.ftc.teamcode.Constants.HWNames.*;
import static org.firstinspires.ftc.teamcode.Constants.FLYWHEEL_TARGET_RPM;
import static org.firstinspires.ftc.teamcode.Constants.GoalPoses.*;
import static org.firstinspires.ftc.teamcode.util.Equations.smoothDrive;


public abstract class MainOpBase extends OpMode {
    private Follower follower;

    private Flywheel flywheelRight = new Flywheel(RightFlywheel.PID_CONTROLLER, LAUNCHER_RIGHT_MOTOR, DcMotorEx.Direction.REVERSE);
    private Flywheel flywheelLeft = new Flywheel(LeftFlywheel.PID_CONTROLLER, LAUNCHER_LEFT_MOTOR, DcMotorEx.Direction.REVERSE);
    private FlywheelGroup flywheels = new FlywheelGroup(flywheelLeft, flywheelRight);

    private Agitator agitatorLeft = new Agitator(AGITATOR_LEFT, 0.1, 0.61);
    private Agitator agitatorRight = new Agitator(AGITATOR_RIGHT, 0.98, 0.48);
    private AgitatorGroup agitator = new AgitatorGroup(agitatorLeft, agitatorRight);

    private Intake intake = new Intake();
    private Turret turret = new Turret();

    private Pose robotPose;
    private double driveSpeedMultiplier = 1.0;

    protected final Alliance alliance;

    public MainOpBase(Alliance alliance) {
        this.alliance = alliance;
    }

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);

        if (DEBUG) {
            PanelsConfigurables.INSTANCE.refreshClass(MainOpBase.class);
            telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
        }

        intake.init(hardwareMap);
        turret.init(hardwareMap);
        flywheels.init(hardwareMap);
        agitator.init(hardwareMap);

        flywheels.off();
        flywheels.setTarget(FLYWHEEL_TARGET_RPM);

        telemetry.setMsTransmissionInterval(DEBUG ? 50 : 500);

        Scheduler.reset();
    }

    @Override
    public void start() {
        super.start();
    }

    @Override
    public void loop() {
        robotPose = follower.pose();

        // Slowing Function
        if (gamepad1.right_trigger_pressed) {
            driveSpeedMultiplier = 0.50;
        } else {
            driveSpeedMultiplier = 1.0;
        }

        DrivePowers powers = ManualDrive.fieldCentric(
                smoothDrive(gamepad1.left_stick_y) * driveSpeedMultiplier * MAX_DRIVE_SPEED
                        * (alliance == Alliance.RED ? -1 : 1),
                smoothDrive(gamepad1.left_stick_x) * driveSpeedMultiplier * MAX_DRIVE_SPEED
                        * (alliance == Alliance.RED ? -1 : 1),
                smoothDrive(-gamepad1.right_stick_x) * driveSpeedMultiplier * MAX_DRIVE_SPEED,
                robotPose.heading()
        );

        // Relocalise Button
        if (gamepad1.startWasPressed()) {
            follower.setPose(Alliance.getCornerPose(alliance));
            telemetry.speak("POSITION RESET");
        }

        // Relocalise Heading Button
        if (gamepad1.touchpadWasPressed()) {
            if (alliance == Alliance.RED)
                follower.setHeading(0.0); // Facing Forward
            else
                follower.setHeading(Math.toRadians(180.0));
            telemetry.speak("HEADING RESET");
        }

        // Flywheel
        if (gamepad1.circleWasPressed()) {
            flywheels.toggle();
        }

        // Auto Aim
        if (gamepad1.leftTriggerWasPressed()) {
            turret.toggleAutoAim();
        }

        // Shoot
        if (gamepad1.crossWasPressed()) {
           Scheduler.schedule(intake.shoot());
        }

        // Toggle Agitators
        if (gamepad1.dpadLeftWasPressed()) {
            agitatorLeft.toggle1();
            agitatorRight.toggle1();
        }

        // Switch Turret Target
        if (gamepad1.dpadUpWasPressed()) {
            turret.setTarget(Alliance.getGoalUp(alliance));
        } else if (gamepad1.dpadDownWasPressed()) {
            turret.setTarget(Alliance.getGoalDown(alliance));
        }

        // Transfer Blip
        if (gamepad1.triangleWasPressed()) {
            Scheduler.schedule(intake.blipIntake());
        }

        // Intake Toggle
        if (gamepad1.squareWasPressed()) {
            if (intake.intakeIsOn()) Scheduler.schedule(intake.stop());
            else Scheduler.schedule(intake.intakeOn());
        }

        // Reverse Intake and Transfer
        if (gamepad1.leftBumperWasPressed()) {
            Scheduler.schedule(intake.out());
        }

        follower.manual(powers);
        follower.update();

        turret.update(robotPose);
        flywheels.periodic();

        Scheduler.execute();

        if (DEBUG) teleDebug();
        else teleComp();
    }

    @Override
    public void stop() {
        Scheduler.reset();
        intake.shutdown();

        super.stop();
    }

    private void teleComp() {
        telemetry.addLine("--------TURRET--------");
        telemetry.addData("Auto Aim", turret.getAutoAimOn() ? "ON" : "OFF");

        telemetry.addLine("--------FLYWHEEL--------");
        telemetry.addData("Power", flywheelRight.getPower() + flywheelLeft.getPower() > 0.03 ? "ON" : "OFF");
        telemetry.addData("Current RPM", flywheelRight.getRPM());

        telemetry.addLine("--------POSE--------");
        telemetry.addData("X (in)", robotPose.x());
        telemetry.addData("Y (in)", robotPose.y());
        telemetry.addData("Heading (°)", Math.toDegrees(robotPose.heading()));
    }

    private void teleDebug() {
        telemetry.addLine("--------POSE--------");
        telemetry.addData("X (in)", robotPose.x());
        telemetry.addData("Y (in)", robotPose.y());
        telemetry.addData("Heading (°)", Math.toDegrees(robotPose.heading()));

        telemetry.addLine("--------TURRET--------");
        telemetry.addData("Auto Aim", turret.getAutoAimOn() ? "ON" : "OFF");
        telemetry.addData("Turret [0,1]", turret.getPosition());

        telemetry.addLine("--------INTAKE--------");
        telemetry.addData("Intake On?", intake.intakeIsOn() ? "ON" : "OFF");
        telemetry.addData("Intake (AMPS)", intake.getIntakeAmps());

        telemetry.addLine("--------FLYWHEEL-RIGHT--------");
        telemetry.addData("TargetR (RPM)", flywheelRight.getTarget());
        telemetry.addData("CurrentR (RPM)", flywheelRight.getRPM());
        telemetry.addData("PowerR [0,1]", flywheelRight.getPower());

        telemetry.addLine("--------FLYWHEEL-LEFT--------");
        telemetry.addData("TargetL (RPM)", flywheelLeft.getTarget());
        telemetry.addData("CurrentL (RPM)", flywheelLeft.getRPM());
        telemetry.addData("PowerL [0,1]", flywheelLeft.getPower());
    }

}
