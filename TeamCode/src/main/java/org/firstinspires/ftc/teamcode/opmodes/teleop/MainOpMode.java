package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.google.blocks.ftcrobotcontroller.runtime.obsolete.TfodCurrentGameAccess;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.Ejector;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.ShooterManager;
import org.firstinspires.ftc.teamcode.mechanisms.Spindexer;
import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;
import org.firstinspires.ftc.teamcode.utils.Constants;
import org.firstinspires.ftc.teamcode.utils.GamepadController;
import org.firstinspires.ftc.teamcode.utils.GamepadController.ButtonState;
import org.firstinspires.ftc.teamcode.utils.GamepadController.ToggleButton;
import org.firstinspires.ftc.teamcode.utils.Utilities;

import java.util.ArrayList;
import java.util.List;


@TeleOp(name="MainOpMode", group="TeleOp")
public class MainOpMode extends OpMode {
    // tag is used in logcat logs (Log.d()) to identify where the log is coming from
    // logcat is basically like System.out.print (standard output) except through adb
    private static final String TAG = "teamcode.main-opmode"; // put the name of the opmode

    private FtcDashboard dash = FtcDashboard.getInstance();
    private List<Action> runningActions = new ArrayList<>();

    // put any outside classes you need to use here
    private GamepadController movementController;
    private GamepadController mechanismController;
    private MecanumDrive drive;

    private ShooterManager shooter;
    private Limelight3A limelight;

    private boolean isPressed(GamepadController g, ToggleButton t) {
        return g.getButtonState(t) == ButtonState.KEY_DOWN;
    }

    private boolean isHeld(GamepadController g, ToggleButton t) {
        return g.getButtonState(t) == ButtonState.KEY_HOLD;
    }

    private void queueAction(Action a) {
        runningActions.add(a);
    }
    private void panicClearActions() { runningActions.clear(); }

    // code to run once when driver hits init on phone
    @Override
    public void init() {
        movementController = new GamepadController(gamepad1);
        mechanismController = new GamepadController(gamepad2);
        limelight = Utilities.initializeLimelight(hardwareMap);

        // TODO: test that this actually works lololol
        // TODO: either localize with vision or only use vision for an initial estimate. idk
        // ref https://learnroadrunner.com/advanced.html#transferring-pose-between-opmodes
        drive = new MecanumDrive(hardwareMap, Constants.Transfer.END_AUTO_POSE, limelight, telemetry);

        shooter = new ShooterManager(hardwareMap, telemetry, limelight);
        shooter.reset();
    }

    // code to loop after init is pressed and before start is pressed
    @Override
    public void init_loop() {}

    // code to run once when driver hits start
    @Override
    public void start() {
        // TODO: test that this actually Works (as well as Constants.Transfer.END_AUTO_POSE)
        shooter.setMotif(Constants.Transfer.MOTIF);
        // this will noop if we set correctly so just always queue
        // side doesn't matter lol
        queueAction(shooter.aprilTagAction(Constants.Side.BLUE, 30));
    }

    // code to loop while opmode is running
    @Override
    public void loop() {
        TelemetryPacket packet = new TelemetryPacket();
        // Telemetry
        telemetry.addData("odom X", drive.localizer.getPose().position.x);
        telemetry.addData("odom Y", drive.localizer.getPose().position.y);
        telemetry.addData("odom H", drive.localizer.getPose().heading.toDouble());
        telemetry.addData("left stick y", gamepad2.left_stick_y);
        telemetry.addData("motif", shooter.getMotif().name());
    
        // Controls
        runControls(packet);

        // update telemetry and odom at the end of the loop
        shooter.updateTelemetry();
        telemetry.update();
        drive.localizer.update();
        dash.sendTelemetryPacket(packet);
    }

