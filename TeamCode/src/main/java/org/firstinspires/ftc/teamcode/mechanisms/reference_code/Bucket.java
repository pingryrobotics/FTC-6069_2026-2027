package org.firstinspires.ftc.teamcode.mechanisms.reference_code;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Bucket {
    private final Servo flipRight;
    private final Servo flipLeft;

    private static final double upPos = 0;
    private static final double midPos = 0.64;
    private static final double downPos = 1;

    public Bucket(@NonNull HardwareMap hardwareMap) {
        flipRight = hardwareMap.get(Servo.class, "bucketFlipRight");
        flipLeft = hardwareMap.get(Servo.class, "bucketFlipLeft");
        flipRight.setDirection(Servo.Direction.REVERSE);
    }

    public void flipUp() {
        flipRight.setPosition(upPos);
        flipLeft.setPosition(upPos);
    }

    public void reset() {
        flipRight.setPosition(downPos);
        flipLeft.setPosition(downPos);
    }

    public void flipBack() {
        flipRight.setPosition(midPos);
        flipLeft.setPosition(midPos);
    }

    public void increment(double increment) {
        flipRight.setPosition(flipRight.getPosition() + increment);
        flipLeft.setPosition(flipLeft.getPosition() + increment);
    }

    public double getFlipRight() {
        return flipRight.getPosition();
    }

    public double getFlipLeft() {
        return flipLeft.getPosition();
    }
}
