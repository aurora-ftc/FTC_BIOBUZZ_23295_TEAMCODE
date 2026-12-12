package org.firstinspires.ftc.teamcode.util;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;

import static com.pedropathing.ivy.commands.Commands.instant;

import org.firstinspires.ftc.teamcode.subsystems.Agitator;

public class AgitatorGroup {

    private final Agitator[] agitators;

    public AgitatorGroup(Agitator... agitators) {
        this.agitators = agitators;
    }

    public void init(HardwareMap hwMap) {
        for (Agitator agitator : agitators) {
            agitator.init(hwMap);
        }
    }

    public Command up() {
        return instant(() -> {
            for (Agitator agitator : agitators) {
                agitator.up();
            }
        }).setPriority(1000);
    }

    public Command down() {
        return instant(() -> {
            for (Agitator agitator : agitators) {
                agitator.down();
            }
        }).setPriority(1000);
    }

    public Command toggle() {
        return instant(() -> {
            for (Agitator agitator : agitators) {
                agitator.toggle();
            }
        }).setPriority(1000);
    }
}
