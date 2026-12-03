/*   MIT License
 *   Copyright (c) [2026] [Base 10 Assets, LLC]
 *
 *   Permission is hereby granted, free of charge, to any person obtaining a copy
 *   of this software and associated documentation files (the "Software"), to deal
 *   in the Software without restriction, including without limitation the rights
 *   to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *   copies of the Software, and to permit persons to whom the Software is
 *   furnished to do so, subject to the following conditions:

 *   The above copyright notice and this permission notice shall be included in all
 *   copies or substantial portions of the Software.

 *   THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *   IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *   FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *   AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *   LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *   OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *   SOFTWARE.
 */


package org.firstinspires.ftc.teamcode;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.hardware.bosch.BNO055IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AxesOrder;
import org.firstinspires.ftc.robotcore.external.navigation.AxesReference;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.mechanisms.drive.FieldBasedDrive;


/*
 * This file includes a teleop (driver-controlled) file for the goBILDA® StarterBot for the
 * 2026-2027 FIRST® Tech Challenge. It leverages a differential/Skid-Steer system for robot mobility,
 * one motor driving an intake roller, two servos which pull elements out of corners, and a high-speed
 * launcher motor.
 *
 * Likely the most niche concept we'll use in this example is closed-loop motor velocity control.
 * This control method reads the current speed as reported by the motor's encoder and applies a varying
 * amount of power to reach, and then hold a target velocity. The FTC SDK calls this control method
 * "RUN_USING_ENCODER". This contrasts to the default "RUN_WITHOUT_ENCODER" where you control the power
 * applied to the motor directly.
 * Since the dynamics of a launcher wheel system varies greatly from those of most other FTC mechanisms,
 * we will also need to adjust the "PIDF" coefficients with some that are a better fit for our application.
 */

@TeleOp(name = "BioBuzzTeleop7_DrDoom", group = "StarterBot")
//@Disabled
public class BioBuzzTeleop7_DrDoom extends OpMode {

    // Declare OpMode members.
    private DcMotor frontLeft = null;
    private DcMotor frontRight = null;
    private DcMotor backLeft = null;
    private DcMotor backRight = null;
    private DcMotorEx launcher = null;
    private DcMotor intake = null;
    private CRServo leftIntakeServo = null;
    private CRServo rightIntakeServo = null;
    private CRServo windmillServo = null;   // continuous rotation servo
    private BNO055IMU imu = null;
    private FieldBasedDrive fieldBasedDrive = null;
    private boolean fieldCentric = false;
    private boolean backButtonPrev = false;
    private double headingOffset = 0.0;

    /*
     * These two variables are used to control the velocity of the launcher motor.
     * They are both in encoder ticks per second. The motors we use in the FIRST Tech Challenge
     * have encoders with a resolution of 28 ticks per revolution. We can convert this to RPM
     * by dividing the value by 28, to get to revolutions per second, before multiplying by 60
     * to get revolutions per minute.
     * We pass the target velocity variable to our motor to set the goal. We use the min velocity
     * in the launch() function to only run the windmill servo when the motor is spinning fast
     * enough to make a successful throw.
     */
     /**
      * The above is straight lies
      * have encoders with a resolution of 28 ticks per revolution. We can convert this to RPM
     * by dividing the value by 28, to get to revolutions per second, before multiplying by 60
     * to get revolutions per minute.
     */
     
    public int launcherTarget = 375;      // starting speed, adjustable with D-pad
    boolean dpadUpPrev = false;
    boolean dpadDownPrev = false;

    // Launcher toggle: one press of the right bumper turns the wheel on,
    // the next press turns it off.
    boolean launcherOn = false;
    boolean rightBumperPrev = false;

    // Power for spinning the windmill clockwise.
    // If it spins counterclockwise on your robot, change this to -1.0
    // (or flip the servo direction in init()).
    public final double WINDMILL_CLOCKWISE_POWER = -1.0;

    double frontLeftPower;
    double frontRightPower;
    double backLeftPower;
    double backRightPower;

    // Create a variable to set to the intake.
    double intakePower;

    // Windmill power, set once per loop (like intakePower)
    double windmillPower;

