package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.PoseVelocity2d;
import com.qualcomm.hardware.bosch.BHI260IMU;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.mechanisms.ColorSensor;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Spindexer;
import org.firstinspires.ftc.teamcode.mechanisms.drive.GoBildaPinpointDriver;

import org.firstinspires.ftc.teamcode.mechanisms.drive.MechDrive;
import org.firstinspires.ftc.teamcode.roadrunner.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.utils.GamepadController;
import org.firstinspires.ftc.teamcode.utils.GamepadController.ButtonState;
import org.firstinspires.ftc.teamcode.utils.GamepadController.ToggleButton;


@TeleOp(name="TuningOpMode", group="TeleOp")
public class TuningOpMode extends OpMode {
    // tag is used in logcat logs (Log.d()) to identify where the log is coming from
    // logcat is basically like System.out.print (standard output) except through adb
    private static final String TAG = "teamcode.tuning-opmode"; // put the name of the opmode

    private static final double thresh = 0.2;

    // put any outside classes you need to use here
    private GamepadController movementController;
    private GamepadController mechanismController;
    private MechDrive drive;
    private PinpointLocalizer localizer;
    private Intake intake;
    private Spindexer spindexer;
    private ColorSensor sensor;
    private BHI260IMU imu;

    private boolean isPressed(GamepadController g, ToggleButton t) {
        return g.getButtonState(t) == ButtonState.KEY_DOWN;
    }

    // code to run once when driver hits init on phone
    @Override
    public void init() {
        movementController = new GamepadController(gamepad1);
        mechanismController = new GamepadController(gamepad2);

        drive = new MechDrive(hardwareMap);

        imu = hardwareMap.get(BHI260IMU.class, "imu");
        imu.initialize(new IMU.Parameters(
                        new RevHubOrientationOnRobot(
                                RevHubOrientationOnRobot.LogoFacingDirection.LEFT,
                                RevHubOrientationOnRobot.UsbFacingDirection.UP
                        )
                )
        );
        localizer = new PinpointLocalizer(hardwareMap, 0.002, new Pose2d(0,0,0), imu);

        // TODO: The IMU is perfectly fine and does not make a difference.
        // TODO: The tuning OpMode is actually reading the **Pinpoint IMU** for its messed-up values.
        // TODO: This implies that the problem lies with the Pinpoint IMU and not with the BHI260.
        // TODO: So if you replace the Pinpoint IMU with the onboard one one, and ensure that the Pinpoint
        // TODO: heading readings are otherwise correct using this OpMode, you should be good.
        // imu = hardwareMap.get(BHI260IMU.class, "imu");

        intake = new Intake(hardwareMap, telemetry);
        spindexer = new Spindexer(hardwareMap, telemetry);
        sensor = new ColorSensor(hardwareMap, telemetry);
    }

    // code to loop after init is pressed and before start is pressed
    @Override
    public void init_loop() {}

    // code to run once when driver hits start
    @Override
    public void start() {
        //colorSensor.startPolling();
    }

    // code to loop while opmode is running
    @Override
    public void loop() {
        PoseVelocity2d vel = localizer.update();
        Pose2d pose = localizer.getPose();
        // Telemetry
        telemetry.addData("odom X", pose.position.x);  // inches
        telemetry.addData("odom Y", pose.position.y);  // inches
        // TODO do I make sense?
        telemetry.addData("odom H", pose.heading.toDouble());  // radians
        // TODO do I make sense?
        telemetry.addData("odom AV", vel.angVel);
        telemetry.addData("left stick y", gamepad2.left_stick_y);


        YawPitchRollAngles robotOrientation;
        robotOrientation = imu.getRobotYawPitchRollAngles();

// Now use these simple methods to extract each angle
// (Java type double) from the object you just created:
        double Yaw   = robotOrientation.getYaw(AngleUnit.RADIANS);
        double Pitch = robotOrientation.getPitch(AngleUnit.RADIANS);
        double Roll  = robotOrientation.getRoll(AngleUnit.RADIANS);

        telemetry.addData("imu yaw", Yaw);
        telemetry.addData("imu Pitch", Pitch);
        telemetry.addData("imu Roll", Roll);

        // Controls
        runControls();

        // update telemetry and odom at the end of the loop
        telemetry.update();
        // odom.update();
    }

    public void runControls() {
        // button states need to be updated each loop for controls to work
        movementController.updateButtonStates();
        mechanismController.updateButtonStates();

        double lsy = gamepad1.left_stick_y;
        double lsx = gamepad1.left_stick_x;
        double rsx = gamepad1.right_stick_x;
        if (gamepad1.right_trigger >= thresh) {
            rsx /= 2;
            lsy /= 2;
            lsx /= 2;
        }
        drive.setDrivePowers(lsx, lsy, rsx);

        // mech stuff
        spindexer.updateTelemetry();
        sensor.updateTelemetry();

        if (gamepad2.right_bumper) {
            intake.intake();
        } else if (gamepad2.left_bumper) {
            intake.stop();
        } // else continue with what it was doing

        if (isPressed(mechanismController, ToggleButton.DPAD_LEFT)) {
            spindexer.stop();
            spindexer.resetEncoder();
        }

        if (isPressed(movementController, ToggleButton.A)) {
            localizer.driver.resetPosAndIMU();
        }
    }

    /*
     * Code to run ONCE after the driver hits STOP
     */
    @Override
    public void stop() {
//        colorSensor.stopPolling();
    }
}
