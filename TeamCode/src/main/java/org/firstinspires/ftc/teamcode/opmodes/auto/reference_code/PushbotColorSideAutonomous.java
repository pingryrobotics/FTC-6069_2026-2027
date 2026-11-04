package org.firstinspires.ftc.teamcode.opmodes.auto.reference_code;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.TrajectoryActionBuilder;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.mechanisms.reference_code.Bucket;
import org.firstinspires.ftc.teamcode.mechanisms.reference_code.Intake;
import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;
import org.firstinspires.ftc.teamcode.utils.ActionUtils;

@Autonomous(name = "Pushbot Color Side Auto", group = "Autonomous")
public class PushbotColorSideAutonomous extends LinearOpMode {

    private MecanumDrive drive;
    private Intake intake;
    private Bucket bucket;

    private void initialize() {
        drive = new MecanumDrive(hardwareMap, new Pose2d(0, 0, 0), null, telemetry);
        intake = new Intake(hardwareMap);
        bucket = new Bucket(hardwareMap);
    }

    @Override
    public void runOpMode() {

        // Initialize mechanisms
        if (!isStarted()) {
            initialize();
        }

        // this is only technically correct (MeepMeep-wise) for red side
        // but because field is mirrored and positioning is relative itdm
        double heading = Math.PI / 2;
        // starting from the corner is illegal. fuck!
        // TODO: tune positionX
        TrajectoryActionBuilder sideStart = drive.actionBuilder(new Pose2d(28, -60, heading))
                .splineToConstantHeading(new Vector2d(36, -10), heading);

        TrajectoryActionBuilder afterNearSideBlocks = drive.actionBuilder(new Pose2d(66, -56, heading));

        // Action to pick up all three field blocks on the Human Player side
        Action nearSideBlocks = sideStart
                .splineToConstantHeading(new Vector2d(48, -30), -heading)
                .splineToConstantHeading(new Vector2d(48, -55), heading)
                // second block
                .splineToConstantHeading(new Vector2d(48, -10), heading)
                .splineToConstantHeading(new Vector2d(66, -20), -heading)
                .splineToConstantHeading(new Vector2d(62, -55), heading)
                .endTrajectory()
                // third block
                .splineToConstantHeading(new Vector2d(62, -20), heading)
                .splineToConstantHeading(new Vector2d(70, -15), 0)
                .splineToConstantHeading(new Vector2d(70, -60), heading)
                // set up alignment
                .splineToConstantHeading(new Vector2d(70, -50), heading)
                .splineToConstantHeading(new Vector2d(90, -45), 0)
                //
                .build();

        Action runToCenter = afterNearSideBlocks
                .strafeToConstantHeading(new Vector2d(30, -56))
                .splineToConstantHeading(new Vector2d(-5, -26), heading)
                .build();

        SequentialAction theOpMode = new SequentialAction(
                ActionUtils.asParallel(
                        intake::retract,
                        ActionUtils.to(nearSideBlocks)
                )//,
                // runToCenter,
                // AutonomousActions.getBlock(intake, null)
        );

        // TODO after that: figure out which color we have and decide what to do from there

        waitForStart();

        // run the autonomous using the RoadRunner Actions API
        if (opModeIsActive()) {
            Actions.runBlocking(theOpMode);
        }
    }
}
