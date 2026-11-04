package org.firstinspires.ftc.teamcode.mechanisms.reference_code;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.CRServo;

public class Intake {
    private final CRServo intake;
    private final CRServo intake2;
    private final Servo slidesR;
    private final Servo slidesL;
    private final Servo pivot;
    private final Servo pivot2;

    private static final double extended = 0; // Change me
    private static final double extendedAlmost = 0.2;
    private static final double deltadelta = 0.03;
    private static final double retracted = 1; // Change me
    private static final double power = 0.8;

    private static final double down = 0.2;
    private static final double downAuto = 0.255;
    private static final double up = 0.82;

    public Intake(@NonNull HardwareMap hardwareMap) {
        intake = hardwareMap.get(CRServo.class, "intake1");
        intake2 = hardwareMap.get(CRServo.class, "intake2");

        slidesR = hardwareMap.get(Servo.class, "slideR");
        slidesL = hardwareMap.get(Servo.class, "slideL");

        pivot = hardwareMap.get(Servo.class, "intakeL");
        pivot2 = hardwareMap.get(Servo.class, "intakeR");

        pivot.setDirection(Servo.Direction.REVERSE);
        intake.setDirection(CRServo.Direction.REVERSE);
        slidesL.setDirection(Servo.Direction.REVERSE);
    }

    public void extend() {
        slidesL.setPosition(extended);
        slidesR.setPosition(extended);
    }

    public void extendBruh() {
        slidesL.setPosition(extended);
    }

    public void exte() {
        slidesR.setPosition(extended);
    }

    public void extend(double delta) {
        slidesL.setPosition(extendedAlmost + deltadelta * delta);
        slidesR.setPosition(extendedAlmost + deltadelta * delta);
    }

    public void toPosition(double position) {
        slidesL.setPosition(position);
        slidesR.setPosition(position);
    }

    public double getLeft() {
        return slidesL.getPosition();
    }

    public void retract() {
        slidesL.setPosition(retracted);
        slidesR.setPosition(retracted);
    }

    public void retractBruh() {
        slidesL.setPosition(retracted);
    }

    public void retr() {
        slidesR.setPosition(retracted);
    }

    public void up() {
        pivot.setPosition(up);
        pivot2.setPosition(up);
    }

    public void downAuto() {
        pivot.setPosition(downAuto);
        pivot2.setPosition(downAuto);
    }

    public void down() {
        pivot.setPosition(down);
        pivot2.setPosition(down);
    }

    public void setPower(double power) {
        intake.setPower(power);
        intake2.setPower(power);
    }

    public void intake() {
        intake.setPower(power);
        intake2.setPower(power);
    }

    public void stop() {
        intake.setPower(0);
        intake2.setPower(0);
    }

    public void outtake() {
        intake.setPower(-power);
        intake2.setPower(-power);
    }

    public double getPivot() {
        return pivot.getPosition();
    }

    public void incrementPivot(double increment) {
        pivot.setPosition(pivot.getPosition() + increment);
    }
}