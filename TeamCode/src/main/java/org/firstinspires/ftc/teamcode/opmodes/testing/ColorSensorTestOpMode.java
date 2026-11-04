package org.firstinspires.ftc.teamcode.opmodes.testing;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.mechanisms.reference_code.IntakeColorSensor;

@TeleOp(name="Testing: Color Sensor Test OpMode", group="Testing")

public class ColorSensorTestOpMode extends OpMode {
    // tag is used in logcat logs (Log.d()) to identify where the log is coming from
    // logcat is basically like System.out.print (standard output) except through adb
    private static final String TAG = "teamcode.test_opmode"; // put the name of the opmode

    private IntakeColorSensor colorSensor;

    @Override
    public void init() {
        colorSensor = new IntakeColorSensor(hardwareMap);
        colorSensor.startPolling();
    }

    @Override
    public void loop() {
        telemetry.addData("red: ", colorSensor.red());
        telemetry.addData("blue: ", colorSensor.blue());
        telemetry.addData("green: ", colorSensor.green());
        telemetry.addData("distance inches: ", colorSensor.distanceInches());
        telemetry.addData("", "");
        telemetry.addData("do i think this is a red block?: ", colorSensor.probablyRedBlock());
        telemetry.addData("do i think this is a blue block?: ", colorSensor.probablyBlueBlock());
        telemetry.addData("do i think this is a yellow block?: ", colorSensor.probablyYellowBlock());
        telemetry.update();
    }

    @Override
    public void stop() {
        colorSensor.stopPolling();
    }
}