    public void runControls(TelemetryPacket packet) {
        // button states need to be updated each loop for controls to work
        movementController.updateButtonStates();
        mechanismController.updateButtonStates();

        // -----------------------------------------------------------------------------------------
        // begin drive

        double lsy = gamepad1.left_stick_y;
        double lsx = gamepad1.left_stick_x;
        double rsx = gamepad1.right_stick_x;
        if (gamepad1.right_trigger >= Constants.CONTROLLER_TRIGGER_THRESHOLD) {
            rsx /= 2;
            lsy /= 2;
            lsx /= 2;
        }
        drive.setDrivePowers(lsx, lsy, rsx);

        // end drive
        // -----------------------------------------------------------------------------------------
        // begin mechanism inputs

        if (gamepad2.right_trigger > Constants.CONTROLLER_TRIGGER_THRESHOLD
         || gamepad1.right_trigger > Constants.CONTROLLER_TRIGGER_THRESHOLD) {
            shooter.intake();
        } else if (gamepad2.left_trigger > Constants.CONTROLLER_TRIGGER_THRESHOLD
                || gamepad1.left_trigger > Constants.CONTROLLER_TRIGGER_THRESHOLD) {
            shooter.intakeStop();
        } else if (isPressed(mechanismController, ToggleButton.BACK_BUTTON)
                || isPressed(movementController, ToggleButton.BACK_BUTTON)) {
            shooter.retain();
        }

        if (isPressed(movementController, ToggleButton.A)) {
            queueAction(shooter.fireAndForget());
        } else if (isPressed(movementController, ToggleButton.B)) {
            panicClearActions();
            shooter.shooter.stop();
            shooter.intakeStop();
            shooter.reset();
        }

        // just in case
        // TODO: stupid hack remove me
        if (isPressed(movementController, ToggleButton.Y)) {
            if (Constants.Motors.EJECTOR_BETWEEN_ROTATIONS_TIME_MS == 500) {
                Constants.Motors.EJECTOR_BETWEEN_ROTATIONS_TIME_MS = 2000;
                Constants.Motors.EJECTOR_ACTION_DEFAULT_TIMEOUT_SECONDS = 1.5;
            } else {
                Constants.Motors.EJECTOR_BETWEEN_ROTATIONS_TIME_MS = 500;
                Constants.Motors.EJECTOR_ACTION_DEFAULT_TIMEOUT_SECONDS = 0.4;
            }
        }

        if (isPressed(mechanismController, ToggleButton.LEFT_BUMPER)
         || isPressed(movementController, ToggleButton.LEFT_BUMPER)) {
            queueAction(shooter.rotateBySixth(Spindexer.Direction.CLOCKWISE));
        }
        if (isPressed(mechanismController, ToggleButton.RIGHT_BUMPER)
         || isPressed(movementController, ToggleButton.RIGHT_BUMPER)) {
            queueAction(shooter.rotateBySixth(Spindexer.Direction.COUNTERCLOCKWISE));
        }

        if (gamepad2.left_stick_y > 0.5 || isPressed(movementController, ToggleButton.X)) {
            shooter.outtake();
        }

        if (isPressed(mechanismController, ToggleButton.DPAD_LEFT)
         || isPressed(movementController, ToggleButton.DPAD_LEFT)) {
            shooter.spindexer.stop();
            // shooter.spindexer.resetEncoder();
        }

        if (isPressed(mechanismController, ToggleButton.A)) {
            shooter.eject();
        } else if (isPressed(mechanismController, ToggleButton.B)) {
            shooter.reset();
        }

        if (isPressed(mechanismController, ToggleButton.X)) {
            shooter.shooter.shoot();
        } else if (isPressed(mechanismController, ToggleButton.Y)) {
            shooter.shooter.stop();
        }

        // EMERGENCY ONLY
        if (isPressed(movementController, ToggleButton.DPAD_RIGHT)) {
            shooter.emergencyToggleSpindexerState();
        }

        if (isPressed(mechanismController, ToggleButton.DPAD_UP) || isPressed(movementController, ToggleButton.DPAD_UP)) {
            Constants.Motors.ADJUSTABLE_SHOOTER_POWER += Constants.Motors.SHOOTER_POWER_ADJUSTMENT;
        } else if (isPressed(mechanismController, ToggleButton.DPAD_DOWN) || isPressed(movementController, ToggleButton.DPAD_DOWN)) {
            Constants.Motors.ADJUSTABLE_SHOOTER_POWER -= Constants.Motors.SHOOTER_POWER_ADJUSTMENT;
        } else if (isPressed(mechanismController, ToggleButton.DPAD_RIGHT) || isPressed(movementController, ToggleButton.DPAD_RIGHT)) {
            Constants.Motors.ADJUSTABLE_SHOOTER_POWER = Constants.Motors.SHOOTER_POWER;
        }

        // add actions with runningActions.add(action);

        // end mechanism inputs
        // -----------------------------------------------------------------------------------------
        // begin run actions

        List<Action> newActions = new ArrayList<>();
        for (Action action : runningActions) {
            action.preview(packet.fieldOverlay());
            if (action.run(packet)) newActions.add(action);
        }
        runningActions = newActions;

        // end run actions
        // -----------------------------------------------------------------------------------------
    }

    /*
     * Code to run ONCE after the driver hits STOP
     */
    @Override
    public void stop() {
//        colorSensor.stopPolling();
    }
}
