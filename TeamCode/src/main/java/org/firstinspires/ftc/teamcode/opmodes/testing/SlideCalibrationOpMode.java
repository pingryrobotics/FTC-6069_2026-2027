package org.firstinspires.ftc.teamcode.opmodes.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.reference_code.LinearSlide;
import org.firstinspires.ftc.teamcode.utils.GamepadController;
import org.firstinspires.ftc.teamcode.utils.GamepadController.ButtonState;
import org.firstinspires.ftc.teamcode.utils.GamepadController.ToggleButton;


@TeleOp(name="Testing: Slide Calibration OpMode", group="Testing")

public class SlideCalibrationOpMode extends OpMode {
    // tag is used in logcat logs (Log.d()) to identify where the log is coming from
    // logcat is basically like System.out.print (standard output) except through adb
    private static final String TAG = "teamcode.test_opmode"; // put the name of the opmode

    // put any outside classes you need to use here
    private GamepadController mechanismController;
    private LinearSlide slides;

    // code to run once when driver hits init on phone
    @Override
    public void init() {
        mechanismController = new GamepadController(gamepad1);
        slides = new LinearSlide(hardwareMap, telemetry);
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

        if (gamepad1.right_trigger >= 0.2) {
            slides.extend();
        } else if (gamepad1.left_trigger >= 0.2 && slides.isSafeToRetract()) {
            slides.retract();
        } else if (mechanismController.getButtonState(ToggleButton.DPAD_DOWN) == ButtonState.KEY_DOWN) {
            slides.toIntakePosition();
        } else if (mechanismController.getButtonState(ToggleButton.DPAD_UP) == ButtonState.KEY_DOWN) {
            slides.toMaxPosition();
        } else if (mechanismController.getButtonState(ToggleButton.DPAD_RIGHT) == ButtonState.KEY_HOLD) {
            slides.toMidPosition();
        } else if (!slides.isRunningAnywhere()) {
            slides.stop();
        }



        telemetry.addData("Left encoder position: ", slides.getEncoderPositionLeft());
        telemetry.addData("Right encoder position: ", slides.getEncoderPositionRight());
        telemetry.addData("Left motor power: ", slides.getLeftMotor().getPower());
        telemetry.addData("Right motor power: ", slides.getRightMotor().getPower());
    }


    /*
     * Code to run ONCE after the driver hits STOP
     */
    @Override
    public void stop() {
    }


}
