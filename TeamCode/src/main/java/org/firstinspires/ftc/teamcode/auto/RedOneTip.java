package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static org.firstinspires.ftc.teamcode.Constants.FLYWHEEL_TARGET_RPM;
import static org.firstinspires.ftc.teamcode.Constants.HWNames.AGITATOR_LEFT;
import static org.firstinspires.ftc.teamcode.Constants.HWNames.AGITATOR_RIGHT;
import static org.firstinspires.ftc.teamcode.Constants.HWNames.LAUNCHER_LEFT_MOTOR;
import static org.firstinspires.ftc.teamcode.Constants.HWNames.LAUNCHER_RIGHT_MOTOR;

import com.bylazar.configurables.PanelsConfigurables;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.groups.Groups;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.OpModeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Agitator;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Flywheel;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.FlywheelGroup;

@Autonomous(name = "RED 1 TIP", group = "MainAutos", preselectTeleOp = "RED MAIN")
public class RedOneTip extends OpMode {
    private Follower follower;

    private Flywheel flywheelRight = new Flywheel(org.firstinspires.ftc.teamcode.Constants.PID.RightFlywheel.PID_CONTROLLER, LAUNCHER_RIGHT_MOTOR, DcMotorEx.Direction.REVERSE);
    private Flywheel flywheelLeft = new Flywheel(org.firstinspires.ftc.teamcode.Constants.PID.LeftFlywheel.PID_CONTROLLER, LAUNCHER_LEFT_MOTOR, DcMotorEx.Direction.REVERSE);
    private FlywheelGroup flywheels = new FlywheelGroup(flywheelLeft, flywheelRight);

    private Agitator agitatorLeft = new Agitator(AGITATOR_LEFT, 0.1, 0.61);
    private Agitator agitatorRight = new Agitator(AGITATOR_RIGHT, 0.98, 0.48);

    private Intake intake = new Intake();
    private Turret turret = new Turret();

    // Copy and Paste from Here ------

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(59.0178, 8.9082, 270);
    private final Pose path1 = poseFactory.of(58.9885, 11.5361, 270);
    private final Pose point2Start = poseFactory.of(58.9885, 11.5361, 270);
    private final Pose point2 = poseFactory.of(26.2248, 45.6628, 180);
    private final Pose point3Start = poseFactory.of(26.2248, 45.6628, 180);
    private final Pose point3 = poseFactory.of(16.4686, 46.3633, 180);
    private final Pose point4Start = poseFactory.of(16.4686, 46.3633, 180);
    private final Pose point4 = poseFactory.of(58.2565, 11.5361, 270);
    private final Pose point4Control1 = poseFactory.of(55.1856, 36.5566, 0);
    private final Pose point5 = poseFactory.of(12.8113, 96.1584, -84.1477);
    private final Pose point5Control1 = poseFactory.of(20.6618, 19.5669, 0);

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.line(point2Start, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.line(point3Start, point3).linear(point3Start, point3);
    }

    public Path path4() {
        return Paths.curve(point4Start, point4Control1, point4).linear(point4Start, point4);
    }

    public Path path5() {
        return Paths.curve(point4, point5Control1, point5).reverseTangent();
    }

    // To Here ------

    public Command autoRoutine() {
        return Groups.sequential(
                agitatorLeft.up(),
                agitatorRight.up(),
                parallel(
                        follow(follower, path1()),
                        Groups.race(
                                flywheels.spinUp(),
                                waitMs(2000)
                        )
                ),
                waitMs(800),
                intake.shoot(),
                waitMs(800),
                intake.stop(),
                flywheels.cutPower(),
                follow(follower, path2()),
                waitMs(500),
                intake.intakeAll(),
                //agitator down
                agitatorLeft.down(),
                agitatorRight.down(),
                waitMs(1200),
                flywheelLeft.reverseLock(),
                flywheelRight.reverseLock(),
                follow(follower, path3()),
                waitMs(2300),
                intake.stop(),
                flywheelLeft.reverseLockOff(),
                flywheelRight.reverseLockOff(),
                parallel(
                        sequential(
                                waitMs(300),
                                agitatorLeft.up(),
                                agitatorRight.up()
                        ),
                        follow(follower, path4())
                ),
                Groups.race(
                        flywheels.spinUp(),
                        waitMs(2000)
                ),
                waitMs(800),
                intake.shoot(),
                waitMs(800),
                intake.stop(),
                flywheels.cutPower(),
                follow(follower, path5())
        );
    }

    @Override
    public void init() {
        Scheduler.reset();

        flywheels.init(hardwareMap);
        turret.init(hardwareMap);
        intake.init(hardwareMap);
        agitatorLeft.init(hardwareMap);
        agitatorRight.init(hardwareMap);

        turret.setAutoAimOff();

        agitatorLeft.up1();
        agitatorRight.up1();

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        flywheels.setTarget(FLYWHEEL_TARGET_RPM);

        PanelsConfigurables.INSTANCE.refreshClass(BlueOneTIp.class);
        telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
    }

    @Override
    public void start() {
        schedule(autoRoutine());
        telemetry.addLine("INITIALIZED");
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
        flywheels.periodic();
        turret.update(follower.pose());
        tele();
    }

    private void tele() {
        telemetry.addLine();
        telemetry.addLine("------POSE------");

        telemetry.addData("x", follower.pose().x());
        telemetry.addData("y", follower.pose().y());
        telemetry.addData("heading", follower.pose().heading());

        telemetry.addLine();
        telemetry.addLine("------FLYWHEEL------");

//        telemetry.addData("target", flywheelLeft.getTarget());
//        telemetry.addData("current", flywheel.getRPM());
//        telemetry.addData("power", flywheel.getPower());

        telemetry.addLine();

        if (follower.currentPath() != null) {
            telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
            telemetry.addData("Path number", follower.pathIndex());
        }

        telemetry.update();
    }

    @Override
    public void stop() {
        OpModeStorage.autonomousEndPose = follower.pose(); //saves your position in that file
    }
}
