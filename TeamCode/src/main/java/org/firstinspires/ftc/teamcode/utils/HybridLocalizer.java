package org.firstinspires.ftc.teamcode.utils;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.roadrunner.Localizer;

import com.acmerobotics.roadrunner.PoseVelocity2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.acmerobotics.roadrunner.Pose2d;

/**
 * RoadRunner {@link Localizer} that integrates {@link Limelight3A} (LL) vision and odometry.
 * Uses vision pose estimate when available (i.e. LL sees a navigation reference like an AprilTag)
 * and fall back to odometry (with respect to the last known vision position) otherwise.
 * <p>
 * Is functionally equivalent to the underlying odometry localizer (i.e. passes everything through)
 * if the {@link Limelight3A} handle is null.
 * </p><p>
 * DO NOT USE THIS FOR THE TIME BEING, IT IS VERY INACCURATE probably due to sensor noise and the
 * lack of a proper pose estimator like WPILib provides for FRC. For now if you want to use vision
 * for autonomous navigation, use {@link VisionInitializer}.
 * </p>
 *
 * @author Christian Zhou-Zheng
 * @author Team 6069
 * @version 0.1.0
 * @since 2025-10-29
 * @see Localizer
 * @see Limelight3A
 * @see org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive
 */
public class HybridLocalizer implements Localizer {
    private final Localizer odometry;
    private final Limelight3A limelight;
    private final Telemetry telemetry;

    private Pose2d fusedPose = null;

    // how much to trust vision over odometry (0-1); 1 may be jittery, 0 may be slow to update
    private static final double VISION_WEIGHT = 0.3;
    private static final double MAX_VISION_JUMP = 6.0; // outlier rejection

    // TODO: kalman filter or something - see how FRC does their PoseEstimators
    // maybe weight odometry measurements using vision?
    // ref https://docs.wpilib.org/en/stable/docs/software/advanced-controls/state-space/state-space-pose-estimators.html

    public HybridLocalizer(Localizer odometry, Limelight3A limelight, Telemetry telemetry) {
        this.odometry = odometry;
        this.limelight = limelight;
        this.telemetry = telemetry;
    }

    @Override
    public void setPose(Pose2d pose) {
        // we don't store anything (that's the limelight's job) so just update odometry
        odometry.setPose(pose);
    }

    @Override
    public Pose2d getPose() {
        Pose2d odomPose = odometry.getPose();
        if (telemetry != null) {
            telemetry.addData("odometry pose", Utilities.formatPose2d(odomPose));
        }
        // we want to allow limelight == null for applications where there's no need to use it
        if (limelight != null) {

            // prioritize vision result if we have it, though
            // TODO: this result is super jittery, smooth it out
            LLResult result = limelight.getLatestResult();

            if (result != null && result.isValid()) {
                Pose2d visionPose = Utilities.pose3dTo2d(result.getBotpose());

                if (telemetry != null) {
                    telemetry.addData("vision pose", Utilities.formatPose2d(visionPose));
                    telemetry.addData("delta", Utilities.formatPose2d(visionPose.inverse().times(odomPose)));
                }

                // outlier rejection
                if (fusedPose != null) {
                    double distance = visionPose.position.minus(fusedPose.position).norm();
                    if (distance > MAX_VISION_JUMP) {
                        // reject and use odometry
                        return odomPose;
                    }
                }

                // weighted fusion (like simplified Kalman filter)
                if (fusedPose == null) {
                    fusedPose = visionPose;
                } else {
                    Vector2d blendedPos = odomPose.position.times(1 - VISION_WEIGHT)
                            .plus(visionPose.position.times(VISION_WEIGHT));
                    double blendedHeading = odomPose.heading.toDouble() * (1 - VISION_WEIGHT)
                            + visionPose.heading.toDouble() * VISION_WEIGHT;
                    fusedPose = new Pose2d(blendedPos, blendedHeading);
                }

                if (telemetry != null) {
                    telemetry.addData("fused pose", Utilities.formatPose2d(fusedPose));
                    telemetry.addData("f. delta odom", Utilities.formatPose2d(fusedPose.inverse().times(odomPose)));
                    telemetry.addData("f. delta visn", Utilities.formatPose2d(fusedPose.inverse().times(visionPose)));
                }

                odometry.setPose(fusedPose);
                return fusedPose;
            }
        }

        // no vision? just use odometry
        fusedPose = odomPose;
        return fusedPose;
    }

    @Override
    public PoseVelocity2d update() {
        // we don't need to update anything so defer to odometry
        return odometry.update();
    }
}