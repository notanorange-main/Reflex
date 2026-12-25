/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.effect;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.opengl.EaglercraftGPU;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.lax1dude.eaglercraft.v1_8.opengl.WorldRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import velour.base.gl.ScreenCopy;

public class Panorama {
    private static final int TALL = 360;

    private static final ResourceLocation[] SIDES = new ResourceLocation[6];
    private static final ScreenCopy small = new ScreenCopy();

    static {
        for (int i = 0; i < 6; i++) {
            SIDES[i] = new ResourceLocation("velour/panorama_" + i + ".png");
        }
    }

    public static void draw(double turn, double blur, double dark) {
        Minecraft mc = Minecraft.getMinecraft();
        int h = Math.min(TALL, mc.displayHeight);
        int w = Math.max(1, h * mc.displayWidth / mc.displayHeight);

        GlStateManager.viewport(0, 0, w, h);
        world(turn, (float) w / h);
        GlStateManager.disableDepth();
        GlStateManager.disableBlend();
        small.take(w, h);
        Gaussian.blur(small, w, h, blur);

        GlStateManager.viewport(0, 0, mc.displayWidth, mc.displayHeight);
        small.bind();
        Picture.draw(1.0 / w, 1.0 / h, 1, dark);
        GlStateManager.enableBlend();
        GlStateManager.enableDepth();
    }

    private static void world(double turn, float shape) {
        GlStateManager.matrixMode(GL_PROJECTION);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.gluPerspective(75.0f, shape, 0.05f, 10.0f);
        GlStateManager.matrixMode(GL_MODELVIEW);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();

        GlStateManager.rotate(180.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate(8.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate((float) -(turn % 360), 0.0f, 1.0f, 0.0f);

        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.disableCull();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);

        for (int i = 0; i < 4; i++) {
            side(i);
            GlStateManager.rotate(90.0f, 0.0f, 1.0f, 0.0f);
        }
        GlStateManager.rotate(90.0f, 1.0f, 0.0f, 0.0f);
        side(4);
        GlStateManager.rotate(180.0f, 1.0f, 0.0f, 0.0f);
        side(5);

        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableCull();
        GlStateManager.enableAlpha();
        GlStateManager.matrixMode(GL_PROJECTION);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(GL_MODELVIEW);
        GlStateManager.popMatrix();
    }

    private static void side(int index) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(SIDES[index]);
        EaglercraftGPU.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        EaglercraftGPU.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        EaglercraftGPU.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        EaglercraftGPU.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

        WorldRenderer renderer = Tessellator.getInstance().getWorldRenderer();
        renderer.begin(7, DefaultVertexFormats.POSITION_TEX);
        renderer.pos(-1, -1, 1).tex(0, 0).endVertex();
        renderer.pos(1, -1, 1).tex(1, 0).endVertex();
        renderer.pos(1, 1, 1).tex(1, 1).endVertex();
        renderer.pos(-1, 1, 1).tex(0, 1).endVertex();
        Tessellator.getInstance().draw();
    }
}
