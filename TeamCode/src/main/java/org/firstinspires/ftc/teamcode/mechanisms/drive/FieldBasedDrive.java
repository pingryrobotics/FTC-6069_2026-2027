package org.firstinspires.ftc.teamcode.mechanisms.drive;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class FieldBasedDrive {

    private final DcMotorEx frontLeft, backLeft, frontRight, backRight;

    public FieldBasedDrive(HardwareMap hardwareMap) {
        frontLeft = hardwareMap.get(DcMotorEx.class, "Front Left");
        backLeft = hardwareMap.get(DcMotorEx.class, "Back Left");
        frontRight = hardwareMap.get(DcMotorEx.class, "Front Right");
        backRight = hardwareMap.get(DcMotorEx.class,"Back Right");

        // TODO: fix me, am I the right direction?
        frontRight.setDirection(DcMotorEx.Direction.FORWARD);
        backRight.setDirection(DcMotorEx.Direction.FORWARD);
        frontLeft.setDirection(DcMotorEx.Direction.REVERSE);
        backLeft.setDirection(DcMotorEx.Direction.REVERSE);
    }
    
    public void setFieldCentricMotorPowers(double leftStickY, double leftStickX, double rightStickX, double botHeading) {
        // Rotate the movement direction counter to the bot's rotation
        double rotX = -leftStickX * Math.cos(-botHeading) - leftStickY * Math.sin(-botHeading);
        double rotY = -leftStickX * Math.sin(-botHeading) + leftStickY * Math.cos(-botHeading);

        rotX *= 1.1;  // Counteract imperfect strafing

        // Denominator is the largest motor power (absolute value) or 1
        // This ensures all the powers maintain the same ratio,
        // but only if at least one is out of the range [-1, 1]
        double denominator = Math.max(Math.abs(rotY) + Math.abs(rotX) + Math.abs(rightStickX), 1);
        double frontLeftPower = (rotY + rotX + rightStickX) / denominator;
        double backLeftPower = (rotY - rotX + rightStickX) / denominator;
        double frontRightPower = (rotY - rotX - rightStickX) / denominator;
        double backRightPower = (rotY + rotX - rightStickX) / denominator;

        frontLeft.setPower(frontLeftPower);
        backLeft.setPower(backLeftPower);
        frontRight.setPower(frontRightPower);
        backRight.setPower(backRightPower);
    }
}