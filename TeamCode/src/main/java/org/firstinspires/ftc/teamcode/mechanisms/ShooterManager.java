package org.firstinspires.ftc.teamcode.mechanisms;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.SequentialAction;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.utils.ActionUtils;
import org.firstinspires.ftc.teamcode.utils.Constants;

import java.util.Arrays;
import java.util.List;

public class ShooterManager {
    public enum HeldBalls {
        NONE,
        GREEN,
        PURPLE
    }

    // in shooting order
    public enum Motif {
        UNKNOWN,
        GREEN_PURPLE_PURPLE,  // 21
        PURPLE_GREEN_PURPLE,  // 22
        PURPLE_PURPLE_GREEN,  // 23
    }

    // TODO: make private once you have all of them set up: right now it's hacky
    public final Shooter shooter;
    public final Ejector ejector;
    public final Spindexer spindexer;
    public final ColorSensor colorSensor;
    public final Limelight3A limelight;
    public final Intake intake;
    private final Telemetry telemetry;

    private Motif motif = Motif.UNKNOWN;
    // as opposed to intaking position (sixths)
    private boolean spindexerIsInShootingPosition = true;
    private Spindexer.Direction previousSpindexerDirection;

    // for position meanings see below
    // idx 0: directly in front of the ejector
    // idx 1: one clockwise (front left)
    // idx 2: one ccw (front right)
    private HeldBalls[] holding = {HeldBalls.NONE, HeldBalls.NONE, HeldBalls.NONE};

    // TODO: do you want to integrate intake too? maybe not
    public ShooterManager(HardwareMap hardwareMap, Telemetry telemetry, Limelight3A limelight) {
        shooter = new Shooter(hardwareMap, telemetry);
        ejector = new Ejector(hardwareMap, telemetry);
        spindexer = new Spindexer(hardwareMap, telemetry);
        colorSensor = new ColorSensor(hardwareMap, telemetry);
        intake = new Intake(hardwareMap, telemetry);
        this.limelight = limelight;
        this.telemetry = telemetry;
    }

    public ShooterManager(HardwareMap hardwareMap, Telemetry telemetry, Limelight3A limelight, HeldBalls[] preload) {
        this(hardwareMap, telemetry, limelight);
        holding = preload;
    }

    private String holdingToString() {
        return holding[0].name() + " | " + holding[1].name() + " | " + holding[2].name();
    }

    public void updateTelemetry() {
        // spindexer.updateTelemetry();
        telemetry.addData("spindexer is in shooting position", spindexerIsInShootingPosition);
        colorSensor.updateTelemetry();
        telemetry.addData("held balls", holdingToString());
    }

    public HeldBalls[] getHolding() { return holding; }
    // Yes, the param naming is cursed. This refers to the spindexer index (spindex?), see _132()
    public void preload(HeldBalls one, HeldBalls two, HeldBalls three) {
        holding[0] = one;
        holding[1] = two;
        holding[2] = three;
    }
    private void resetHolding() { for (int i = 0; i < 3; i++) holding[i] = HeldBalls.NONE; }

    public void setMotif(Motif motif) { this.motif = motif; }
    public Motif getMotif() { return motif; }

    public void emergencyToggleSpindexerState() {
        spindexerIsInShootingPosition = !spindexerIsInShootingPosition;
    }

    // intake stuff

    public void intake() {
        intake.intake();
    }

    public void retain() {
        intake.retain();
    }

    public void outtake() {
        intake.outtake();
    }

    public void intakeStop() {
        intake.stop();
    }

    // ejector stuff, because we need to prevent it from ejecting when the spindexer is wrong

    public void eject() {
        if (spindexerIsInShootingPosition) ejector.eject();
        // else noop
    }

    public void reset() {
        ejector.reset();  // passthrough, always allow reset
    }

    // TODO: this relies on spindexerIsInShootingPosition being, yknow, accurate
    public Action ejectAction(Ejector.Position p) {
        // always allow reset
        if (spindexerIsInShootingPosition || p == Ejector.Position.RESET) return ejector.ejectAction(p);
        return new ActionUtils.NoopAction();
    }

    // spindexer handling, which needs to be intertwined with color sensor code for motif mgmt

    private void rotateBallsCW() {
        HeldBalls temp = holding[0];
        holding[0] = holding[2];
        holding[2] = holding[1];
        holding[1] = temp;
    }

    private void rotateBallsCCW() {
        HeldBalls temp = holding[0];
        holding[0] = holding[1];
        holding[1] = holding[2];
        holding[2] = temp;
    }

