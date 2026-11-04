package org.firstinspires.ftc.teamcode.mechanisms.reference_code;

import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.atomic.AtomicInteger;

public class IntakeColorSensor {

    private final ColorSensor colorSensor;
    private final DistanceSensor distanceSensor;

    // TODO: tune these parameters
    private static final int BUFFER_SIZE = 10;  // 0.05 sec at 5ms per poll
    private static final int POLL_INTERVAL_MS = 5;
    // TODO: tune me
    private static final double BLOCK_DISTANCE_IN = 0.3;

    private final DominantColor[] buffer;
    private final AtomicInteger currentIndex;
    private final Handler handler;
    private volatile boolean isRunning;

    public enum DominantColor {
        RED, GREEN, BLUE
    }

    public IntakeColorSensor(HardwareMap hardwareMap) {
        colorSensor = hardwareMap.get(ColorSensor.class, "ColorSensor");
        distanceSensor = hardwareMap.get(DistanceSensor.class, "ColorSensor");

        buffer = new DominantColor[BUFFER_SIZE];
        currentIndex = new AtomicInteger(0);
        this.handler = new Handler(Looper.getMainLooper());
    }

    private final Runnable pollTask = new Runnable() {
        @Override
        public void run() {
            if (!isRunning) return;

            // Read sensor and determine dominant color
            double red = colorSensor.red();
            double green = colorSensor.green();
            double blue = colorSensor.blue();

            DominantColor dominant;
            if (red > green && red > blue) {
                dominant = DominantColor.RED;
            } else if (blue > red && blue > green) {
                dominant = DominantColor.BLUE;
            } else {
                // green ~ yellow so we default to it in a tie
                dominant = DominantColor.GREEN;
            }

            // Store in circular buffer
            int index = currentIndex.getAndIncrement() % BUFFER_SIZE;
            buffer[index] = dominant;

            // Schedule next run if still running
            if (isRunning) {
                handler.postDelayed(this, POLL_INTERVAL_MS);
            }
        }
    };

    public DominantColor getMostDominantColor() {
        int[] counts = new int[DominantColor.values().length];
        int maxCount = 0;
        DominantColor mostDominant = null;

        // Count occurrences of each color
        for (DominantColor color : buffer) {
            if (color != null) {
                int index = color.ordinal();
                counts[index]++;
                if (counts[index] > maxCount) {
                    maxCount = counts[index];
                    mostDominant = color;
                }
            }
        }

        return mostDominant;
    }

    public void startPolling() {
        if (!isRunning) {
            isRunning = true;
            handler.post(pollTask);
        }
    }

    public void stopPolling() {
        isRunning = false;
        handler.removeCallbacks(pollTask);
    }

    // testing
    public int blue() { return colorSensor.blue(); }
    public int red() { return colorSensor.red(); }
    public int green() { return colorSensor.green(); }

    public double distanceInches() {
        return distanceSensor.getDistance(DistanceUnit.INCH);
    }

    public boolean probablyBlueBlock() {
        return getMostDominantColor() == DominantColor.BLUE && hasBlock();
    }

    public boolean probablyRedBlock() {
        return getMostDominantColor() == DominantColor.RED && hasBlock();
    }

    public boolean probablyYellowBlock() {
        return getMostDominantColor() == DominantColor.GREEN && hasBlock();
    }

    public boolean hasBlock() {
        if (!isRunning) return false;
        return distanceInches() <= BLOCK_DISTANCE_IN;
    }

    // only needed as a BooleanSupplier for getBlock
    public boolean hasntBlock() {
        if (!isRunning) return false;
        return !hasBlock();
    }
}
