package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.util.Alliance;

@TeleOp(name = "BLUE MAIN", group = "MainOps")
public class BlueMainOp extends MainOpBase{
    public BlueMainOp() {
        super(Alliance.BLUE);
    }
}
