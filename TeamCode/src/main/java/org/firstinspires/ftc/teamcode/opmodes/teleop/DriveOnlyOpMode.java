package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.drive.GoBildaPinpointDriver;

import org.firstinspires.ftc.teamcode.mechanisms.drive.MechDrive;
import org.firstinspires.ftc.teamcode.utils.GamepadController;
import org.firstinspires.ftc.teamcode.utils.GamepadController.ButtonState;
import org.firstinspires.ftc.teamcode.utils.GamepadController.ToggleButton;


@TeleOp(name="DriveOnlyOpMode", group="TeleOp")
public class DriveOnlyOpMode extends OpMode {
    // tag is used in logcat logs (Log.d()) to identify where the log is coming from
    // logcat is basically like System.out.print (standard output) except through adb
    private static final String TAG = "teamcode.drive-opmode"; // put the name of the opmode

    private static final double thresh = 0.2;

    // put any outside classes you need to use here
    private GamepadController movementController;
    private GamepadController mechanismController;
    private MechDrive drive;

    private boolean isPressed(GamepadController g, ToggleButton t) {
        return g.getButtonState(t) == ButtonState.KEY_DOWN;
    }

    // code to run once when driver hits init on phone
    @Override
    public void init() {
        movementController = new GamepadController(gamepad1);
        mechanismController = new GamepadController(gamepad2);

        drive = new MechDrive(hardwareMap);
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
        // Telemetry
        telemetry.addData("left stick y", gamepad2.left_stick_y);

        // Controls
        runControls();

        // update telemetry and odom at the end of the loop
        telemetry.update();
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
    }

    /*
     * Code to run ONCE after the driver hits STOP
     */
    @Override
    public void stop() {
//        colorSensor.stopPolling();
    }
}
