/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.draw;

import velour.base.gl.Shader;
import velour.base.gl.Shape;

public class Lines {
    private static final Shader LINE = new Shader("line");

    public static void draw(double x1, double y1, double x2, double y2, double thick, int color) {
        double x = Math.min(x1, x2);
        double y = Math.min(y1, y2);

        Shape.begin(LINE, x, y, Math.abs(x2 - x1), Math.abs(y2 - y1), thick / 2);
        LINE.set("u_points", x1, y1, x2, y2);
        LINE.set("u_thick", thick);
        Shape.color(LINE, "u_colorA", color);
        Shape.end();
    }
}
