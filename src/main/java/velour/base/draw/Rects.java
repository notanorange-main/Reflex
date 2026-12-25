/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.draw;

import velour.base.gl.BoxShader;

public class Rects {
    public static void fill(double x, double y, double w, double h, int color) {
        BoxShader.draw(x, y, w, h, 0, 0, color, color, false);
    }

    public static void rounded(double x, double y, double w, double h, double radius, int color) {
        BoxShader.draw(x, y, w, h, radius, 0, color, color, false);
    }

    public static void outline(double x, double y, double w, double h, double radius, double thick, int color) {
        BoxShader.draw(x, y, w, h, radius, thick, color, color, false);
    }
}
