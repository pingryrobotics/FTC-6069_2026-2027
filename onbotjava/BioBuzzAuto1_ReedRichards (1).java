package org.firstinspires.ftc.teamcode;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

/*
 * Simple autonomous: drive straight forward a short distance to earn the LEAVE points,
 * then stop.
 *
 * This is time-based: the robot drives at DRIVE_POWER for DRIVE_SECONDS. The distance
 * it travels depends on your motors, wheels and battery charge, so test it on the field
 * and adjust DRIVE_SECONDS until it reliably leaves the starting area with a little margin.
 *
 * preselectTeleOp tells the Driver Station to load the TeleOp automatically once
 * autonomous ends, so the drivers don't have to pick it from the list.
 */

@Autonomous(name = "BioBuzzAuto1_ReedRichards", group = "StarterBot", preselectTeleOp = "BioBuzzTeleop5_Drive")
//@Disabled
public class BioBuzzAuto1_ReedRichards extends LinearOpMode {

    // ---- Tune these on the field ----
    static final double DRIVE_POWER = 0.4;          // 0.0 to 1.0. Slower is more consistent.
    static final double DRIVE_SECONDS = 0.8;        // how long to drive forward
    static final double START_DELAY_SECONDS = 0.0;  // wait this long first (e.g. to let a partner robot go)

    private DcMotor frontLeft = null;
    private DcMotor frontRight = null;
    private DcMotor backLeft = null;
    private DcMotor backRight = null;

    private final ElapsedTime timer = new ElapsedTime();

    @Override
    public void runOpMode() {

        /*
         * Same hardware names as the TeleOp. These must match the robot configuration.
         */
        frontLeft  = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft   = hardwareMap.get(DcMotor.class, "backLeft");
        backRight  = hardwareMap.get(DcMotor.class, "backRight");

        /*
         * Motor directions copied from BioBuzzTeleop5_Drive so that positive power
         * drives forward exactly like pushing the left stick forward in TeleOp.
         * If you ever change them in the TeleOp, change them here too.
         */
        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        // Brake so the robot stops quickly instead of coasting.
        frontLeft.setZeroPowerBehavior(BRAKE);
        frontRight.setZeroPowerBehavior(BRAKE);
        backLeft.setZeroPowerBehavior(BRAKE);
        backRight.setZeroPowerBehavior(BRAKE);

        setDrivePower(0);

        telemetry.addData("Status", "Initialized");
        telemetry.addData("Plan", "Forward at %.2f power for %.2f s", DRIVE_POWER, DRIVE_SECONDS);
        telemetry.update();

        waitForStart();

        // Optional delay before moving.
        timer.reset();
        while (opModeIsActive() && timer.seconds() < START_DELAY_SECONDS) {
            telemetry.addData("Status", "Waiting %.1f s", START_DELAY_SECONDS - timer.seconds());
            telemetry.update();
        }

        // Drive forward.
        setDrivePower(DRIVE_POWER);
        timer.reset();
        while (opModeIsActive() && timer.seconds() < DRIVE_SECONDS) {
            telemetry.addData("Status", "Driving forward");
            telemetry.addData("Time", "%.2f of %.2f s", timer.seconds(), DRIVE_SECONDS);
            telemetry.update();
        }

        // Stop.
        setDrivePower(0);
        telemetry.addData("Status", "Done");
        telemetry.update();
    }

    /*
     * Sets all four drive motors to the same power, which drives straight forward
     * (or backward if power is negative).
     */
    void setDrivePower(double power) {
        frontLeft.setPower(power);
        frontRight.setPower(power);
        backLeft.setPower(power);
        backRight.setPower(power);
    }
}
