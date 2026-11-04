package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Spindexer;
import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;
import org.firstinspires.ftc.teamcode.utils.ActionUtils;
import org.firstinspires.ftc.teamcode.utils.Utilities;

@Autonomous(name = "Template Auto", group = "Autonomous")
public class AutoTemplateOpMode extends LinearOpMode {

    private MecanumDrive drive;
    private Limelight3A limelight;

    private Intake intake;
    private Spindexer spindexer;

    private void initialize(Pose2d startPose) {
        telemetry.setMsTransmissionInterval(11);
        limelight = Utilities.initializeLimelight(hardwareMap);
        drive = new MecanumDrive(hardwareMap, startPose, limelight, telemetry);
        intake = new Intake(hardwareMap, telemetry);
        spindexer = new Spindexer(hardwareMap, telemetry);
    }

    @Override
    public void runOpMode() {

        // prepare certain actions and variables here
        Pose2d startPose = new Pose2d(0,0,0);

        // Initialize mechanisms
        if (!isStarted()) {
            initialize(startPose);
        }

        while (!isStarted()) {

        }
        waitForStart();

        // run the autonomous using the RoadRunner Actions API
        if (opModeIsActive()) {
            // Actions.runBlocking(...);
        }
    }
}
