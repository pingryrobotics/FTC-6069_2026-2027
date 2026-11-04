package org.firstinspires.ftc.teamcode.opmodes.teleop;

import static org.firstinspires.ftc.teamcode.roadrunner.MecanumDrive.PARAMS;

import com.acmerobotics.roadrunner.Pose2d;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.roadrunner.Localizer;
import org.firstinspires.ftc.teamcode.roadrunner.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.utils.HybridLocalizer;
import org.firstinspires.ftc.teamcode.utils.Utilities;

@TeleOp(name = "Vision Localizer Test", group = "TeleOp")
public class VisionLocalizerOpMode extends OpMode {

    private Limelight3A limelight;
    private HybridLocalizer localizer;

    @Override
    public void init() {
        limelight = hardwareMap.get(Limelight3A.class, "Limelight");
        telemetry.setMsTransmissionInterval(11);
        limelight.pipelineSwitch(0);
        limelight.start();
        Localizer pinpoint = new PinpointLocalizer(hardwareMap, PARAMS.inPerTick, new Pose2d(0,0,0), null);
        localizer = new HybridLocalizer(pinpoint, limelight, telemetry);
    }

    // code to loop after init is pressed and before start is pressed
    @Override
    public void init_loop() {}

    // code to run once when driver hits start
    @Override
    public void start() {
        //colorSensor.startPolling();
    }

    // code to loop while opmode is running
    @Override
    public void loop() {
        Pose2d truePose = localizer.getPose();
        telemetry.addData("returned pose", Utilities.formatPose2d(truePose));
        localizer.update();
        telemetry.update();
    }
}
