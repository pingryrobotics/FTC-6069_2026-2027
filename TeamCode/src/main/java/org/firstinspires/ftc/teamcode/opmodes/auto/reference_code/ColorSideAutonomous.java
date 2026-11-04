package org.firstinspires.ftc.teamcode.opmodes.auto.reference_code;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.utils.ActionUtils;
import org.firstinspires.ftc.teamcode.mechanisms.reference_code.Intake;
import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;

/**
 * Commented autonomous opmode for the 2024-2025 season that picks up blocks
 * from the Human Player side of the field and drops them off
 * to the Human Player for clips to be attached.
 * 
 * Other opmodes probably will not be as well-commented. This opmode aims to
 * provide a reference on why things are the way they are in other opmodes
 * and a base for how to design more in the future (hopefully our autonomous
 * codebase stays strong now that we know how to properly work RoadRunner).
 * 
 * Please see the RoadRunner documentation for more:
 * https://rr.brott.dev/docs/v1-0/installation/
 * 
 * Also see the highly useful utilities in mechanisms.ActionUtils.
 * 
 * @author Christian Zhou-Zheng
 * @author Team 6069
 * @version 0.1.0
 * @since 2024-10-30
 * @see ActionUtils
 */
@Autonomous(name = "Color Side Auto", group = "Autonomous")
public class ColorSideAutonomous extends LinearOpMode {

    // declare instance variables for your mechanisms.
    // we do this so we can have a separate initialize() method
    private Intake intake;
    // we always use PinpointDrive (from RoadRunner) for autonomous
    private MecanumDrive drive;

    /**
     * Initializes the mechanisms used in the autonomous opmode.
     * 
     * @see Intake
     */
    private void initialize() {
        intake = new Intake(hardwareMap);
        drive = new MecanumDrive(hardwareMap, new Pose2d(0, 0, 0), null, telemetry);
    }

    /**
     * Runs the autonomous opmode.
     * 
     * @see LinearOpMode
     */
    @Override
    public void runOpMode() {

        // Initialize mechanisms
        if (!isStarted()) {
            initialize();
        }

        waitForStart();

        // this is only technically correct (MeepMeep-wise) for red side
        // but because field is mirrored and positioning is relative itdm
        double heading = Math.PI / 2;
        // start horizontally aligned with the block closest to the center.
        // TODO: is it more consistent to start in the corner?
        Pose2d startPose = new Pose2d(48, -60, heading);

        // run the autonomous using the RoadRunner Actions API
        if (opModeIsActive()) {
            // Action to pick up all three field blocks on the Human Player side
            Action runNearSideBlocks = drive.actionBuilder(startPose)
                    // pick up first block
                    .lineToY(-52)
                    // always end trajectory during sequential/blocking actions!
                    // no need to when doing parallel actions, however
                    .endTrajectory()
                    // stopAndAdd lets you put any Action in a trajectory
                    // .stopAndAdd(AutonomousActions.getBlock(intake, null, null))
                    // pick up second block
                    .strafeTo(new Vector2d(65, -52))
                    .endTrajectory()
                    // .stopAndAdd(AutonomousActions.getBlock(intake, null, null))
                    // pick up third block:
                    // need to move around since it's on the wall
                    .strafeToLinearHeading(new Vector2d(40.5, -25), 0)
                    // VERY VERY important here to end the trajectory
                    // since otherwise, you try to do a 90 degree turn
                    // after this, which would require infinite acceleration.
                    // RoadRunner does not like this and will complain!
                    .endTrajectory()
                    // .stopAndAdd(AutonomousActions.getBlock(intake, null, null))
                    // return to drop off block
                    .strafeToLinearHeading(new Vector2d(50, -54), heading)
                    .build();
            // TODO: if adding code to go to center, make that a different Action
            Actions.runBlocking(runNearSideBlocks);
        }
    }
}