    /*
     * Code to run ONCE when the driver hits INIT
     */
    @Override
    public void init() {

        /*
         * Initialize the hardware variables. Note that the strings used here as parameters
         * to 'get' must correspond to the names assigned during the robot configuration
         * step.
         */
        backLeft   = hardwareMap.get(DcMotor.class, "backLeft");
        backRight  = hardwareMap.get(DcMotor.class, "backRight");
        frontLeft  = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        intake = hardwareMap.get(DcMotor.class, "intake");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        windmillServo = hardwareMap.get(CRServo.class, "windmillServo");
        leftIntakeServo = hardwareMap.get(CRServo.class, "leftIntakeServo");
        rightIntakeServo = hardwareMap.get(CRServo.class, "rightIntakeServo");
        imu = hardwareMap.get(BNO055IMU.class, "imu");
        BNO055IMU.Parameters imuParameters = new BNO055IMU.Parameters();
        imuParameters.mode = BNO055IMU.SensorMode.IMU;
        imuParameters.angleUnit = BNO055IMU.AngleUnit.RADIANS;
        imu.initialize(imuParameters);

        fieldBasedDrive = new FieldBasedDrive(hardwareMap);

        /*
         * To drive forward, most robots need the motor on one side to be reversed,
         * because the axles point in opposite directions. Pushing the left stick forward
         * MUST make robot go forward. So adjust these two lines based on your first test drive.
         * Note: The settings here assume direct drive on left and right wheels. Gear
         * Reduction or 90 Deg drives may require direction flips
         */
        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        /*
         * Setting zeroPowerBehavior to BRAKE enables a "brake mode". This causes the motor to
         * slow down much faster when it is coasting. This creates a much more controllable
         * drivetrain. As the robot stops much quicker.
         */
        frontLeft.setZeroPowerBehavior(BRAKE);
        frontRight.setZeroPowerBehavior(BRAKE);
        backLeft.setZeroPowerBehavior(BRAKE);
        backRight.setZeroPowerBehavior(BRAKE);
        intake.setZeroPowerBehavior(BRAKE);

        /*
         * Here we set our launcher to the RUN_USING_ENCODER runmode.
         * If you notice that you have no control over the velocity of the motor, it just jumps
         * right to a number much higher than your set point, make sure that your encoders are plugged
         * into the port right beside the motor itself. And that the motors polarity is consistent
         * through any wiring.
         */
        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));

        /*
         * set Feeders to an initial value to initialize the servo controller
         */
        leftIntakeServo.setPower(0);
        rightIntakeServo.setPower(0);
        windmillServo.setPower(0);

        /*
         * Much like our drivetrain motors, we set the right intake servo to reverse so that both
         * servos work to pull elements into the intake.
         */
        rightIntakeServo.setDirection(DcMotorSimple.Direction.REVERSE);
        // If the windmill spins the wrong way, uncomment this line (or negate
        // WINDMILL_CLOCKWISE_POWER above, but not both).
        //windmillServo.setDirection(DcMotorSimple.Direction.REVERSE);

        /*
         * Tell the driver that initialization is complete.
         */
        telemetry.addData("Status", "Initialized");
        telemetry.addData("Launcher", "target %d, actual %.0f", launcherTarget, launcher.getVelocity());
    }

    /*
     * Code to run REPEATEDLY after the driver hits INIT, but before they hit START
    @Override
     */
    public void init_loop() {
    }

    /*
     * Code to run ONCE when the driver hits START
     */
    @Override
    public void start() {
        // Make the robot's starting orientation the field-centric forward direction.
        headingOffset = getRawHeading();
    }

    /*
     * Code to run REPEATEDLY after the driver hits START but before they hit STOP
     */
    @Override
    public void loop() {
        /*
         * Left stick: forward/backward (y) and strafe left/right (x).
         * Right stick x: rotate.
         * Both controllers can drive. For each stick axis we use whichever controller
         * is pushed further, so the two drivers don't add together and double the speed.
         */
        boolean backButton = gamepad1.back || gamepad2.back;
        if (backButton && !backButtonPrev) {
            fieldCentric = !fieldCentric;
        }
        backButtonPrev = backButton;

        double leftStickY = stronger(gamepad1.left_stick_y, gamepad2.left_stick_y);
        double leftStickX = stronger(gamepad1.left_stick_x, gamepad2.left_stick_x);
        double rightStickX = stronger(gamepad1.right_stick_x, gamepad2.right_stick_x);
        if (fieldCentric) {
            fieldBasedDrive.setFieldCentricMotorPowers(
                    -leftStickY, -leftStickX, rightStickX, getRawHeading() - headingOffset);
        } else {
            mecanumDrive(-leftStickY, leftStickX, rightStickX);
        }

        /*
         * Set the intake power variable to equal the right trigger, minus the left trigger.
         * Each trigger outputs a signal from 0-1, with 0 as fully released, and 1 fully depressed.
         * This gives us proportional control of the intake speed. The speed increases as we pull
         * the right trigger further. It's occasionally helpful to be able to reverse the intake,
         * so we also factor in the left trigger. If the left trigger is fully depressed,
         * the intakePower variable will be -1. If the right trigger is fully depressed, the variable
         * will be 1. If the driver pulls both triggers, the intake will remain off.
         * We use this technique (creating a variable, and setting it to our control inputs) to
         * allow us to avoid setting the same motors/servos power more than once per loop. That can
         * create erratic behavior.
         */
        // Either controller's triggers work; we take the further-pulled trigger of each kind.
        double rightTrigger = Math.max(gamepad1.right_trigger, gamepad2.right_trigger);
        double leftTrigger  = Math.max(gamepad1.left_trigger,  gamepad2.left_trigger);
        intakePower = rightTrigger - leftTrigger;

        /*
         * The launch() function handles toggling the launcher wheel on/off with the right
         * bumper, setting motor velocity, and choosing the windmill power to feed the elements
         * into the launcher wheel. It also lets the driver spin the windmill clockwise by
         * holding the X button.
         */
        launch();

        /*
         * Here we set our intake motor and servos to their intake power. The order of operations
         * here is important though. The gamepad triggers define the starting point for the intake
         * power variable in each loop of our code, but inside our launch function we could also
         * change the intake power. So we give our launch function a chance to modify the
         * variable before we write it to our motor and servos.
         */
        intake.setPower(intakePower);
        leftIntakeServo.setPower(intakePower);
        rightIntakeServo.setPower(intakePower);

        /*
         * Write the windmill power once per loop, after launch() has chosen it.
         */
        windmillServo.setPower(windmillPower);

        /*
         * Show motor powers on the Driver Station via telemetry.
         */
        if (!fieldCentric) {
            telemetry.addData("Front", "left (%.2f), right (%.2f)", frontLeftPower, frontRightPower);
            telemetry.addData("Back", "left (%.2f), right (%.2f)", backLeftPower, backRightPower);
        }
        telemetry.addData("Windmill", "%.2f", windmillPower);
        telemetry.addData("Drive Mode", fieldCentric ? "Field-centric" : "Robot-centric");
        telemetry.addData("Heading", "%.1f deg", Math.toDegrees(getRawHeading() - headingOffset));
        telemetry.addData("Launcher", "%s, target %d, actual %.0f",
                launcherOn ? "ON" : "OFF", launcherTarget, launcher.getVelocity());
        telemetry.addLine();

    }

    /*
     * Code to run ONCE after the driver hits STOP
     */
    @Override
    public void stop() {
        // Continuous rotation servos keep spinning until told to stop.
        windmillServo.setPower(0);
        leftIntakeServo.setPower(0);
        rightIntakeServo.setPower(0);
    }

    /*
     * Returns whichever of the two stick values is pushed further from center.
     * Used to let either controller drive without the inputs adding together.
     */
    double stronger(double a, double b) {
        return Math.abs(a) >= Math.abs(b) ? a : b;
    }

    private double getRawHeading() {
        return imu.getAngularOrientation(
                AxesReference.INTRINSIC, AxesOrder.ZYX, AngleUnit.RADIANS).firstAngle;
    }

    void mecanumDrive(double forward, double strafe, double rotate) {
        frontLeftPower  = forward + strafe + rotate;
        backLeftPower   = forward - strafe + rotate;
        frontRightPower = forward - strafe - rotate;
        backRightPower  = forward + strafe - rotate;
    
        // Scale all powers down together if any exceeds 1.0, so the
        // wheels keep their ratios and the robot still moves in the right direction.
        double max = Math.max(1.0, Math.max(
                Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))));
    
        frontLeftPower  /= max;
        frontRightPower /= max;
        backLeftPower   /= max;
        backRightPower  /= max;
    
        frontLeft.setPower(frontLeftPower);
        frontRight.setPower(frontRightPower);
        backLeft.setPower(backLeftPower);
        backRight.setPower(backRightPower);
    }

    void launch() {
    // Buttons from both controllers are combined, so either driver can press them.
    boolean dpadUp      = gamepad1.dpad_up      || gamepad2.dpad_up;
    boolean dpadDown    = gamepad1.dpad_down    || gamepad2.dpad_down;
    boolean rightBumper = gamepad1.right_bumper || gamepad2.right_bumper;
    boolean xButton     = gamepad1.x            || gamepad2.x;
    boolean yButton     = gamepad1.y            || gamepad2.y;

    // D-pad up/down changes the target by 25 ticks/sec per press
    if (dpadUp && !dpadUpPrev)     { launcherTarget += 25; }
    if (dpadDown && !dpadDownPrev) { launcherTarget -= 25; }
    dpadUpPrev = dpadUp;
    dpadDownPrev = dpadDown;

    launcherTarget = Math.max(0, Math.min(launcherTarget, 2000));
    int launcherMin = launcherTarget - 50;

    // Right bumper toggles the launcher. We only flip the state on the moment the
    // button goes from released to pressed, so holding it down doesn't make it flicker.
    if (rightBumper && !rightBumperPrev) {
        launcherOn = !launcherOn;
    }
    rightBumperPrev = rightBumper;

    if (launcherOn) {
        launcher.setVelocity(launcherTarget);
    } else {
        launcher.setVelocity(0);
    }

    if (launcherOn && launcher.getVelocity() > launcherMin) {
        windmillPower = WINDMILL_CLOCKWISE_POWER;
    } else if (xButton) {
        windmillPower = WINDMILL_CLOCKWISE_POWER;
    // go backward windmill
    } else if (yButton) {
        windmillPower = -WINDMILL_CLOCKWISE_POWER;
    } else {
        windmillPower = 0;
    }
}


}
