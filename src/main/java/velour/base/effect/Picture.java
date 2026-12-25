/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.effect;

import net.lax1dude.eaglercraft.v1_8.opengl.DrawUtils;
import velour.base.gl.Shader;

/**
 * draws the last screen cpy back
 */
public class Picture {
    private static final Shader PICTURE = new Shader("screen", "picture");

    public static void draw(double softX, double softY, double alpha, double dark) {
        PICTURE.use();
        PICTURE.set("u_soft", softX, softY);
        PICTURE.set("u_alpha", alpha);
        PICTURE.set("u_dark", dark);
        DrawUtils.drawStandardQuad2D();
    }
}
