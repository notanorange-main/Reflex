/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.motion;

/**
 * goes to a numb thatchanges liek ur mouse
 */
public class Follow {
    private final double speed;

    private double value;
    private double target;
    private double last;

    //low = faster
    public Follow(double speed) {
        this.speed = speed;
    }

    public void to(double target) {
        this.target = target;
    }

    public void set(double value) {
        this.value = value;
        this.target = value;
    }

    public double get() {
        double now = Clock.now();
        double passed = Math.min(50, now - last);
        last = now;

        if (Math.abs(target - value) < 0.0005) {
            value = target;
            return value;
        }

        Clock.moved();
        value += (target - value) * (1 - Math.exp(-passed / speed));
        return value;
    }
}
