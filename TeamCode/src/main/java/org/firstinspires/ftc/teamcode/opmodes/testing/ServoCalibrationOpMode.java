package org.firstinspires.ftc.teamcode.opmodes.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.reference_code.Bucket;
import org.firstinspires.ftc.teamcode.utils.GamepadController;
import org.firstinspires.ftc.teamcode.utils.GamepadController.ButtonState;
import org.firstinspires.ftc.teamcode.utils.GamepadController.ToggleButton;


@TeleOp(name="Testing: Servo Calibration OpMode", group="Testing")

public class ServoCalibrationOpMode extends OpMode {
    // tag is used in logcat logs (Log.d()) to identify where the log is coming from
    // logcat is basically like System.out.print (standard output) except through adb
    private static final String TAG = "teamcode.test_opmode"; // put the name of the opmode

    // put any outside classes you need to use here
    private GamepadController mechanismController;
    private int whichOne;
    private final int TOTAL_SERVOS = 1;
    private Bucket bucket;

    // code to run once when driver hits init on phone
    @Override
    public void init() {
        mechanismController = new GamepadController(gamepad1);
        bucket = new Bucket(hardwareMap);
    }

    // code to loop after init is pressed and before start is pressed
    @Override
    public void init_loop() {
    }

    // code to run once when driver hits start
    @Override
    public void start() {
    }

    // code to loop while opmode is running
    @Override
    public void loop() {

        runControls();


        // update telemetry at the end of the loop
        telemetry.update();
    }

    /**
     * Updates buttons and does controls when buttons are pressed
     */
    public void runControls() {
        // button states need to be updated each loop for controls to work
        mechanismController.updateButtonStates();

        if (mechanismController.getButtonState(ToggleButton.DPAD_RIGHT) == ButtonState.KEY_DOWN) {

            bucket.increment(0.01);
        } else if (mechanismController.getButtonState(ToggleButton.DPAD_LEFT) == ButtonState.KEY_DOWN) {
            bucket.increment(-0.01);
        } else if (mechanismController.getButtonState(ToggleButton.B) == ButtonState.KEY_DOWN) {
            bucket.flipUp();
        } else if (mechanismController.getButtonState(ToggleButton.A) == ButtonState.KEY_DOWN) {
            bucket.flipBack();
        } else if (mechanismController.getButtonState(ToggleButton.X) == ButtonState.KEY_DOWN) {
            bucket.reset();
        }

        telemetry.addData("Right position: ", bucket.getFlipRight());
        telemetry.addData("Left position: ", bucket.getFlipLeft());
    }


    /*
     * Code to run ONCE after the driver hits STOP
     */
    @Override
    public void stop() {
    }


}
