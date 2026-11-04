package org.firstinspires.ftc.teamcode.utils;

import android.annotation.SuppressLint;

import com.acmerobotics.roadrunner.Pose2d;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

public class Utilities {

    private Utilities() {}

    /**
     * What it says on the tin.
     * Converts Limelight Pose3Ds to RoadRunner Pose2ds (yes, the Ds are capitalized differently).
     * @param pose3d Limelight Pose3D to transform
     * @return the RoadRunner Pose2d corresponding to the input Pose3D
     */
    public static Pose2d pose3dTo2d(Pose3D pose3d) {
        // convert Pose3D to Pose2d (extract x, y, yaw)
        Position pos = pose3d.getPosition();
        YawPitchRollAngles orientation = pose3d.getOrientation();

        // convert to relevant units (i think this is what rr uses?)
        double x = pos.toUnit(DistanceUnit.INCH).x;
        double y = pos.toUnit(DistanceUnit.INCH).y;
        double heading = Math.toRadians(orientation.getYaw(AngleUnit.DEGREES));

        return new Pose2d(x, y, heading);
    }

    @SuppressLint("DefaultLocale")
    public static String formatPose2d(Pose2d p) {
        return String.format("x: %.3f y: %.3f, h: %.3f", p.position.x, p.position.y, p.heading.toDouble());
    }

    public static Limelight3A initializeLimelight(HardwareMap hardwareMap) {
        Limelight3A limelight = hardwareMap.get(Limelight3A.class, "Limelight");
        limelight.pipelineSwitch(0);
        limelight.start();
        return limelight;
    }
}
