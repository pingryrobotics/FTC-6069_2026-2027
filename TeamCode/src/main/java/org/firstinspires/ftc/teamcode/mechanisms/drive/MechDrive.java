package org.firstinspires.ftc.teamcode.mechanisms.drive;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
//import com.qualcomm.robotcore.hardware.IMU;
//import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
//import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
//import org.firstinspires.ftc.teamcode.GoBildaPinpointDriver;



public class MechDrive {
    private final DcMotorEx frontLeft, backLeft, frontRight, backRight;
    
    public MechDrive(HardwareMap hardwareMap) {
        // no, this naming is not a bug
        // well, it's a bug in the hardware config, but I don't want to change that(?)
        frontLeft = hardwareMap.get(DcMotorEx.class, "Front Left");
        backLeft = hardwareMap.get(DcMotorEx.class, "Back Left");
        frontRight = hardwareMap.get(DcMotorEx.class, "Front Right");
        backRight = hardwareMap.get(DcMotorEx.class,"Back Right");

        frontRight.setDirection(DcMotorEx.Direction.FORWARD);
        backRight.setDirection(DcMotorEx.Direction.FORWARD);
        frontLeft.setDirection(DcMotorEx.Direction.REVERSE);
        backLeft.setDirection(DcMotorEx.Direction.REVERSE);
    }

    public void setDrivePowers(double leftStickX, double leftStickY, double rightStickX) {
        double frontLeftPower = leftStickY - leftStickX - rightStickX;
        double backLeftPower = leftStickY + leftStickX - rightStickX;
        double frontRightPower = leftStickY + leftStickX + rightStickX;
        double backRightPower = leftStickY - leftStickX + rightStickX;

        frontLeft.setPower(-frontLeftPower);
        backLeft.setPower(-backLeftPower);
        frontRight.setPower(-frontRightPower);
        backRight.setPower(-backRightPower);
    }

    public void forceBrake(){
        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
    }

    public void testFL() { frontLeft.setPower(0.5); }
    public void testFR() { frontRight.setPower(0.5); }
    public void testBL() { backLeft.setPower(0.5); }
    public void testBR() { backRight.setPower(0.5); }

}
