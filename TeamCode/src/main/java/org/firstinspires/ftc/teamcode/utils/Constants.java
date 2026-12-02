package org.firstinspires.ftc.teamcode.utils;

import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.roadrunner.Pose2d;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.mechanisms.ShooterManager;

public class Constants {

    private Constants() {}

    public static final double PI2 = Math.PI / 2;
    public static final double THREEPI2 = 3 * PI2;
    public static final double PI4 = Math.PI / 4;
    public static final double THREEPI4 = 3 * PI4;
    public static final double CONTROLLER_TRIGGER_THRESHOLD = 0.3;

    public enum Side {
        RED,
        BLUE
    }

    // use me to transfer variables from auto to teleop
    public static class Transfer {
        public static Pose2d END_AUTO_POSE = new Pose2d(0,0,0);
        public static ShooterManager.Motif MOTIF = ShooterManager.Motif.UNKNOWN;
    }

    @Config
    public static class Motors {
        public static double INTAKE_POWER = 0.8;
        // intake power during RETAINMENT phase, i.e. "default" power when spindexer is running
        public static double INTAKE_RETAINMENT_POWER = 0.5;
        public static double SPINDEXER_POWER = 0.4;
        public static double SHOOTER_POWER = 0.6;
        // DO NOT TUNE IN DASHBOARD, TUNE SHOOTER_POWER
        public static double ADJUSTABLE_SHOOTER_POWER = SHOOTER_POWER;
        // amount by which to change the shooter power on dpad up/down
        public static double SHOOTER_POWER_ADJUSTMENT = 0.05;

        // encoder ticks to go one sixth of the circle (ie rotate by half a position)
        public static int ENCODER_TICKS_ONE_SIXTH = 125;

        public static int ENCODER_EPSILON = 3;

        public static double EJECTOR_DOWN = 0.28;
        public static double EJECTOR_UP = 0.33;
        public static double EJECTOR_EPSILON = 0.003;
        // time to wait for the shooter to spin up before ejecting, auto
        public static long SHOOTER_SPIN_UP_TIME_MS = 5000;
        public static long AFTER_RESET_SLEEP = 500;
        public static long EJECTOR_BETWEEN_ROTATIONS_TIME_MS = 500;
        public static double EJECTOR_ACTION_DEFAULT_TIMEOUT_SECONDS = 0.4;
        public static Servo.Direction EJECTOR_DIRECTION = Servo.Direction.REVERSE;
    }

    // TODO: tune me
    @Config
    public static class Color {
        public static double MIN_GREEN = 0.4;
        public static double MIN_PURPLE = 0.6;
        public static double MAX_GREEN = 0.4;
        public static double MIN_DIST = 6.3;
        public static int MIN_TOTAL = 200;
    }

    // defaults are for red
    @Config
    public static class Positions {
//        public static double SHOOT_X = -15.0;
//        public static double SHOOT_Y = 20.0;
//        public static double SHOOT_HEADING = -PI4;
//
//        public static double START_X = -61.0;
//        public static double START_Y = 20.0;
//
//        public static double nearSetBallsX = -15.0;
//        public static double middleSetBallsX = 10.0;
//        public static double farSetBallsX = 35.0;
//
//        public static double prepareIntakeY = 20.0;
//        public static double goIntakeY = 50.0;
//
//        public static double blueXCorrection = 13.0;
//        public static double blueYCorrection = 10.0;
//
//        public static double redXCorrection = 0;
//        public static double redYCorrection = 0;


        public static double MAStartPosX = 0;
        public static double MAStartPosY = 0;
        public static double MAStartHeading = -PI2;
        public static double MAEndPosX = 15;
        public static double MAEndPosXBlue = -15;
        public static double MATurnAngle = -1.1;
        // TODO: tune me. hopefully i'm the same
        public static double MABlueTurnAngle = 1.1;
    }
}
