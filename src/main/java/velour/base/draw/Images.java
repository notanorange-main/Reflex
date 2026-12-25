/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.draw;

import velour.base.gl.BoxShader;
import velour.base.gl.Shader;
import velour.base.gl.Shape;

public class Images {
    private static final Shader IMAGE = new Shader("image");

    public static void rounded(double x, double y, double w, double h, double radius, double u, double v, double uWide,
            double vTall, double alpha) {
        Shape.begin(IMAGE, x, y, w, h, 0);
        IMAGE.set("u_box", x, y, w, h);
        IMAGE.set("u_radius", BoxShader.round(w, h, radius));
        IMAGE.set("u_part", u, v, uWide, vTall);
        IMAGE.set("u_alpha", alpha);
        Shape.end();
    }
}
