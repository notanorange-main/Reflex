/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.font;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.lax1dude.eaglercraft.v1_8.opengl.WorldRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

/**
 * any .ttf in assets/velour/fonts, always sharp cuz it makes the letters for ur gui scale
 */
public class Font {
    public static boolean on = true;

    private final String name;
    private final double size;
    private final double line;

    private FontFile file;
    private FontSheet sheet;
    private int sheetScale;

    // size is how big in gui pixels, line is how far down the letters sit
    public Font(String name, double size, double line) {
        this.name = name;
        this.size = size;
        this.line = line;
    }

    public void draw(String text, double x, double y, int color) {
        //cant even see it
        if (color >>> 24 < 4 || text.length() == 0) {
            return;
        }
        if (!on) {
            GlStateManager.enableBlend();
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y + line - 7 * size / 8, 0);
            GlStateManager.scale(size / 8, size / 8, 1);
            Minecraft.getMinecraft().fontRendererObj.drawString(text, 0, 0, color);
            GlStateManager.popMatrix();
            GlStateManager.disableBlend();
            return;
        }

        int scale = Minecraft.getMinecraft().scaledResolution.getScaleFactor();
        load();
        if (sheet == null || sheetScale != scale) {
            if (sheet != null) {
                sheet.delete();
            }
            sheet = new FontSheet(file, size * scale);
            sheetScale = scale;
        }

        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        // last one stops the empty part of letters from cutting a hole in the hud
        GlStateManager.tryBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        sheet.bind();

        //whole word is 1 draw call
        WorldRenderer renderer = Tessellator.getInstance().getWorldRenderer();
        renderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);

        double unit = size * scale / file.unitsPerEm();
        double penX = x * scale;
        long penY = Math.round((y + line) * scale);
        int last = 0;

        for (int i = 0; i < text.length(); i++) {
            int letter = letter(text.charAt(i));
            int glyph = file.glyph(letter);
            penX += file.kern(last, glyph) * unit;

            if (sheet.width(letter) > 0) {
                quad(renderer, letter, penX, penY, scale, color);
            }
            penX += file.advance(glyph) * unit;
            last = glyph;
        }

        Tessellator.getInstance().draw();
        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
    }

    private void quad(WorldRenderer renderer, int letter, double penX, long penY, int scale, int color) {
        // closest quarter of a pixel
        long quarters = Math.round(penX * FontSheet.SHIFTS);
        int shift = (int) (quarters & FontSheet.SHIFTS - 1);
        int spot = letter * FontSheet.SHIFTS + shift;

        double left = (double) ((quarters - shift) / FontSheet.SHIFTS + sheet.left(letter)) / scale;
        double top = (double) (penY + sheet.top(letter)) / scale;
        double right = left + (double) sheet.width(letter) / scale;
        double bottom = top + (double) sheet.height(letter) / scale;

        double u1 = (double) sheet.x(spot) / FontSheet.WIDTH;
        double v1 = (double) sheet.y(spot) / sheet.pictureHeight();
        double u2 = u1 + (double) sheet.width(letter) / FontSheet.WIDTH;
        double v2 = v1 + (double) sheet.height(letter) / sheet.pictureHeight();

        int r = color >> 16 & 255;
        int g = color >> 8 & 255;
        int b = color & 255;
        int a = color >>> 24;
        renderer.pos(left, bottom, 0).tex(u1, v2).color(r, g, b, a).endVertex();
        renderer.pos(right, bottom, 0).tex(u2, v2).color(r, g, b, a).endVertex();
        renderer.pos(right, top, 0).tex(u2, v1).color(r, g, b, a).endVertex();
        renderer.pos(left, top, 0).tex(u1, v1).color(r, g, b, a).endVertex();
    }

    public int width(String text) {
        if (!on) {
            return (int) Math.ceil(Minecraft.getMinecraft().fontRendererObj.getStringWidth(text) * size / 8);
        }
        load();

        int total = 0;
        int last = 0;
        for (int i = 0; i < text.length(); i++) {
            int glyph = file.glyph(letter(text.charAt(i)));
            total += file.kern(last, glyph) + file.advance(glyph);
            last = glyph;
        }
        return (int) Math.ceil(total * size / file.unitsPerEm());
    }

    // if it doesnt have that letter u get a ?
    private int letter(char letter) {
        return letter < 256 && file.glyph(letter) != 0 ? letter : '?';
    }

    private void load() {
        if (file == null) {
            file = new FontFile(EagRuntime.getRequiredResourceBytes("/assets/velour/fonts/" + name + ".ttf"));
        }
    }
}
