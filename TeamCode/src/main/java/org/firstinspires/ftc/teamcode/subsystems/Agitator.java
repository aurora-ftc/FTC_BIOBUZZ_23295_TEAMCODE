
package org.firstinspires.ftc.teamcode.subsystems;

import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Agitator {

    private Servo agitator;

    private final String SERVO_NAME;
    private final double UP_POS, DOWN_POS;
    private boolean isDown;

    public Agitator(String servoName, double upPos, double downPos) {
        this.SERVO_NAME = servoName;
        UP_POS = upPos;
        DOWN_POS = downPos;
    }

    public void init(HardwareMap hwMap) {
        agitator = hwMap.get(Servo.class, SERVO_NAME);

        agitator.setDirection(Servo.Direction.FORWARD);
        //agitator.scaleRange(Math.min(UP_POS, DOWN_POS), Math.max(UP_POS, DOWN_POS));

        up1();
    }

    public void up1() {
        isDown = false;
        agitator.setPosition(UP_POS);
    }

    public void down1() {
        isDown = true;
        agitator.setPosition(DOWN_POS);
    }

    public void toggle1() {
        if (isDown)
            up1();
        else
            down1();
    }

    public Command up() {
        isDown = false;
        return instant(this::up1);
    }

    public Command down() {
        isDown = true;
        return instant(this::down1);
    }

    public Command toggle() {
        if (isDown)
            return up();
        return down();
    }

}
