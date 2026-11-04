package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;

@Autonomous(name = "Red Park Auto", group = "Autonomous")
public class RedParkAuto extends LinearOpMode {

    private MecanumDrive drive;

    private void initialize(Pose2d startPose) {
        telemetry.setMsTransmissionInterval(11);
        drive = new MecanumDrive(hardwareMap, startPose, null, telemetry);
    }

    @Override
    public void runOpMode() {

        // prepare certain actions and variables here
        Pose2d startPose = new Pose2d(61,20, Math.PI);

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
                    drive.actionBuilder(startPose)
                            .strafeToConstantHeading(new Vector2d(38, 34)).build()
            );
        }
    }
}
