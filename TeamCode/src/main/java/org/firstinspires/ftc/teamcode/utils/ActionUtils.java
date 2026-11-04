package org.firstinspires.ftc.teamcode.utils;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.ParallelAction;
import com.qualcomm.robotcore.util.ElapsedTime;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;

/**
 * Utility interface for creating {@link Action}s and {@link SequentialAction}s
 * for use with RoadRunner 1.0.
 * <p>
 * I really hate how Java does function references/functional interfaces.
 * Why can't I just pass a function reference like any other sane language?
 * This interface takes {@link Runnable}s first; {@link Action}s are rarer, so to convert those
 * you'll need to run {@link #to}. I don't like it either.
 * </p>
 * 
 * @author Christian Zhou-Zheng
 * @author Team 6069
 * @version 0.2.1
 * @since 2024-10-30
 * @see AutonomousActions
 * @see Action
 * @see Runnable
 * @see FunctionalInterface
 * @see SequentialAction
 * @see ParallelAction
 */
@FunctionalInterface
public interface ActionUtils extends Action, Runnable {
    long defaultPollIntervalMs = 50;

    /**
     * Assume everything is a Runnable for type discrimination.
     */
    void run();

    /**
     * We provide a default override to the Action run() method
     * to get around type discrimination.
     *
     * @param packet an incoming telemetry packet
     * @return whether to repeat the Action
     */
    @Override
    default boolean run(@NonNull TelemetryPacket packet) {
        throw new UnsupportedOperationException("This is a Runnable, not an Action");
    }

    /**
     * Converts an Action/Runnable to an Action.
     * 
     * @param runnable the Action/Runnable to wrap
     * @return the Action that runs the Runnable or just the Action
     * @see Action
     * @see Runnable
     */
    static Action from(ActionUtils runnable) {
        return new Action() {
            @Override
            public boolean run(@NonNull TelemetryPacket packet) {
                // Java doesn't do discriminated type promotion so we have to
                // hack around this with a try/catch
                try {
                    // try to run as Action. VERY important to do this first!
                    return runnable.run(packet);
                } catch (UnsupportedOperationException e) {
                    runnable.run();
                    // the return type of Action.run() should indicate
                    // whether to RUN AGAIN, not stop. always no here
                    return false;
                }
            }
        };
    }

    /**
     * Converts an Action to an Action/Runnable.
     *
     * @param action the Action to wrap
     * @return the ActionUtil that wraps the Action
     * @see Action
     */
    static ActionUtils to(Action action) {
        return new ActionUtils() {
            @Override
            public void run() {
                throw new UnsupportedOperationException("This is an Action, not a Runnable");
            }

            @Override
            public boolean run(@NonNull TelemetryPacket telemetryPacket) {
                return action.run(telemetryPacket);
            }
        };
    }

    /**
     * Converts an array of Actions/Runnables to an ArrayList of Actions.
     *
     * @param runnables the array of Actions/Runnables
     * @return the ArrayList of Actions that run each Action/Runnable
     * @see #from(ActionUtils)
     */
    static ArrayList<Action> fromAll(ActionUtils... runnables) {
        ArrayList<Action> actions = new ArrayList<>();
        for (ActionUtils runnable : runnables) actions.add(from(runnable));
        return actions;
    }

    /**
     * Converts an array of Actions to an ArrayList of Actions/Runnables.
     *
     * @param actions the array of Actions
     * @return the ArrayList of ActionUtils that wrap each Action
     * @see #to(Action)
     */
    static ArrayList<ActionUtils> toAll(Action... actions) {
        ArrayList<ActionUtils> runnables = new ArrayList<>();
        for (Action action : actions) runnables.add(to(action));
        return runnables;
    }

    /**
     * Converts an array of Actions/Runnables to a SequentialAction.
     * Pass function references (Runnables) or other ActionUtils to this.
     * Wrap Actions first using to().
     *
     * @param runnables the array of Actions/Runnables
     * @return the SequentialAction consisting of all actions and runnables
     *         executed in the order they were passed
     * @see #fromAll(ActionUtils...)
     * @see SequentialAction
     */
    static SequentialAction asSequential(ActionUtils... runnables) {
        return new SequentialAction(fromAll(runnables));
    }

    /**
     * Converts an array of Actions/Runnables objects to a ParallelAction.
     * Pass function references (Runnables) or other ActionUtils to this.
     * Wrap Actions first using to().
     *
     * @param runnables the array of Actions/Runnables
     * @return the ParallelAction consisting of all actions and runnables
     *         executed simultaneously
     * @see #fromAll(ActionUtils...)
     * @see ParallelAction
     */
    static ParallelAction asParallel(ActionUtils... runnables) {
        return new ParallelAction(fromAll(runnables));
    }

    /**
     * Since {@link ParallelAction} doesn't stop until all of its constituent {@link Action}s do,
     * this provides the alternative: a ParallelAction that finishes as soon as the first does.
     *
     * @see ParallelAction
     */
    class PriorityParallelAction implements Action {
        private boolean secondRunning = true;
        private final Action primary;
        private final Action secondary;

