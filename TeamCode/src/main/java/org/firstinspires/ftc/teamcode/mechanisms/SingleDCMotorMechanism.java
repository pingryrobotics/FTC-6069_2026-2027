package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public abstract class SingleDCMotorMechanism {
    protected final DcMotor motor;
    protected final Telemetry telemetry;

    public SingleDCMotorMechanism(HardwareMap hardwareMap, Telemetry telemetry,
                                  String motorName) {
        this.motor = hardwareMap.get(DcMotor.class, motorName);
        this.motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        this.motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        this.motor.setDirection(getMotorDirection());
        this.motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        this.telemetry = telemetry;
    }

    /**
     * Returns the motor direction. Default: FORWARD. Override to set REVERSE.
     * @return The motor direction to run the DC motor of this mechanism
     */
    protected DcMotor.Direction getMotorDirection() { return DcMotor.Direction.FORWARD; }

    /**
     * Run the motor at a specified power.
     * @param power The power to run this motor at
     */
    protected void run(double power) { motor.setPower(power); }

    /**
     * Stop the motor!
     */
    public void stop() { motor.setPower(0); }
}