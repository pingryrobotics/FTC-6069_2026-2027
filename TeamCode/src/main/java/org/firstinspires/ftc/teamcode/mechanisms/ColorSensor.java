package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.utils.Constants;

public class ColorSensor {
    private final RevColorSensorV3 colorSensor;
    private final Telemetry telemetry;

    public ColorSensor(HardwareMap hardwareMap, Telemetry telemetry) {
        colorSensor = hardwareMap.get(RevColorSensorV3.class, "ColorSensor");
        this.telemetry = telemetry;
    }

    public void updateTelemetry() {
        telemetry.addData("red", colorSensor.red());
        telemetry.addData("blue", colorSensor.blue());
        telemetry.addData("green", colorSensor.green());
        telemetry.addData("light", colorSensor.getLightDetected());
        telemetry.addData("cm to target", colorSensor.getDistance(DistanceUnit.CM));
        telemetry.addData("predicted", getReading().name());
    }

    // TODO: tune me
    public ShooterManager.HeldBalls getReading() {
        // are we even in range?
        double distance = colorSensor.getDistance(DistanceUnit.CM);
        if (distance > Constants.Color.MIN_DIST) {
            return ShooterManager.HeldBalls.NONE;
        }

        int red = colorSensor.red();
        int green = colorSensor.green();
        int blue = colorSensor.blue();
        int total = red + green + blue;

        if (total < Constants.Color.MIN_TOTAL) {
            return ShooterManager.HeldBalls.NONE;
        }

        double redRatio = (double) red / total;
        double greenRatio = (double) green / total;
        double blueRatio = (double) blue / total;

        if ((redRatio + blueRatio) > Constants.Color.MIN_PURPLE && greenRatio < Constants.Color.MAX_GREEN) {
            return ShooterManager.HeldBalls.PURPLE;
        }
        if (greenRatio > Constants.Color.MIN_GREEN && greenRatio > redRatio && greenRatio > blueRatio) {
            return ShooterManager.HeldBalls.GREEN;
        }
        return ShooterManager.HeldBalls.NONE;
    }
}