    public void afterSpindexerMove(Spindexer.Direction direction) {
        if (spindexerIsInShootingPosition) {
            HeldBalls reading = colorSensor.getReading();
            if (direction == Spindexer.Direction.CLOCKWISE) {
                // we just spun clockwise, so 2 went to 3, 3 went to 1, and 1 (what we're reading) is going to 2
                rotateBallsCW();
                holding[1] = reading;
            } else {
                // we just spun counterclockwise, so 3 went to 2, 2 went to 1, and 1 (what we're reading) is going to 3
                rotateBallsCCW();
                holding[2] = reading;
            }
        } else {
            if (direction != previousSpindexerDirection) {
                // went backwards, adjust
                if (direction == Spindexer.Direction.CLOCKWISE) {
                    rotateBallsCW();
                } else {
                    rotateBallsCCW();
                }
            }
        }
        spindexerIsInShootingPosition = !spindexerIsInShootingPosition;
        previousSpindexerDirection = direction;
    }

    // prevent the spindexer from moving when the ejector is up
    private boolean allowSpindexer() {
        // halfway check
        return (ejector.getPosition() < ((Constants.Motors.EJECTOR_DOWN + Constants.Motors.EJECTOR_UP) / 2.0));
    }

    public Action rotateByThird(Spindexer.Direction direction) {
        if (allowSpindexer()) {
            // everything must be in terms of sixths
            return new SequentialAction(rotateBySixth(direction), rotateBySixth(direction));
        }
        else return new ActionUtils.NoopAction();
    }

    public Action rotateBySixth(Spindexer.Direction direction) {
        if (allowSpindexer()) return new SpindexerDeltaAction(Constants.Motors.ENCODER_TICKS_ONE_SIXTH, direction);
        else return new ActionUtils.NoopAction();
    }

    private class SpindexerDeltaAction extends ActionUtils.BaseTimedAction {
        private final int delta;
        private final Spindexer.Direction direction;
        // do not start when the action is constructed, lol
        private static final double DEFAULT_TIMEOUT_SECONDS = 5.0;

        public SpindexerDeltaAction(int delta, double timeoutSeconds, Spindexer.Direction direction) {
            super(timeoutSeconds);
            assert delta > 0 : "delta should always be positive: use direction argument to specify direction";
            this.delta = delta;
            this.direction = direction;
            if (intake.getState() == Intake.IntakeState.OUTTAKING || intake.getState() == Intake.IntakeState.STOPPED) {
                intake.retain();
            }
        }

        public SpindexerDeltaAction(int delta, Spindexer.Direction direction) {
            this(delta, DEFAULT_TIMEOUT_SECONDS, direction);
        }

        public boolean logic() {
            if (!hasStarted) spindexer.toDelta(delta, direction);
            // continue as long as we're not at the target position yet
            boolean keepRunning = Math.abs(spindexer.getPosition() - spindexer.getCurrentTargetPosition()) < Constants.Motors.ENCODER_EPSILON;
            if (!keepRunning) afterSpindexerMove(direction);
            return keepRunning;
        }
    }

    // motif management!!!

    public Action fireAndForget() {
        // TODO: if wrong then fix
        if (!spindexerIsInShootingPosition) {
            return new ActionUtils.NoopAction();
        }
        Action a = internalFireAndForget();
        resetHolding();
        return a;
    }

    private Action internalFireAndForget() {
        int greens = (int) Arrays.stream(holding).filter(ball -> ball == HeldBalls.GREEN).count();
        boolean haveAnyNone = Arrays.stream(holding).anyMatch(ball -> ball == HeldBalls.NONE);
        // we do not have a valid configuration: fire in whatever order
        if (haveAnyNone || (greens != 1) || (motif == Motif.UNKNOWN)) return _132();

        // assume 1 green 2 purple
        if (motif == Motif.GREEN_PURPLE_PURPLE) {
            if (holding[0] == HeldBalls.GREEN) return _132();
            else if (holding[1] == HeldBalls.GREEN) return _213();
            else return _321();
        } else if (motif == Motif.PURPLE_GREEN_PURPLE) {
            if (holding[0] == HeldBalls.GREEN) return _213();
            else if (holding[1] == HeldBalls.GREEN) return _321();
            else return _132();
        } else if (motif == Motif.PURPLE_PURPLE_GREEN) {
            if (holding[0] == HeldBalls.GREEN) return _321();
            else if (holding[1] == HeldBalls.GREEN) return _132();
            else return _213();
        }

        // unreachable
        return _132();
    }

