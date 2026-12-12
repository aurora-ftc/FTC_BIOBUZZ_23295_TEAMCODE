
package org.firstinspires.ftc.teamcode.subsystems;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.loop;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static org.firstinspires.ftc.teamcode.Constants.*;
import static org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit.AMPS;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.BlockedBehavior;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Intake {

    private DcMotorEx intake;
    private DcMotorEx transfer;

    private static final double CURRENT_THRESHOLD = 1.3;
    private static final double TRANSFER_POWER = 0.4;

    private boolean chuteFull = false;

    public void init(HardwareMap hwMap) {
        // Intake
        intake = hwMap.get(DcMotorEx.class, HWNames.INTAKE_MOTOR);
        intake.setPower(0);
        intake.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
        intake.setDirection(DcMotorEx.Direction.REVERSE);
        intake.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);

        // Transfer
        transfer = hwMap.get(DcMotorEx.class, HWNames.TRANSFER_MOTOR);
        transfer.setPower(0);
        transfer.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
        transfer.setDirection(DcMotorEx.Direction.FORWARD);
        transfer.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
    }

    private Command transferCycle() {
        return sequential(

                // Wait for resistance
                waitUntil(() -> intake.getCurrent(AMPS) > CURRENT_THRESHOLD),

                // Start transfer
                instant(() -> transfer.setPower(TRANSFER_POWER)),

                // Determine whether the piece clears or chute is full
                race(

                        // Piece clears: minimum 200ms transfer time
                        sequential(
                                waitMs(200),
                                waitUntil(() ->
                                        intake.getCurrent(AMPS) < CURRENT_THRESHOLD
                                ),
                                instant(() -> transfer.setPower(0))
                        ),

                        // Resistance persists for 400ms: chute full
                        sequential(
                                waitMs(370),
                                instant(() -> {
                                    intake.setPower(0);
                                    transfer.setPower(0);
                                    chuteFull = true;
                                })
                        )
                )
        );
    }

    public Command in() {
        return sequential(

                // Start intake
                instant(() -> {
                    chuteFull = false;
                    intake.setPower(1);
                    transfer.setPower(0);
                }),

                // Let intake settle
                waitMs(300),

                // Repeat transfer cycles until chute is full
                loop(transferCycle()).until(() -> chuteFull)

        ).setBlockedBehavior(BlockedBehavior.QUEUE).requiring(intake, transfer);
    }

    public Command shoot() {
        return sequential(
                instant(() -> {
                    intake.setPower(0.9);
                    transfer.setPower(0.9);
                }),
                waitMs(800),
                instant(() -> {
                    intake.setPower(0);
                    transfer.setPower(0);
                })
        ).setPriority(1).requiring(intake, transfer);
    }

    public Command out() {
        return sequential(
                instant(() -> {
                    intake.setPower(-0.9);
                    transfer.setPower(-0.9);
                }),
                waitMs(50),
                instant(() -> {
                    intake.setPower(0);
                    transfer.setPower(0);
                })
        ).setPriority(1).requiring(intake, transfer);
    }

    public Command stop() {
        return instant(() -> {
            intake.setPower(0);
            transfer.setPower(0);
        }).setPriority(3).requiring(intake, transfer);
    }

    public Command transferOn() {
        return instant(() -> transfer.setPower(TRANSFER_POWER))
                .requiring(transfer);
    }

    public Command blipIntake() {
        return sequential(
                transferOn(),
                waitMs(200),
                transferOff()
        ).requiring(intake).setPriority(0);
    }

    public Command transferOff() {
        return instant(() -> transfer.setPower(0))
                .requiring(transfer);
    }

    public Command intakeOn() {
        return instant(() -> intake.setPower(0.75))
                .requiring(intake);
    }

    public boolean intakeIsOn() {
        return Math.abs(intake.getPower()) > 0.5;
    }

    public Command intakeOnReverse() {
        return instant(() -> intake.setPower(-1))
                .requiring(intake);
    }

    public Command intakeAll() {
        return sequential(
                intakeOn(),
                transferOn()
        ).requiring(intake, transfer).setPriority(3);
    }

    public void shutdown() {
        intake.setPower(0);
        transfer.setPower(0);
    }

    public double getIntakeAmps() {
        return intake.getCurrent(AMPS);
    }

    public double getTransferAmps() {
        return transfer.getCurrent(AMPS);
    }
}