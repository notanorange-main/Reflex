/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.draw;

import velour.base.gl.BoxShader;

/**
 * x and y are the middle
 */
public class Circles {
    public static void fill(double x, double y, double radius, int color) {
        BoxShader.draw(x - radius, y - radius, radius * 2, radius * 2, radius, 0, color, color, false);
    }

    public static void ring(double x, double y, double radius, double thick, int color) {
        BoxShader.draw(x - radius, y - radius, radius * 2, radius * 2, radius, thick, color, color, false);
    }
}
