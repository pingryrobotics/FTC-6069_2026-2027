//package org.firstinspires.ftc.teamcode.utils;
//
//import com.acmerobotics.roadrunner.Action;
//import com.acmerobotics.roadrunner.ParallelAction;
//import com.acmerobotics.roadrunner.Pose2d;
//import com.acmerobotics.roadrunner.SequentialAction;
//import com.acmerobotics.roadrunner.TrajectoryActionBuilder;
//import com.acmerobotics.roadrunner.Vector2d;
//import com.qualcomm.hardware.limelightvision.LLResult;
//import com.qualcomm.hardware.limelightvision.LLResultTypes;
//import com.qualcomm.hardware.limelightvision.Limelight3A;
//
//import org.firstinspires.ftc.teamcode.mechanisms.Intake;
//import org.firstinspires.ftc.teamcode.mechanisms.ShooterManager;
//import org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive;
//
//import java.util.List;
//
///**
// * Put all your Autonomous action groups here.
// * <p>
// * An "action group" is any chain of Actions that RoadRunner should execute for a larger task.
// * For instance, to pick up a block with an arm, you'll probably have to extend the arm, rotate,
// * run the intake, and bring it back. This requires several calls to each mechanism.
// * But since you pick up blocks frequently, you'll want to reuse the code to do this.
// * The methods in this file are meant to be for that kind of code reuse.
// * </p><p>
// * You should be using the {@link ActionUtils} methods to your advantage here. Refer to old code.
// * <ul>
// * <li>Use {@link ActionUtils#asSequential} to form a {@link SequentialAction} out of a series of
// * function references, such as intake::stop (a reference to the stop method on the intake).</li>
// * <li>Use {@link ActionUtils#asParallel} to form a {@link ParallelAction} out of the same.</li>
// * <li>Use {@link ActionUtils#blockUntil} and {@link ActionUtils#sleep} to introduce pauses either
// * until a condition is met (with optional timeout) or some time has elapsed.</li>
// * </ul></p>
// *
// * @author Christian Zhou-Zheng
// * @author Team 6069
// * @version 0.2.0
// * @since 2024-10-30
// * @see ActionUtils
// * @see Action
// * @see Runnable
// * @see FunctionalInterface
// * @see SequentialAction
// * @see ParallelAction
// */
//public class AutonomousActions {
//
//    public enum TeamColor { RED, BLUE }
//
//    private TeamColor color;
//    private final MecanumDrive drive;
//    private final Intake intake;
//    private final ShooterManager shooter;
//
//    public AutonomousActions(TeamColor color, MecanumDrive drive, Intake intake, ShooterManager shooter) {
//        this.color = color;
//        this.drive = drive;
//        this.intake = intake;
//        this.shooter = shooter;
//    }
//
//    public TeamColor getColor() { return color; }
//    public void setColor(TeamColor color) {
//        this.color = color;
//        updateDriveLocalizerPose();
//    }
//    public void toggleColor() {
//        if (color == TeamColor.RED) setColor(TeamColor.BLUE);
//        else setColor(TeamColor.RED);
//    }
//
//    private double multiplier() { return (color == TeamColor.RED) ? 1 : -1; }
//    private double correctionX() { return (color == TeamColor.RED) ? Constants.Positions.redXCorrection : Constants.Positions.blueXCorrection; }
//    private double correctionY() { return (color == TeamColor.RED) ? Constants.Positions.redYCorrection : Constants.Positions.blueYCorrection; }
//
//    private Vector2d shootVec() {
//        return new Vector2d(
//                Constants.Positions.SHOOT_X,
//                // TODO: this is fucky on blue for some reason
//                // see if the same happens if you initialize to blue
//                Constants.Positions.SHOOT_Y * multiplier()
//        );
//    }
//    private double shootHeading() { return Constants.Positions.SHOOT_HEADING * multiplier(); }
//    private Pose2d shootPose() { return new Pose2d(shootVec(), shootHeading()); }
//
//    private Pose2d startPose() {
//        return new Pose2d(
//                Constants.Positions.START_X,
//                Constants.Positions.START_Y * multiplier(),
//                0
//        );
//    }
//
//    public void updateDriveLocalizerPose() { drive.localizer.setPose(startPose()); }
//
//    // TODO: test me
//    public Action autoAlignAction() {
//        return drive.actionBuilder(drive.localizer.getPose())
//                // TODO: what's your tangent?
//                .splineToSplineHeading(
//                        shootPose(),
//                        Constants.Positions.SHOOT_HEADING)
//                .build();
//    }
//
//    public Action driveToShootingPosition() {
//        return drive.actionBuilder(startPose())
//                .strafeTo(shootVec())
//                .turn(shootHeading())
//                .build();
//    }
//
//    public enum PickupLocation {
//        NEAR,
//        MIDDLE,
//        FAR,
//        HUMAN_PLAYER
//    }
//
//    // TODO
//    public Action pickUpFromHumanPlayer() {
//        return ActionUtils.sleep(0);
//    }
//
//    private Action pickUpSet(PickupLocation location) {
//        if (location == PickupLocation.HUMAN_PLAYER) return pickUpFromHumanPlayer();
//        TrajectoryActionBuilder builder = drive.actionBuilder(shootPose());
//
//        double targetPosX;
//        if (location == PickupLocation.NEAR) targetPosX = Constants.Positions.nearSetBallsX;
//        else if (location == PickupLocation.MIDDLE) targetPosX = Constants.Positions.middleSetBallsX;
//        else targetPosX = Constants.Positions.farSetBallsX;
//        targetPosX += correctionX();
//
//        double preparePosY = (Constants.Positions.prepareIntakeY + correctionY()) * multiplier();
//        double intakePosY = (Constants.Positions.goIntakeY + correctionY()) * multiplier();
//
//        if (location == PickupLocation.NEAR) {
//            builder = builder
//                    .turn(Constants.THREEPI4 * multiplier())
//                    .strafeTo(new Vector2d(targetPosX, preparePosY));
//        } else {
//            builder = builder.strafeToSplineHeading(new Vector2d(targetPosX, preparePosY), Constants.PI2 * multiplier());
//        }
//
//        return ActionUtils.asSequential(
//                intake::intake,
//                ActionUtils.to(builder
//                        .strafeTo(new Vector2d(targetPosX, intakePosY))
//                        .strafeToSplineHeading(shootVec(), shootHeading())
//                        .build()
//                ),
//                // TODO: whatcha need to do with the spindexer?
//                intake::stop
//        );
//    }
//
//    public Action pickUpNearSetFromShootingPosition() { return pickUpSet(PickupLocation.NEAR); }
//    public Action pickUpMiddleSetFromShootingPosition() { return pickUpSet(PickupLocation.MIDDLE); }
//    public Action pickUpFarSetFromShootingPosition() { return pickUpSet(PickupLocation.FAR); }
//}
