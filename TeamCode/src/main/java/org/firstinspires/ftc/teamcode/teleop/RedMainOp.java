package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.util.Alliance;

@TeleOp(name = "RED MAIN", group = "MainOps")
public class RedMainOp extends MainOpBase {
    public RedMainOp() {
        super(Alliance.RED);
    }
}
