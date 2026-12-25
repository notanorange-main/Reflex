/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.draw;

import velour.base.gl.BoxShader;
import velour.base.gl.Shader;
import velour.base.gl.Shape;

public class Shadows {
    private static final Shader SHADOW = new Shader("shadow");

    //draw this 1st then it ontop
    public static void draw(double x, double y, double w, double h, double radius, double size, int color) {
        if (w <= 0 || h <= 0) {
            return;
        }

        Shape.begin(SHADOW, x, y, w, h, size);
        SHADOW.set("u_box", x, y, w, h);
        SHADOW.set("u_radius", BoxShader.round(w, h, radius));
        SHADOW.set("u_blur", Math.max(0.01, size));
        Shape.color(SHADOW, "u_colorA", color);
        Shape.end();
    }
}