    private Action shootAndTurn(Spindexer.Direction direction) {
        return new SequentialAction(
                ActionUtils.to(ejectAction(Ejector.Position.EJECT)),
                // TODO: sleep?
                ActionUtils.to(ejectAction(Ejector.Position.RESET)),
                ActionUtils.sleepA(Constants.Motors.AFTER_RESET_SLEEP),
                ActionUtils.to(rotateByThird(direction))
        );
    }

    // assume one spindexer prong is always facing forward, so there is a ball in front of the ejector
    // call that position 1, then clockwise is 2, then 3. we could also do the other three but no need i think
    private Action _132() {
        // TODO: maybe turn this back into ActionUtils.from()
        return new SequentialAction(
                ActionUtils.from(shooter::shoot),
                // let the shooter rev up
                ActionUtils.sleepA(Constants.Motors.SHOOTER_SPIN_UP_TIME_MS),
                shootAndTurn(Spindexer.Direction.CLOCKWISE),
                ActionUtils.sleepA(Constants.Motors.EJECTOR_BETWEEN_ROTATIONS_TIME_MS),
                shootAndTurn(Spindexer.Direction.CLOCKWISE),
                ActionUtils.sleepA(Constants.Motors.EJECTOR_BETWEEN_ROTATIONS_TIME_MS),
                shootAndTurn(Spindexer.Direction.CLOCKWISE),
                ActionUtils.from(shooter::stop)
        );
    }
    private Action _321() {
        return new SequentialAction(rotateByThird(Spindexer.Direction.CLOCKWISE), _132());
    }
    private Action _213() {
        return new SequentialAction(rotateByThird(Spindexer.Direction.COUNTERCLOCKWISE), _132());
    }

    // apriltag stuff

    public Action aprilTagAction(Constants.Side side) { return new AprilTagAction(side); }
    public Action aprilTagAction(Constants.Side side, double timeoutSeconds) { return new AprilTagAction(side, timeoutSeconds); }

    private class AprilTagAction extends ActionUtils.BaseTimedAction {
        private static final double DEFAULT_TIMEOUT_SECONDS = 5.0;
        private Constants.Side side;

        public AprilTagAction(Constants.Side side) {
            this(side, DEFAULT_TIMEOUT_SECONDS);
        }

        public AprilTagAction(Constants.Side side, double timeoutSeconds) {
            super(timeoutSeconds);
            this.side = side;
        }

        public boolean logic() {

            if (motif != Motif.UNKNOWN) return false;
            LLResult result = limelight.getLatestResult();
            if (result != null && result.isValid()) {
                List<LLResultTypes.FiducialResult> fiducials = result.getFiducialResults();
                boolean has21 = false;
                boolean has22 = false;
                boolean has23 = false;

                for (LLResultTypes.FiducialResult fiducial : fiducials) {
                    int id = fiducial.getFiducialId();
                    switch (id) {
                        case 21:
                            has21 = true;
                            break;
                        case 22:
                            has22 = true;
                            break;
                        case 23:
                            has23 = true;
                            break;
                    }
                }

                // ughhhhhhhhhhhhhhhhhhhhhh sometimes we can see two from the starting position
                // (back of the obelisk) so account for that
                if ((has21 && !has22 && !has23)
                        || (has21 && !has22 && has23 && side == Constants.Side.RED)
                        || (has21 && has22 && !has23 && side == Constants.Side.BLUE)) {
                    motif = Motif.GREEN_PURPLE_PURPLE;

                    // debug
                    telemetry.addData("21", has21);
                    telemetry.addData("22", has22);
                    telemetry.addData("23", has23);
                    telemetry.addData("motif", motif.name());
                    telemetry.update();

                    return false;
                }
                if ((!has21 && has22 && !has23)
                        || (has21 && has22 && !has23 && side == Constants.Side.RED)
                        || (!has21 && has22 && has23 && side == Constants.Side.BLUE)) {
                    motif = Motif.PURPLE_GREEN_PURPLE;

                    // debug
                    telemetry.addData("21", has21);
                    telemetry.addData("22", has22);
                    telemetry.addData("23", has23);
                    telemetry.addData("motif", motif.name());
                    telemetry.update();

                    return false;
                }
                if ((!has21 && !has22 && has23)
                        || (!has21 && has22 && has23 && side == Constants.Side.RED)
                        || (has21 && !has22 && has23 && side == Constants.Side.BLUE)) {
                    motif = Motif.PURPLE_PURPLE_GREEN;

                    // debug
                    telemetry.addData("21", has21);
                    telemetry.addData("22", has22);
                    telemetry.addData("23", has23);
                    telemetry.addData("motif", motif.name());
                    telemetry.update();

                    return false;
                }
            }
            return true;
        }
    }
}
