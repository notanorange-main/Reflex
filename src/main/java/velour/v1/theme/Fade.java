/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.theme;

import velour.base.color.Colors;

/**
 * fades a panel or wtbr u want
 */
public class Fade {
    private static double alpha = 1;

    public static void set(double amount) {
        alpha = amount;
    }

    public static double get() {
        return alpha;
    }
    public static int color(int color) {
        return Colors.fade(color, alpha);
    }
}