        PriorityParallelAction(Action primary, Action secondary) {
            this.primary = primary;
            this.secondary = secondary;
        }

        @Override
        public boolean run(@NonNull TelemetryPacket t) {
            if (secondRunning) secondRunning = secondary.run(t);
            return primary.run(t);
        }
    }

    /**
     * Since {@link ParallelAction} doesn't stop until all of its constituent {@link Action}s do,
     * this provides the alternative: a ParallelAction that finishes as soon as the first does.
     *
     * @param primary The uninterruptible action
     * @param secondary The interruptible action
     * @return the Action consisting of both that finishes as soon as the first does
     * @see ParallelAction
     */
    static Action priorityAction(Action primary, Action secondary) {
        return new PriorityParallelAction(primary, secondary);
    }

    /**
     * Action to sleep for a given number of milliseconds.
     * Just kind of useful so you aren't using lambdas all over.
     * 
     * @param millis the number of milliseconds to sleep
     * @return the Action that sleeps for the given number of milliseconds
     * @see #blockUntil(BooleanSupplier, long)
     */
    static Action sleepA(long millis) {
        return blockUntil(() -> false, millis);
    }

    /**
     * Action to block until a condition is met or a timeout is reached.
     *
     * @param condition the condition to check (boolean-valued lambda)
     * @param timeout the maximum time to wait in milliseconds
     * @return the Action that blocks until the condition is met
     *         or the timeout is reached
     * @see #blockUntil(BooleanSupplier, long, long)
     */
    static Action blockUntilA(
        BooleanSupplier condition,
        long timeout
    ) {
        // please keep in mind that BooleanSupplier is a functional interface
        // and therefore a simple boolean lambda will suffice
        return blockUntil(condition, timeout, defaultPollIntervalMs);
    }

    /**
     * Action to block until a condition is met or a timeout is reached,
     * with a custom poll interval.
     * 
     * @param condition the condition to check (boolean-valued lambda)
     * @param timeout the maximum time to wait in milliseconds
     * @param pollIntervalMs the time to wait between condition checks
     * @return the Action that blocks until the condition is met
     *         or the timeout is reached
     */
    static Action blockUntilA(
        BooleanSupplier condition,
        long timeout,
        long pollIntervalMs
    ) {
        // TODO refactor to make better use of return types
        // and add the ability to keep running something (runUntil)
        return new Action() {
            @Override
            public boolean run(@NonNull TelemetryPacket packet) {
                // hopefully self explanatory
                long startTime = System.currentTimeMillis();
                long endTime = startTime + timeout;

                while (System.currentTimeMillis() < endTime) {
                    if (condition.getAsBoolean()) {
                        return false;
                    }
                    try {
                        Thread.sleep(Math.max(Math.min(pollIntervalMs,
                                endTime - System.currentTimeMillis()), 0));
                    } catch (Exception ignored) {}
                }

                return false;
            }
        };
    }

    /**
     * ActionUtils to sleep for a given number of milliseconds.
     * Just kind of useful so you aren't using lambdas all over.
     *
     * @param millis the number of milliseconds to sleep
     * @return the ActionUtils that sleeps for the given number of milliseconds
     * @see #sleep(long)
     */
    static ActionUtils sleep(long millis) { return to(sleepA(millis)); }


    /**
     * Utils to block until a condition is met or a timeout is reached.
     *
     * @param condition the condition to check (boolean-valued lambda)
     * @param timeout the maximum time to wait in milliseconds
     * @return the ActionUtils that blocks until the condition is met
     *         or the timeout is reached
     * @see #blockUntil(BooleanSupplier, long)
     */
    static ActionUtils blockUntil(BooleanSupplier condition, long timeout) {
        return to(blockUntilA(condition, timeout));
    }

    /**
     * ActionUtils to block until a condition is met or a timeout is reached,
     * with a custom poll interval.
     *
     * @param condition the condition to check (boolean-valued lambda)
     * @param timeout the maximum time to wait in milliseconds
     * @param pollIntervalMs the time to wait between condition checks
     * @return the ActionUtils that blocks until the condition is met
     *         or the timeout is reached
     * @see #blockUntil(BooleanSupplier, long, long)
     */
    static ActionUtils blockUntil(
            BooleanSupplier condition,
            long timeout,
            long pollIntervalMs
    ) {
        return to(blockUntilA(condition, timeout, pollIntervalMs));
    }

    class NoopAction implements Action {
        public NoopAction() {}
        @Override
        public boolean run(@NonNull TelemetryPacket telemetryPacket) { return false; }
    }

    abstract class BaseTimedAction implements Action {
        private final double timeoutSeconds;
        private ElapsedTime timer;
        protected boolean hasStarted = false;

        public BaseTimedAction(double timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }

        protected abstract boolean logic();

        @Override
        public boolean run(@NonNull TelemetryPacket telemetryPacket) {
            // run this first so hasStarted is false the first time and true all other times
            boolean response = logic();
            if (timer == null) {
                timer = new ElapsedTime();
                hasStarted = true;
            }
            // finish if either the logic tells us to or the timer runs out
            return response && (timer.seconds() < timeoutSeconds);
        }
    }
}