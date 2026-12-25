/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.effect;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.opengl.DrawUtils;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;
import velour.base.gl.ScreenCopy;
import velour.base.gl.Shader;

/**
 * blurs the world in the direction the camera turns (smears instead of shit ones)
 */
public class MotionBlur {
    private static final Shader BLUR = new Shader("screen", "motionblur");

    private static final double LIMIT = 0.4;

    private static final ScreenCopy screen = new ScreenCopy();
    private static final CameraTurn turn = new CameraTurn();
    private static final float[] projection = new float[16];

    private static double speedX;
    private static double speedY;
    private static double speedZ;
    private static long lastTime;

    public static void reset() {
        lastTime = 0;
    }

    public static void draw(double strength, int samples) {
        boolean normal = turn.read();
        GlStateManager.getFloat(GL_PROJECTION_MATRIX, projection);

        long now = System.nanoTime();
        double seconds = (now - lastTime) / 1.0e9;
        boolean first = lastTime == 0 || seconds > 0.25 || seconds <= 0;
        lastTime = now;

        if (first || !normal) {
            speedX = speedY = speedZ = 0;
            return;
        }

        speedX += (turn.x / seconds - speedX) * 0.7;
        speedY += (turn.y / seconds - speedY) * 0.7;
        speedZ += (turn.z / seconds - speedZ) * 0.7;

        double exposure = Math.max(seconds, 1.0 / 60.0) * strength;
        double amount = Math.sqrt(speedX * speedX + speedY * speedY + speedZ * speedZ) * exposure;

        if (amount * projection[5] * Minecraft.getMinecraft().displayHeight / 2 < 0.75) {
            return;
        }

        double scale = exposure * Math.min(1, LIMIT / amount);
        blur(speedX * scale, speedY * scale, speedZ * scale, samples);
    }

    private static void blur(double x, double y, double z, int samples) {
        GlStateManager.disableDepth();
        GlStateManager.disableBlend();

        pass(x / samples, y / samples, z / samples, samples);
        pass(x, y, z, samples);

        GlStateManager.enableDepth();
    }

    private static void pass(double x, double y, double z, int samples) {
        Minecraft mc = Minecraft.getMinecraft();
        screen.take(mc.displayWidth, mc.displayHeight);

        BLUR.use();
        BLUR.set("u_spin", x, y, z);
        BLUR.set("u_lens", 1 / projection[0], 1 / projection[5]);
        BLUR.set("u_samples", samples);
        DrawUtils.drawStandardQuad2D();
    }
}
