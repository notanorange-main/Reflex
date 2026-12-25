/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.motion;

/**
 * a number thatslides, goes by time NOT frames taht fixes lag in anims
 */
public class Animation {
    private final double millis;
    private final Easing easing;

    private double from;
    private double target;
    private double wait;
    private double startedAt;
    private boolean started = true;
    private boolean moving;

    public Animation(double millis, Easing easing) {
        this.millis = millis;
        this.easing = easing;
    }

    public void to(double value) {
        to(value, 0);
    }

    public void to(double value, double delay) {
        if (value == target) {
            return;
        }

        from = get();
        target = value;
        wait = delay;
        started = false;
        moving = true;
    }

    public void set(double value) {
        from = value;
        target = value;
        moving = false;
    }

    public double get() {
        if (!moving) {
            return target;
        }

        double now = Clock.now();
        Clock.moved();

        if (!started) {
            started = true;
            startedAt = now + wait;
        }

        double t = (now - startedAt) / millis;
        if (t >= 1.0) {
            moving = false;
            return target;
        }
        return from + (target - from) * easing.apply(Math.max(0.0, t));
    }

    public boolean moving() {
        return moving;
    }
}
