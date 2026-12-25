/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.color;

import velour.base.motion.Clock;

/**
 * a color u can change or a rainbow that never stops
 */
public class Tint {
    private final int first;

    // 2 of them so chroma doesnt lose ur color
    private final Hsv plain = new Hsv();
    private final Hsv rainbow = new Hsv();

    private boolean chroma = false;
    private double speed = 0.5;
    private double last = 0;

    public Tint(int color) {
        first = color;
        reset();
    }

    //call this every frame cuz chroma keeps changing
    public int get() {
        if (!chroma) {
            return plain.get();
        }

        double now = Clock.now();
        rainbow.hue = (rainbow.hue + (now - last) / lap()) % 1;
        last = now;
        Clock.moved();
        return rainbow.get();
    }

    public void set(int color) {
        chroma = false;
        plain.set(color);
    }

    //back to how it started
    public void reset() {
        set(first);
        rainbow.set(0xFFFF4D4D);
        speed = 0.5;
    }

    // the one its using rn
    public Hsv hsv() {
        return chroma ? rainbow : plain;
    }

    public boolean isChroma() {
        return chroma;
    }

    public void setChroma(boolean on) {
        chroma = on;
        last = Clock.now();
    }

    //0 to 1
    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double value) {
        speed = value;
    }

    // how long the whole rainbow takes
    public double lap() {
        return 10000 - 9000 * speed;
    }

    //the color without chroma, for saving
    public int plain() {
        return plain.get();
    }
}
