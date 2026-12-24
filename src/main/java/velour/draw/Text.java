/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.draw;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;

/**
 * jst mc's own font for now on (later when we add font renderer)
 */
public class Text {
    public static void draw(String text, double x, double y, int color) {
        string(text, x, y, color, false);
    }

    public static void shadow(String text, double x, double y, int color) {
        string(text, x, y, color, true);
    }

    public static void centered(String text, double x, double y, int color) {
        string(text, x - width(text) / 2.0, y, color, false);
    }

    public static void right(String text, double x, double y, int color) {
        string(text, x - width(text), y, color, false);
    }

    public static int width(String text) {
        return Minecraft.getMinecraft().fontRendererObj.getStringWidth(text);
    }

    private static void string(String text, double x, double y, int color, boolean shadow) {
        if (color >>> 24 < 4) {
            return;
        }

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ZERO);
        Minecraft.getMinecraft().fontRendererObj.drawString(text, (int) Math.floor(x), (int) Math.floor(y), color,
                shadow);
        GlStateManager.disableBlend();
    }
}
