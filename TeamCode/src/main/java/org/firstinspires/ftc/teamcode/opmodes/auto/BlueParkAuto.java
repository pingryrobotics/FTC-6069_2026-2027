package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.acmerobotics.roadrunner.ParallelAction;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;
import org.firstinspires.ftc.teamcode.utils.ActionUtils;

@Autonomous(name = "Blue Park Auto", group = "Autonomous")
public class BlueParkAuto extends LinearOpMode {

    private MecanumDrive drive;

    private void initialize(Pose2d startPose) {
        telemetry.setMsTransmissionInterval(11);
        drive = new MecanumDrive(hardwareMap, startPose, null, telemetry);
    }

    @Override
    public void runOpMode() {

        // prepare certain actions and variables here
        Pose2d startPose = new Pose2d(0,0, 0);

        // Initialize mechanisms
        if (!isStarted()) {
            initialize(startPose);
        }

        while (!isStarted()) {

        }
        waitForStart();

        // run the autonomous using the RoadRunner Actions API
        if (opModeIsActive()) {
            Actions.runBlocking(
                    drive.actionBuilder(new Pose2d(0, 0, 0))
                            .lineToX(30)
                            .turn(Math.toRadians(90))
                            .lineToY(30)
                            .turn(Math.toRadians(90))
                            .lineToX(0)
                            .turn(Math.toRadians(90))
                            .lineToY(0)
                            .turn(Math.toRadians(90))
                            .build()
            );
        }
    }
}
