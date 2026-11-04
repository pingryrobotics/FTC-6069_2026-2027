package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.utils.Constants;

public class Shooter extends SingleDCMotorMechanism {
    public Shooter(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry, "Shooter");
    }

    public void shoot() { run(Constants.Motors.ADJUSTABLE_SHOOTER_POWER); }

    public void unshoot() { run(-Constants.Motors.ADJUSTABLE_SHOOTER_POWER); }
}