/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.motion;

public class Loop {
    public static double get(double millis) {
        Clock.moved();
        return Clock.now() % millis / millis;
    }

    public static double wave(double millis) {
        return 1 - Math.abs(get(millis) * 2 - 1);
    }
}
