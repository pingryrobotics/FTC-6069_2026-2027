package org.firstinspires.ftc.teamcode.mechanisms.reference_code;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

// TODO: bet you 5 bucks last year's code still approximately works

public class LinearSlide {
    private final DcMotor slideMotor1;
    private final DcMotor slideMotor2;
    protected final Telemetry telemetry;
    private boolean isRunningAnywhere = false;

    private static final int LEVEL_MAX = 4200; // retune
    private static final int LEVEL_MID = 2100;
    private static final int LEVEL_MIN = 0;
    private static final double power = 1;

    public LinearSlide(HardwareMap hardwareMap, Telemetry telemetry) {

        slideMotor1 = hardwareMap.get(DcMotor.class, "liftLeft"); // yellow motor
        slideMotor2 = hardwareMap.get(DcMotor.class, "liftRight"); // orange motor

        slideMotor1.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        slideMotor2.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        slideMotor1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        slideMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        slideMotor1.setDirection(DcMotor.Direction.FORWARD); //set REVERSE in case it's flipped
        slideMotor2.setDirection(DcMotor.Direction.REVERSE); //set REVERSE in case it's flipped
        this.telemetry = telemetry;

    }


    public void extend() {
        this.extend(power);
    }

    public void extend(double power) {
        isRunningAnywhere = false;
        slideMotor1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        slideMotor2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        slideMotor1.setPower(power);
        slideMotor2.setPower(power);
    }

    public void retract() {
        this.retract(power);
    }

    public void retract(double power) {
        isRunningAnywhere = false;
        slideMotor1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        slideMotor2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        slideMotor1.setPower(-power);
        slideMotor2.setPower(-power);
    }

    public void stop() {
        isRunningAnywhere = false;
        slideMotor1.setPower(0);
        slideMotor2.setPower(0);
    }

    public void goToPosition(int pos) {
        if (pos >= LEVEL_MIN && pos <= LEVEL_MAX) {
            slideMotor1.setTargetPosition(pos);
            slideMotor2.setTargetPosition(pos);
            slideMotor1.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            slideMotor2.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            slideMotor1.setPower(power);
            slideMotor2.setPower(power);
            isRunningAnywhere = true;
        } else {
            telemetry.addData(
                    "Invalid position (min " + LEVEL_MIN + ", max " + LEVEL_MAX + ")",
                    "pos"
            );
        }
    }

    public void sare() {
        slideMotor1.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        slideMotor2.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
    }

    public void toIntakePosition() {
        goToPosition(LEVEL_MIN);
    }
    public void toMidPosition() {
        goToPosition(LEVEL_MID);
    }
    public void toMaxPosition() {
        goToPosition(LEVEL_MAX);
    }

    public void resetEncoder() {
        slideMotor1.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        slideMotor2.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
    }

    public boolean isRunningAnywhere() {
        return isRunningAnywhere;
    }

    public int getEncoderPositionLeft() {
        return slideMotor1.getCurrentPosition();
    }

    public int getEncoderPositionRight() {
        return slideMotor2.getCurrentPosition();
    }

    public DcMotor getLeftMotor() {
        return slideMotor1;
    }

    public DcMotor getRightMotor() {
        return slideMotor2;
    }

    public double getPower() {
        return slideMotor1.getPower();
    }

    public boolean isSafeToRetract() {
        return slideMotor1.getCurrentPosition() > 50;
    }

    public boolean isSafeToExtend() {
        return slideMotor1.getCurrentPosition() < 2100;
    }

    public boolean positionReached() {
        return Math.abs(slideMotor1.getCurrentPosition() - slideMotor1.getTargetPosition()) <= 30;
    }

}
