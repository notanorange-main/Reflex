/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.effect;

import static net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL.*;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;
import velour.base.gl.BoxShader;
import velour.base.gl.ScreenCopy;
import velour.base.gl.Shader;
import velour.base.gl.Shape;

public class Glass {
    private static final Shader GLASS = new Shader("glass");
    private static final int SMALLER = 4;

    private static final ScreenCopy full = new ScreenCopy();
    private static final ScreenCopy small = new ScreenCopy();

    public static void draw(double x, double y, double w, double h, double radius, double dark, double alpha) {
        if (alpha <= 0 || w <= 0 || h <= 0) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        int width = mc.displayWidth;
        int height = mc.displayHeight;
        int smallW = Math.max(1, width / SMALLER);
        int smallH = Math.max(1, height / SMALLER);

        GlStateManager.disableDepth();
        GlStateManager.disableBlend();

        full.take(width, height);
        GlStateManager.viewport(0, 0, smallW, smallH);
        Picture.draw(1.0 / width, 1.0 / height, 1, 0);
        small.take(smallW, smallH);
        Gaussian.blur(small, smallW, smallH, 3);

        GlStateManager.viewport(0, 0, width, height);
        _wglEnable(GL_SCISSOR_TEST);
        _wglScissor(0, 0, smallW, smallH);
        full.bind();
        Picture.draw(0, 0, 1, 0);
        _wglDisable(GL_SCISSOR_TEST);

        small.bind();
        Shape.begin(GLASS, x, y, w, h, 0);
        GLASS.set("u_screen", width, height);
        GLASS.set("u_box", x, y, w, h);
        GLASS.set("u_radius", BoxShader.round(w, h, radius));
        GLASS.set("u_dark", dark);
        GLASS.set("u_alpha", alpha);
        Shape.end();
        GlStateManager.enableDepth();
    }
}
