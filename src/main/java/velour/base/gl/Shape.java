/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.gl;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.opengl.DrawUtils;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;

/**
 * the stuff every shape does before and after it draws
 */
public class Shape {
    // extra is how far + its og size
    public static void begin(Shader shader, double x, double y, double w, double h, double extra) {
        Matrix.read();

        double pad = extra + 1;

        shader.use();
        shader.set("u_area", x - pad, y - pad, w + pad * 2, h + pad * 2);
        side(shader, "u_right", Matrix.right);
        side(shader, "u_down", Matrix.down);
        side(shader, "u_start", Matrix.start);
        shader.set("u_scale", Matrix.scale());
    }

    public static void end() {
        //blending mwah
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ZERO);
        DrawUtils.drawStandardQuad2D();
        GlStateManager.disableBlend();
    }

    public static void color(Shader shader, String uniform, int color) {
        shader.set(uniform, (color >> 16 & 255) / 255.0, (color >> 8 & 255) / 255.0, (color & 255) / 255.0,
                (color >>> 24) / 255.0);
    }

    private static void side(Shader shader, String uniform, float[] v) {
        shader.set(uniform, v[0], v[1], v[2], v[3]);
    }
}
