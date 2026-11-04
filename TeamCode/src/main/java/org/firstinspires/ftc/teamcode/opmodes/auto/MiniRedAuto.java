package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.mechanisms.Ejector;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.ShooterManager;
import org.firstinspires.ftc.teamcode.mechanisms.Spindexer;
import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;
import org.firstinspires.ftc.teamcode.utils.ActionUtils;
import org.firstinspires.ftc.teamcode.utils.Constants;
import org.firstinspires.ftc.teamcode.utils.Utilities;

@Autonomous(name = "Mini Red Auto", group = "Autonomous")
public class MiniRedAuto extends LinearOpMode {

    private MecanumDrive drive;
    private Limelight3A limelight;
    private ShooterManager shooter;
    private Intake intake;

    private void initialize(Pose2d startPose) {
        telemetry.setMsTransmissionInterval(11);
        limelight = Utilities.initializeLimelight(hardwareMap);
        drive = new MecanumDrive(hardwareMap, startPose, limelight, telemetry);
        shooter = new ShooterManager(hardwareMap, telemetry, limelight);
        intake = new Intake(hardwareMap, telemetry);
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
            shooter.ejector.inject();
            // preload with one green directly in front of the ejector
            shooter.preload(ShooterManager.HeldBalls.GREEN, ShooterManager.HeldBalls.PURPLE, ShooterManager.HeldBalls.PURPLE);
        }

        Action move = drive.actionBuilder(startPose)
                    .lineToX(Constants.Positions.MAEndPosX)
                    .turn(Constants.Positions.MATurnAngle)
                    .build();;

        while (!isStarted()) {}
        waitForStart();

        // run the autonomous using the RoadRunner Actions API
        if (opModeIsActive()) {
            shooter.setMotif(ShooterManager.Motif.UNKNOWN);
            // this will read the motif as we move and store it in the ShooterManager object
            Actions.runBlocking(ActionUtils.priorityAction(
                    move, shooter.aprilTagAction(10)
            ));

            telemetry.addData("motif", shooter.getMotif().name());
            telemetry.update();

            intake.retain();
            intake.retain();
            Actions.runBlocking(shooter.fireAndForget());
            // let any remaining things finish
            Actions.runBlocking(ActionUtils.sleepA(5000));
            // intake.stop();
        }
    }
}
