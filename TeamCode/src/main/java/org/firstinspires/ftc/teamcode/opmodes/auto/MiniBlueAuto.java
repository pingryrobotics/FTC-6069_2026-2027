package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.ShooterManager;
import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;
import org.firstinspires.ftc.teamcode.utils.ActionUtils;
import org.firstinspires.ftc.teamcode.utils.Constants;
import org.firstinspires.ftc.teamcode.utils.Utilities;

@Autonomous(name = "Mini Blue Auto", group = "Autonomous")
public class MiniBlueAuto extends LinearOpMode {

    private MecanumDrive drive;
    private Limelight3A limelight;
    private ShooterManager shooter;

    private void initialize(Pose2d startPose) {
        telemetry.setMsTransmissionInterval(11);
        limelight = Utilities.initializeLimelight(hardwareMap);
        drive = new MecanumDrive(hardwareMap, startPose, limelight, telemetry);
        shooter = new ShooterManager(hardwareMap, telemetry, limelight);
    }

    @Override
    public void runOpMode() {

        // prepare certain actions and variables here
        Pose2d startPose = new Pose2d(
                Constants.Positions.MAStartPosX,
                Constants.Positions.MAStartPosY,
                Constants.Positions.MAStartHeading
        );

        // Initialize mechanisms
        if (!isStarted()) {
            initialize(startPose);
            shooter.reset();
            // preload with one green directly in front of the ejector
            shooter.preload(ShooterManager.HeldBalls.GREEN, ShooterManager.HeldBalls.PURPLE, ShooterManager.HeldBalls.PURPLE);
        }

        Action move = drive.actionBuilder(startPose)
                    .strafeTo(new Vector2d(Constants.Positions.MAEndPosXBlue, Constants.Positions.MAStartPosY))
                    .stopAndAdd(shooter.aprilTagAction(Constants.Side.BLUE, 5))
                    .turn(Constants.Positions.MABlueTurnAngle)
                    .build();;

        while (!isStarted()) {}
        waitForStart();

        // run the autonomous using the RoadRunner Actions API
        if (opModeIsActive()) {
            shooter.setMotif(ShooterManager.Motif.UNKNOWN);
            // this will read the motif as we move and store it in the ShooterManager object
            Actions.runBlocking(move);

            shooter.retain();
            Actions.runBlocking(shooter.fireAndForget());
            shooter.intakeStop();
            Actions.runBlocking(drive.actionBuilder(new Pose2d(0,0,0))
                    .strafeTo(new Vector2d(0,10)).build());
        }
    }
}
