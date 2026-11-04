//package org.firstinspires.ftc.teamcode.opmodes.auto;
//
//import com.acmerobotics.roadrunner.Action;
//import com.acmerobotics.roadrunner.Pose2d;
//import com.acmerobotics.roadrunner.Vector2d;
//import com.acmerobotics.roadrunner.ftc.Actions;
//import com.qualcomm.hardware.limelightvision.Limelight3A;
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
//
//import org.firstinspires.ftc.teamcode.mechanisms.Intake;
//import org.firstinspires.ftc.teamcode.mechanisms.ShooterManager;
//import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;
//import org.firstinspires.ftc.teamcode.utils.ActionUtils;
//import org.firstinspires.ftc.teamcode.utils.AutonomousActions;
//import org.firstinspires.ftc.teamcode.utils.Constants;
//import org.firstinspires.ftc.teamcode.utils.Utilities;
//
//@Autonomous(name = "Red Test Auto", group = "Autonomous")
//public class RedAutoOpMode extends LinearOpMode {
//
//    private MecanumDrive drive;
//    private Limelight3A limelight;
//
//    private Intake intake;
//    private ShooterManager shooter;
//
//    private AutonomousActions actionManager;
//
//    // TODO: another thing you could do is use the average of the limelight readings before opmode start
//    // to get an estimate of robot start pose
//
//    private void initialize() {
//        telemetry.setMsTransmissionInterval(11);
//        limelight = Utilities.initializeLimelight(hardwareMap);
//
//        // test this without the limelight because that might be the source of your lingering inaccuracy
//        // TODO: did that: DO NOT USE THE LIMELIGHT it is inaccurate THE ODOMETRY IS FINE
//        // pose is set to 000 because we initialize it from the actionManager later!!!
//        drive = new MecanumDrive(hardwareMap, new Pose2d(0,0,0), null, telemetry);
//        intake = new Intake(hardwareMap, telemetry);
//        shooter = new ShooterManager(hardwareMap, telemetry, limelight);
//
//        actionManager = new AutonomousActions(AutonomousActions.TeamColor.BLUE, drive, intake, shooter);
//    }
//
//    @Override
//    public void runOpMode() {
//
//        // Initialize mechanisms
//        if (!isStarted()) {
//            initialize();
//        }
//
//        // have to do this here b/c if you try to init the drive with a pose it's circular
//        actionManager.updateDriveLocalizerPose();
//
//        while (!isStarted()) {
//            if (gamepad1.a) actionManager.toggleColor();
//            telemetry.addData("color side", actionManager.getColor().name());
//            telemetry.update();
//        }
//        waitForStart();
//
//        // run the autonomous using the RoadRunner Actions API
//        if (opModeIsActive()) {
//            Actions.runBlocking(ActionUtils.priorityAction(
//                    actionManager.driveToShootingPosition(),
//                    shooter.aprilTagAction()));
//
//            // trust me bro it works
//            telemetry.addData("motif", shooter.getMotif().name());
//            telemetry.update();
//
//            // verify it works
//            if (shooter.getMotif() == ShooterManager.Motif.PURPLE_GREEN_PURPLE) {
//                Actions.runBlocking(actionManager.pickUpNearSetFromShootingPosition());
//                Actions.runBlocking(actionManager.pickUpMiddleSetFromShootingPosition());
//                Actions.runBlocking(actionManager.pickUpFarSetFromShootingPosition());
//            }
//        }
//
//        // update the pose
//        Constants.Transfer.END_AUTO_POSE = drive.localizer.getPose();
//        Constants.Transfer.MOTIF = shooter.getMotif();
//    }
//}
