/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.svg;

import static net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL.*;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.internal.buffer.IntBuffer;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.lax1dude.eaglercraft.v1_8.opengl.WorldRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

/**
 * draws a svg
 */
public class Svg {
    private final String name;
    private final boolean colors;

    private SvgFile file;
    private int texture = -1;
    private int madeWidth;
    private int madeHeight;

    // colors keeps the ones in the file, false makes it white so u pick
    public Svg(String name, boolean colors) {
        this.name = name;
        this.colors = colors;
    }

    public void draw(double x, double y, double height, int color) {
        if (color >>> 24 < 4) {
            return;
        }

        load();
        int scale = Minecraft.getMinecraft().scaledResolution.getScaleFactor();
        int tall = Math.max(1, (int) Math.round(height * scale));
        make(Math.max(1, (int) Math.round(tall * file.shape())), tall);

        // on a real pixel or its blurry
        double left = (double) Math.round(x * scale) / scale;
        double top = (double) Math.round(y * scale) / scale;
        double right = left + (double) madeWidth / scale;
        double bottom = top + (double) madeHeight / scale;
        int r = color >> 16 & 255;
        int g = color >> 8 & 255;
        int b = color & 255;
        int a = color >>> 24;

        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.tryBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.bindTexture(texture);

        WorldRenderer renderer = Tessellator.getInstance().getWorldRenderer();
        renderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        renderer.pos(left, bottom, 0).tex(0, 1).color(r, g, b, a).endVertex();
        renderer.pos(right, bottom, 0).tex(1, 1).color(r, g, b, a).endVertex();
        renderer.pos(right, top, 0).tex(1, 0).color(r, g, b, a).endVertex();
        renderer.pos(left, top, 0).tex(0, 0).color(r, g, b, a).endVertex();
        Tessellator.getInstance().draw();

        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
    }

    public void middle(double x, double y, double size, int color) {
        int scale = Minecraft.getMinecraft().scaledResolution.getScaleFactor();
        double tall = Math.max(12, Math.round(size * 1.1 * scale / 12) * 12) / (double) scale;
        draw(x - tall / 2, y - tall / 2, tall, color);
    }

    public double width(double height) {
        load();
        return height * file.shape();
    }

    private void load() {
        if (file == null) {
            file = new SvgFile(EagRuntime.getRequiredResourceString("/assets/velour/icons/" + name + ".svg"));
        }
    }

    // only when the size or gui scale changes
    private void make(int width, int height) {
        if (texture != -1 && width == madeWidth && height == madeHeight) {
            return;
        }
        if (texture == -1) {
            texture = GlStateManager.generateTexture();
        }
        madeWidth = width;
        madeHeight = height;

        int[] picture = file.draw(width, height, !colors);
        IntBuffer pixels = EagRuntime.allocateIntBuffer(picture.length);
        pixels.put(picture);
        pixels.flip();
        GlStateManager.bindTexture(texture);
        _wglTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, width, height, 0, GL_RGBA, GL_UNSIGNED_BYTE, pixels);
        EagRuntime.freeIntBuffer(pixels);

        _wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        _wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        _wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        _wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    }
}
