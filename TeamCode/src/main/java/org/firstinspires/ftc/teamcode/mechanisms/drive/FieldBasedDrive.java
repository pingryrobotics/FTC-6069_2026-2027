package org.firstinspires.ftc.teamcode.mechanisms.drive;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class FieldBasedDrive {

    // Initial tuning values. Verify correction direction and tune these on the robot.
    private static final double HEADING_HOLD_KP = 1.0;
    private static final double MAX_HEADING_HOLD_TURN = 0.25;
    private static final double MANUAL_TURN_DEADBAND = 0.05;
    private static final double HEADING_ERROR_DEADBAND = Math.toRadians(1.0);
    private static final double TWO_PI = 2.0 * Math.PI;

    private final DcMotorEx frontLeft, backLeft, frontRight, backRight;

    // Shared controller state for both field-centric and robot-centric drive.
    private boolean headingHoldInitialized = false;
    private double headingHoldTarget = 0.0;
    private double lastHeadingError = 0.0;

    /**
     * Maps the four drivetrain motors and applies the motor directions used by this robot.
     * Construct this once during OpMode initialization.
     */
    public FieldBasedDrive(HardwareMap hardwareMap) {
        // Use the current DrDoom robot-configuration names and motor directions.
        frontLeft = hardwareMap.get(DcMotorEx.class, "frontLeft");
        backLeft = hardwareMap.get(DcMotorEx.class, "backLeft");
        frontRight = hardwareMap.get(DcMotorEx.class, "frontRight");
        backRight = hardwareMap.get(DcMotorEx.class, "backRight");

        frontLeft.setDirection(DcMotorEx.Direction.REVERSE);
        backLeft.setDirection(DcMotorEx.Direction.FORWARD);
        frontRight.setDirection(DcMotorEx.Direction.FORWARD);
        backRight.setDirection(DcMotorEx.Direction.REVERSE);
    }
    
    /**
     * Drives field-centrically without heading hold. The left stick controls field-relative
     * translation, rightStickX directly controls rotation, and botHeading rotates the translation
     * command into robot coordinates. Headings are in radians. Use this method as the raw/manual
     * version for comparison or when heading hold is disabled.
     */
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

    /**
     * Drives field-centrically with heading hold. Translation and heading use the same inputs as
     * {@link #setFieldCentricMotorPowers(double, double, double, double)}, while the controller
     * modifies the driver's turn command: manual turning is passed through, and a correction is
     * applied after the turn stick is released. This method sends the resulting wheel powers.
     *
     * Call {@link #resetHeadingHold(double)} when intentionally setting a new hold reference, such
     * as when the driver presses the field-forward recalibration button.
     */
    public void setFieldCentricMotorPowersWithHeadingHold(
            double leftStickY, double leftStickX, double rightStickX, double botHeading) {
        double controlledTurn = getRotationWithHeadingHold(rightStickX, botHeading);
        setFieldCentricMotorPowers(leftStickY, leftStickX, controlledTurn, botHeading);
    }

    /** Drives robot-centrically with the same heading-hold controller used by field-centric drive. */
    public void setRobotCentricMotorPowersWithHeadingHold(
            double forward, double strafe, double rightStickX, double botHeading) {
        double controlledTurn = getRotationWithHeadingHold(rightStickX, botHeading);
        double frontLeftPower = forward + strafe + controlledTurn;
        double backLeftPower = forward - strafe + controlledTurn;
        double frontRightPower = forward - strafe - controlledTurn;
        double backRightPower = forward + strafe - controlledTurn;

        double denominator = Math.max(1.0, Math.max(
                Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))));
        frontLeft.setPower(frontLeftPower / denominator);
        backLeft.setPower(backLeftPower / denominator);
        frontRight.setPower(frontRightPower / denominator);
        backRight.setPower(backRightPower / denominator);
    }

    /**
     * Calculates a rotation command for heading hold without writing motor powers. While the
     * driver commands a turn, this tracks the current heading and returns the manual input. Once
     * manual turning stops, it returns a proportional correction toward the last heading. Hold
     * remains active while stopped as well as while translating. Headings are in radians.
     */
    public double getRotationWithHeadingHold(double manualTurn, double currentHeading) {
        if (!headingHoldInitialized) {
            resetHeadingHold(currentHeading);
        }

        if (Math.abs(manualTurn) > MANUAL_TURN_DEADBAND) {
            // Follow driver-requested rotation; hold the heading reached when they release.
            headingHoldTarget = currentHeading;
            lastHeadingError = 0.0;
            return manualTurn;
        }

        lastHeadingError = wrapAngle(headingHoldTarget - currentHeading);
        if (Math.abs(lastHeadingError) < HEADING_ERROR_DEADBAND) {
            return 0.0;
        }

        return clip(HEADING_HOLD_KP * lastHeadingError,
                -MAX_HEADING_HOLD_TURN, MAX_HEADING_HOLD_TURN);
    }

    /**
     * Sets or reinitializes the heading-hold target to the robot's current heading, in radians.
     * Call this after an intentional heading reference change to prevent correction toward an old
     * target.
     */
    public void resetHeadingHold(double currentHeading) {
        headingHoldTarget = currentHeading;
        lastHeadingError = 0.0;
        headingHoldInitialized = true;
    }

    /** Returns the current heading-hold target in radians, for telemetry or debugging. */
    public double getHeadingHoldTarget() {
        return headingHoldTarget;
    }

    /** Returns the latest wrapped (target minus current) heading error in radians. */
    public double getLastHeadingError() {
        return lastHeadingError;
    }

    private static double wrapAngle(double angle) {
        while (angle > Math.PI) angle -= TWO_PI;
        while (angle < -Math.PI) angle += TWO_PI;
        return angle;
    }

    private static double clip(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
