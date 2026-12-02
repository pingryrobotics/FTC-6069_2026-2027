package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.utils.Constants;

public class Intake extends SingleDCMotorMechanism {
    public enum IntakeState {
        INTAKING,
        RETAINING,
        OUTTAKING,
        STOPPED
    }

    private IntakeState state = IntakeState.STOPPED;

    public Intake(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry, "Intake");
    }

    public void intake() {
        run(Constants.Motors.INTAKE_POWER);
        state = IntakeState.INTAKING;
    }

    public void retain() {
        run(Constants.Motors.INTAKE_RETAINMENT_POWER);
        state = IntakeState.RETAINING;
    }

    public void outtake() {
        run(-Constants.Motors.INTAKE_POWER);
        state = IntakeState.OUTTAKING;
    }

    public void stop() {
        super.stop();
        state = IntakeState.STOPPED;
    }

    public IntakeState getState() {
        return state;
    }
}