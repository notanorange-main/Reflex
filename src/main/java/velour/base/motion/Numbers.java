/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.motion;

public class Numbers {
    public static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    public static int between(int from, int to, double t) {
        return (int) Math.round(from + (to - from) * t);
    }
}
