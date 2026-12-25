/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.gl;

/**
 * rects gradients circles traingles are all the same shader w/ diff names
 */
public class BoxShader {
    private static final Shader BOX = new Shader("box");

    public static void draw(double x, double y, double w, double h, double radius, double thick, int colorA,
            int colorB, boolean sideways) {
        if (w <= 0 || h <= 0) {
            return;
        }

        Shape.begin(BOX, x, y, w, h, 0);
        BOX.set("u_box", x, y, w, h);
        BOX.set("u_radius", round(w, h, radius));
        BOX.set("u_thick", thick);
        BOX.set("u_sideways", sideways ? 1 : 0);
        Shape.color(BOX, "u_colorA", colorA);
        Shape.color(BOX, "u_colorB", colorB);
        Shape.end();
    }

    public static double round(double w, double h, double radius) {
        return Math.max(0, Math.min(radius, Math.min(w, h) / 2));
    }
}
