package org.firstinspires.ftc.teamcode.mechanisms;

import com.acmerobotics.roadrunner.Action;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.utils.ActionUtils;
import org.firstinspires.ftc.teamcode.utils.Constants;

public class Ejector {
    private final Servo ejector;

    public Ejector(HardwareMap hardwareMap, Telemetry telemetry) {
        ejector = hardwareMap.get(Servo.class, "Ejector");
        ejector.setDirection(Constants.Motors.EJECTOR_DIRECTION);
    }

    public enum Position {
        EJECT,
        RESET
    }

    // DO NOT USE THESE DIRECTLY, instead call from ShooterManager
    public void eject() { ejector.setPosition(Constants.Motors.EJECTOR_UP); }

    public void reset() { ejector.setPosition(Constants.Motors.EJECTOR_DOWN); }

    public Action ejectAction(Position p) { return new EjectAction(p); }

    // eject and wait for the ejector to reach the target position (within EJECTOR_EPSILON)
    // so that we can chain this together with other actions
    public class EjectAction extends ActionUtils.BaseTimedAction {
        private final double TARGET_POSITION;

        public EjectAction(Position p, double timeoutSeconds) {
            super(timeoutSeconds);
            this.TARGET_POSITION = (p == Position.EJECT) ? Constants.Motors.EJECTOR_UP : Constants.Motors.EJECTOR_DOWN;
        }

        public EjectAction(Position p) {
            this(p, Constants.Motors.EJECTOR_ACTION_DEFAULT_TIMEOUT_SECONDS);
        }

        public boolean logic() {
            if (!hasStarted) ejector.setPosition(TARGET_POSITION);
            // continue as long as we're not at the target position yet
            return Math.abs(TARGET_POSITION - ejector.getPosition()) < Constants.Motors.EJECTOR_EPSILON;
        }
    }

    public double getPosition() { return ejector.getPosition(); }
}