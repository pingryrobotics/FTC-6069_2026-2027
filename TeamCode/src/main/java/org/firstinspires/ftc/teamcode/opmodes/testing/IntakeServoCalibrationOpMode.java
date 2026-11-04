package org.firstinspires.ftc.teamcode.opmodes.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.reference_code.Intake;
import org.firstinspires.ftc.teamcode.utils.GamepadController;
import org.firstinspires.ftc.teamcode.utils.GamepadController.ButtonState;
import org.firstinspires.ftc.teamcode.utils.GamepadController.ToggleButton;


@TeleOp(name="Testing: Intake Servo Calibration OpMode", group="Testing")

public class IntakeServoCalibrationOpMode extends OpMode {
    // tag is used in logcat logs (Log.d()) to identify where the log is coming from
    // logcat is basically like System.out.print (standard output) except through adb
    private static final String TAG = "teamcode.test_opmode"; // put the name of the opmode

    // put any outside classes you need to use here
    private GamepadController mechanismController;
    private int whichOne;
    private final int TOTAL_SERVOS = 1;
    private Intake intake;

    // code to run once when driver hits init on phone
    @Override
    public void init() {
        mechanismController = new GamepadController(gamepad1);
        intake = new Intake(hardwareMap);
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
            intake.up();
        } else if (mechanismController.getButtonState(ToggleButton.DPAD_LEFT) == ButtonState.KEY_DOWN) {
            intake.down();
        } else if (mechanismController.getButtonState(ToggleButton.DPAD_UP) == ButtonState.KEY_DOWN) {
            intake.incrementPivot(0.01);
        } else if (mechanismController.getButtonState(ToggleButton.DPAD_DOWN) == ButtonState.KEY_DOWN) {
            intake.incrementPivot(-0.01);
        }

        if (mechanismController.getButtonState(ToggleButton.B) == ButtonState.KEY_HOLD) {
            intake.intake();
        } else if (mechanismController.getButtonState(ToggleButton.A) == ButtonState.KEY_HOLD) {
            intake.outtake();
        } else intake.stop();

        if (gamepad2.b) {
            intake.retract();
        } else if (gamepad2.a) {
            intake.extend();
        }

        if (gamepad2.dpad_down) {
            intake.extendBruh();
        } else if (gamepad2.dpad_up) {
            intake.exte();
        } else if (gamepad2.dpad_right) {
            intake.retractBruh();
        } else if (gamepad2.dpad_left) {
            intake.retr();
        }

        telemetry.addData("Pivot position: ", intake.getPivot());
    }


    /*
     * Code to run ONCE after the driver hits STOP
     */
    @Override
    public void stop() {
    }


}
