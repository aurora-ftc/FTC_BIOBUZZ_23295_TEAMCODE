package org.firstinspires.ftc.teamcode.pedro;

import static org.firstinspires.ftc.teamcode.Constants.*;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.pedro.procedures.ForesightTuner;

public class Constants {

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set(HWNames.FL_MOTOR);
        c.frontRightName.set(HWNames.FR_MOTOR);
        c.backLeftName.set(HWNames.BL_MOTOR);
        c.backRightName.set(HWNames.BR_MOTOR);
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set(HWNames.ODO);
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(1.1373483853077326);
        c.yPodOffset.set(-4.001382242037556);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    static double poop = 10.0;
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.27350759365756264 / poop); //0.37350759365756264
                Controller secondaryTranslationalForward = Controller.proportional(0.1380010755497569 / poop);
                Controller primaryTranslationalLateral = Controller.proportional(0.3842997139117145 / poop); //0.5842997139117145
                Controller secondaryTranslationalLateral = Controller.proportional(0.21588313151447822 / poop);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.00993940262204624 / poop ));
                c.brake.set(Controller.proportionalFeedforward(0.008448492228739304 / poop));

                c.headingFeedback.set(Controller.proportional(9.852250161852757 / poop));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06845373650469887, 0.0058111526427983996));

                c.linearBrakeCoefficients.set(Matrix.diag(0.10897528465284838, 0.030935048225515203));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0013651457155722188, 0.0024998138946439965));

                c.maxAchievableForwardVelocity.set(84.92594437803876);
                c.maxAchievableStrafeVelocity.set(68.93483607461656);
                c.naturalForwardDeceleration.set(26.765073580721854);
                c.naturalStrafeDeceleration.set(55.39301911511417);
            }
    );
//public static ForesightConfig foresightConfig = new ForesightConfig(
//        c -> {
//            Controller primaryTranslationalForward = Controller.proportional(0.40450086220323367);
//            Controller secondaryTranslationalForward = Controller.proportional(0.14945226012199447);
//            Controller primaryTranslationalLateral = Controller.proportional(0.5554697386134316);
//            Controller secondaryTranslationalLateral = Controller.proportional(0.20523122599289043);
//
//            c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
//            c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));
//
//            c.coast.set(Controller.proportionalFeedforward(0.00989679902841102));
//            c.brake.set(Controller.proportionalFeedforward(0.008412279174149367));
//
//            c.headingFeedback.set(Controller.proportional(9.988986218782566));
//            c.headingBrakeCoefficients.set(Vector2D.cartesian(0.07779082818361976, 0.00468719993446381));
//
//            c.linearBrakeCoefficients.set(Matrix.diag(0.2867464943044642, 0.08407792075301329));
//            c.quadraticBrakeCoefficients.set(Matrix.diag(-0.0023901176281121085, 0.0014375356764929881));
//
//            c.maxAchievableForwardVelocity.set(86.66837077116472);
//            c.maxAchievableStrafeVelocity.set(65.95332616626547);
//            c.naturalForwardDeceleration.set(27.289112180047308);
//            c.naturalStrafeDeceleration.set(71.48628812023696);
//        }
//);

    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}