package org.firstinspires.ftc.teamcode.utils;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;

/**
 * Estimate the true initial robot pose based on vision readings.
 * Since this is somewhat inaccurate, you should always defer to field markers to ensure that
 * you are aligned properly during robot setup.
 * This also may be really bad, since the vision readings are kind of inaccurate. IDK yet lol
 * just trust odometry for the time being and we'll figure out which of this and {@link HybridLocalizer}
 * to use (if we even want to use vision localization at all)
 */
public class VisionInitializer {
    private final Limelight3A limelight;
    private Pose2d smoothedPose = null;

    private static final double SMOOTHING = 0.3;
    private static final double MAX_DEVIATION = 12.0; // inches, reject outlier readings

    public VisionInitializer(Limelight3A limelight, Pose2d expectedStartPose) {
        this.limelight = limelight;
        this.smoothedPose = expectedStartPose;
    }

    /**
     * Call this repeatedly during init to refine the pose estimate.
     * @return The current best pose estimate, or null if no valid vision data yet
     */
    public Pose2d updateInitialPose() {
        LLResult result = limelight.getLatestResult();

        if (result != null && result.isValid()) {
            Pose2d rawPose = Utilities.pose3dTo2d(result.getBotpose());

            // outlier rejection
            double distance = rawPose.position.minus(smoothedPose.position).norm();
            if (distance > MAX_DEVIATION) return smoothedPose;

            // otherwise update smoothed estimate
            // TODO: should this incorporate the expected pose?
            if (smoothedPose == null) {
                smoothedPose = rawPose;
            } else {
                Vector2d smoothedPos = smoothedPose.position.times(1 - SMOOTHING)
                        .plus(rawPose.position.times(SMOOTHING));
                double smoothedHeading = smoothedPose.heading.toDouble() * (1 - SMOOTHING)
                        + rawPose.heading.toDouble() * SMOOTHING;
                smoothedPose = new Pose2d(smoothedPos, smoothedHeading);
            }
        }

        return smoothedPose;
    }

    /**
     * Reset for a new initialization session.
     */
    public void reset() {
        smoothedPose = null;
    }
}