/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.draw;

import velour.base.gl.Shader;
import velour.base.gl.Shape;

public class Triangles {
    private static final Shader TRIANGLE = new Shader("triangle");

    public static void fill(double x1, double y1, double x2, double y2, double x3, double y3, int color) {
        double x = Math.min(x1, Math.min(x2, x3));
        double y = Math.min(y1, Math.min(y2, y3));
        double w = Math.max(x1, Math.max(x2, x3)) - x;
        double h = Math.max(y1, Math.max(y2, y3)) - y;

        Shape.begin(TRIANGLE, x, y, w, h, 0);
        TRIANGLE.set("u_points", x1, y1, x2, y2);
        TRIANGLE.set("u_point3", x3, y3);
        Shape.color(TRIANGLE, "u_colorA", color);
        Shape.end();
    }
}
