package org.firstinspires.ftc.teamcode.opmodes.auto;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;

/** Drives forward with Pinpoint localization, then shoots the preloaded balls. */
@Config
@Autonomous(name = "Jean Grey", group = "Autonomous")
public class JeanGrey extends LinearOpMode {
    private static final int BALLS_TO_SHOOT = 4;
    private static final int LAUNCHER_TARGET = 375;
    private static final int LAUNCHER_TOLERANCE = 50;
    private static final double WINDMILL_CLOCKWISE_POWER = -1.0;
    private static final double SPIN_UP_TIMEOUT_SECONDS = 3.0;
    public static double DRIVE_FORWARD_DISTANCE_INCHES = 12.0;
    public static double FEED_SECONDS = 5.0 * BALLS_TO_SHOOT / 3.0;

    private static final Pose2d START_POSE = new Pose2d(0, 0, 0);

    private MecanumDrive drive;
    private DcMotorEx launcher;
    private CRServo windmillServo;

    @Override
    public void runOpMode() {
        drive = new MecanumDrive(hardwareMap, START_POSE, null, telemetry);
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        windmillServo = hardwareMap.get(CRServo.class, "windmillServo");

        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launcher.setPIDFCoefficients(
                DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(40, 0, 0, 12.5)
        );
        launcher.setVelocity(0);
        windmillServo.setPower(0);

        telemetry.addData("Status", "Ready to shoot %d balls", BALLS_TO_SHOOT);
        telemetry.addData("Forward distance", "%.1f in", DRIVE_FORWARD_DISTANCE_INCHES);
        telemetry.update();
        waitForStart();

        try {
            if (opModeIsActive()) {
                Actions.runBlocking(new SequentialAction(
                        drive.actionBuilder(START_POSE)
                                .lineToX(START_POSE.position.x + DRIVE_FORWARD_DISTANCE_INCHES)
                                .build(),
                        new TimedShootBallsAction()
                ));
            }
        } finally {
            windmillServo.setPower(0);
            launcher.setVelocity(0);
        }
    }

    /** Uses the TeleOp launcher control and feeds for a tunable duration. */
    private final class TimedShootBallsAction implements Action {
        private final ElapsedTime spinUpTimer = new ElapsedTime();
        private final ElapsedTime feedTimer = new ElapsedTime();
        private boolean hasStarted;
        private boolean feeding;

        @Override
        public boolean run(@NonNull TelemetryPacket packet) {
            if (!opModeIsActive()) {
                return false;
            }

            if (!hasStarted) {
                spinUpTimer.reset();
                hasStarted = true;
            }

            launcher.setVelocity(LAUNCHER_TARGET);
            double actualVelocity = launcher.getVelocity();
            boolean atSpeed = actualVelocity > LAUNCHER_TARGET - LAUNCHER_TOLERANCE;

            if (!feeding && (atSpeed || spinUpTimer.seconds() >= SPIN_UP_TIMEOUT_SECONDS)) {
                feeding = true;
                feedTimer.reset();
            }

            boolean shouldFeed = feeding && atSpeed && feedTimer.seconds() < FEED_SECONDS;
            windmillServo.setPower(shouldFeed ? WINDMILL_CLOCKWISE_POWER : 0);

            telemetry.addData("Status", feeding ? "Timed feed" : "Spinning up launcher");
            telemetry.addData("Launcher", "target %d, actual %.0f", LAUNCHER_TARGET, actualVelocity);
            telemetry.addData("Feed time", "%.1f / %.1f s",
                    feeding ? feedTimer.seconds() : 0, FEED_SECONDS);
            telemetry.update();

            if (feeding && feedTimer.seconds() >= FEED_SECONDS) {
                windmillServo.setPower(0);
                launcher.setVelocity(0);
                return false;
            }
            return true;
        }
    }
}
