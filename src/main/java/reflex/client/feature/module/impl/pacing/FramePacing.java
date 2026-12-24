/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.pacing;

/**
 * This keeps every frame the same rate which makes the game SUPER SMOOTH, like thats alot smooter then 35-60 fps
 */
public class FramePacing {
    //all the fps options
    private static final int[] STEPS = { 30, 35, 40, 45, 50, 60, 75, 90, 120, 144 };

    private static final double SECOND = 1.0e9;

    private static int step = 5;

    private static long lastFrame;
    private static int skipped;

    //how long the last sec was
    private static long secondStart;
    private static int frames;
    private static int late;

    //how many good secs in a row, and how many it needs before trying a higher fps
    private static int good;
    private static int needed = 5;
    private static boolean justRaised;

    public static int fps() {
        return STEPS[step];
    }

    //a frame ends
    public static void frame(long now, boolean playing) {
        double length = now - lastFrame;
        lastFrame = now;

        if (!playing) {
            startSecond(now);
            return;
        }

        frames++;
        if (length > SECOND / fps() * 1.25) {
            late++;
        }

        if (now - secondStart >= SECOND) {
            pick();
            startSecond(now);
        }
    }

    //drops right away
    private static void pick() {
        double lateFrames = (double) late / frames;

        if (lateFrames > 0.1) {
            needed = justRaised ? Math.min(60, needed * 2) : 5;
            justRaised = false;
            step = Math.max(0, step - 1);
            good = 0;
            return;
        }

        good++;
        if (good >= 5) {
            justRaised = false;
        }
        if (good >= needed && step < STEPS.length - 1) {
            step++;
            justRaised = true;
            good = 0;
        }
    }

    private static void startSecond(long now) {
        secondStart = now;
        frames = 0;
        late = 0;
    }

    //true if its already busy
    public static boolean chunksCanWait(long now, int fps) {
        boolean busy = now - lastFrame > SECOND / fps * 0.4;

        //no more than 3 in a row cuz then they stop loading
        if (busy && skipped < 3) {
            skipped++;
            return true;
        }

        skipped = 0;
        return false;
    }
}