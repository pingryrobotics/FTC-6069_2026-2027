package org.firstinspires.ftc.teamcode.mechanisms;

import com.acmerobotics.roadrunner.Action;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.utils.ActionUtils;
import org.firstinspires.ftc.teamcode.utils.Constants;

public class Spindexer extends SingleDCMotorMechanism {

    private int currentTargetPosition = 0;

    // assume one prong is always facing forward
    public Spindexer(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry, "Spindexer");
        resetEncoder();
    }

    public enum Direction {
        CLOCKWISE,
        COUNTERCLOCKWISE
    }

    @Override
    public DcMotor.Direction getMotorDirection() { return DcMotor.Direction.REVERSE; }

    private int multiplier(Direction direction) {
        assert direction != null : "direction should not be null when getting multiplier";
        return (direction == Direction.CLOCKWISE) ? 1 : -1;
    }

    public void resetEncoder() {
        // is this necessary? idk
        motor.setTargetPosition(0);
        currentTargetPosition = 0;
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
    }

    private void toPosition(int position) {
        motor.setTargetPosition(position);
        motor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        run(Constants.Motors.SPINDEXER_POWER);
    }

    // negative delta goes clockwise? idk
    public void toDelta(int delta, Direction direction) {
        if (motor.getMode() != DcMotor.RunMode.RUN_TO_POSITION) resetEncoder();
        currentTargetPosition += delta * multiplier(direction);
        toPosition(currentTargetPosition);
    }

    public int getPosition() { return motor.getCurrentPosition(); }
    public int getCurrentTargetPosition() { return currentTargetPosition; }

    public void updateTelemetry() {
        telemetry.addData("current position", getPosition());
        telemetry.addData("stored target position", currentTargetPosition);
        telemetry.addData("motor target position", motor.getTargetPosition());
    }
}