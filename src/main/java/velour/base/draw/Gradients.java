/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.draw;

import velour.base.gl.BoxShader;

public class Gradients {
    public static void down(double x, double y, double w, double h, int top, int bottom) {
        BoxShader.draw(x, y, w, h, 0, 0, top, bottom, false);
    }

    public static void across(double x, double y, double w, double h, int left, int right) {
        BoxShader.draw(x, y, w, h, 0, 0, left, right, true);
    }

    public static void rounded(double x, double y, double w, double h, double radius, int top, int bottom) {
        BoxShader.draw(x, y, w, h, radius, 0, top, bottom, false);
    }

    public static void roundedAcross(double x, double y, double w, double h, double radius, int left, int right) {
        BoxShader.draw(x, y, w, h, radius, 0, left, right, true);
    }
}
