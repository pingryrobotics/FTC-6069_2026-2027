package org.firstinspires.ftc.teamcode;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name = "BioBuzzAuto2_SueStorm", group = "StarterBot")
public class BioBuzzAuto2_SueStorm extends LinearOpMode {

    // Tune these on the field
    static final double DRIVE_POWER = 0.5;
    static final double STRAFE_LEFT_SECONDS = 1.0;
    static final int LAUNCHER_TARGET = 375;
    static final int LAUNCHER_TOLERANCE = 50;
    static final double SPIN_UP_TIMEOUT_SECONDS = 3.0;
    static final double SHOOT_SECONDS = 5.0;
    static final double WINDMILL_CLOCKWISE_POWER = -1.0;
    static final double PARK_FORWARD = 1.0;
    static final double PARK_STRAFE = 0.0;
    static final double PARK_SECONDS = 1.0;

    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor backLeft;
    private DcMotor backRight;
    private DcMotorEx launcher;
    private CRServo windmillServo;

    /**
     * Function to run the autonomous: strafe left, shoot 3 balls, park.
     */
    @Override
    public void runOpMode() {
        initHardware();
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        driveForTime(0, -DRIVE_POWER, 0, STRAFE_LEFT_SECONDS);
        shootBalls();
        driveForTime(PARK_FORWARD * DRIVE_POWER, PARK_STRAFE * DRIVE_POWER, 0, PARK_SECONDS);
        stopAll();
    }

    /**
     * Function to map and configure the hardware the same way as the teleop.
     */
    void initHardware() {
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        windmillServo = hardwareMap.get(CRServo.class, "windmillServo");

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        frontLeft.setZeroPowerBehavior(BRAKE);
        frontRight.setZeroPowerBehavior(BRAKE);
        backLeft.setZeroPowerBehavior(BRAKE);
        backRight.setZeroPowerBehavior(BRAKE);

        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(40, 0, 0, 12.5));
        windmillServo.setPower(0);
    }

    /**
     * Function to drive in one direction for a set time, then stop.
     * @param forward forward power, negative is backward
     * @param strafe strafe power, negative is left
     * @param rotate rotation power, negative is counterclockwise
     * @param seconds how long to drive
     */
    void driveForTime(double forward, double strafe, double rotate, double seconds) {
        ElapsedTime timer = new ElapsedTime();
        mecanumDrive(forward, strafe, rotate);
        while (opModeIsActive() && timer.seconds() < seconds) {
            telemetry.addData("Driving", "%.1f / %.1f s", timer.seconds(), seconds);
            telemetry.update();
        }
        mecanumDrive(0, 0, 0);
    }

    /**
     * Function to set the four wheel powers for a mecanum drive.
     * @param forward forward power
     * @param strafe strafe power
     * @param rotate rotation power
     */
    void mecanumDrive(double forward, double strafe, double rotate) {
        double frontLeftPower = forward + strafe + rotate;
        double backLeftPower = forward - strafe + rotate;
        double frontRightPower = forward - strafe - rotate;
        double backRightPower = forward + strafe - rotate;

        // Scale down together if any power exceeds 1.0
        double max = Math.max(1.0, Math.max(
                Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))));

        frontLeft.setPower(frontLeftPower / max);
        frontRight.setPower(frontRightPower / max);
        backLeft.setPower(backLeftPower / max);
        backRight.setPower(backRightPower / max);
    }

    /**
     * Function to spin up the launcher and feed the balls with the windmill.
     */
    void shootBalls() {
        int launcherMin = LAUNCHER_TARGET - LAUNCHER_TOLERANCE;
        ElapsedTime timer = new ElapsedTime();
        launcher.setVelocity(LAUNCHER_TARGET);

        // Wait for the wheel to reach speed
        while (opModeIsActive() && launcher.getVelocity() <= launcherMin
                && timer.seconds() < SPIN_UP_TIMEOUT_SECONDS) {
            telemetry.addData("Launcher", "spinning up, actual %.0f", launcher.getVelocity());
            telemetry.update();
        }

        // Feed only while the wheel is at speed, like the teleop
        timer.reset();
        while (opModeIsActive() && timer.seconds() < SHOOT_SECONDS) {
            boolean atSpeed = launcher.getVelocity() > launcherMin;
            windmillServo.setPower(atSpeed ? WINDMILL_CLOCKWISE_POWER : 0);
            telemetry.addData("Launcher", "shooting, actual %.0f", launcher.getVelocity());
            telemetry.update();
        }

        windmillServo.setPower(0);
        launcher.setVelocity(0);
    }

    /**
     * Function to stop every motor and servo at the end of the run.
     */
    void stopAll() {
        mecanumDrive(0, 0, 0);
        launcher.setVelocity(0);
        windmillServo.setPower(0);
    }
}
