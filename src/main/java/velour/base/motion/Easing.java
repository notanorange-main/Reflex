/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.motion;

/**
 * how an anim speeds up and slows down
 */
public enum Easing {
    LINEAR, IN, OUT, IN_OUT, BACK, ELASTIC, BOUNCE;

    public double apply(double t) {
        double left = 1.0 - t;

        switch (this) {
        case IN:
            return t * t * t;
        case OUT:
            return 1.0 - left * left * left;
        case IN_OUT:
            return t < 0.5 ? 4.0 * t * t * t : 1.0 - 4.0 * left * left * left;
        case BACK:
            return 1.0 - left * left * (2.7 * left - 1.7);
        case ELASTIC:
            if (t <= 0.0 || t >= 1.0) {
                return t;
            }
            return 1.0 - Math.pow(2.0, -10.0 * t) * Math.cos(t * Math.PI * 6.0);
        case BOUNCE:
            return bounce(t);
        default:
            return t;
        }
    }

    private static double bounce(double t) {
        double hop = 7.5625;

        if (t < 1.0 / 2.75) {
            return hop * t * t;
        } else if (t < 2.0 / 2.75) {
            t -= 1.5 / 2.75;
            return hop * t * t + 0.75;
        } else if (t < 2.5 / 2.75) {
            t -= 2.25 / 2.75;
            return hop * t * t + 0.9375;
        }
        t -= 2.625 / 2.75;
        return hop * t * t + 0.984375;
    }
}
