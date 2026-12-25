/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.effect;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;
import velour.base.gl.ScreenCopy;
import velour.base.motion.Animation;
import velour.base.motion.Clock;
import velour.base.motion.Easing;

/**
 * blur+darken behind menus
 */
public class MenuBlur {
    private static final int SMALLER = 4;

    private static final double DARK = 0.6;

    private static final ScreenCopy full = new ScreenCopy();
    private static final ScreenCopy small = new ScreenCopy();

    private static final Animation show = new Animation(300, Easing.LINEAR);
    private static double lastDraw = -1000;

    public static void draw(double strength) {
        double now = Clock.now();
        if (now - lastDraw > 150) {
            show.set(0);
        }
        lastDraw = now;

        show.to(1);
        blur(show.get(), strength);
    }

    public static void fadeOut(double strength) {
        show.to(0);
        double amount = show.get();
        if (amount > 0) {
            lastDraw = Clock.now();
            blur(amount, strength);
        }
    }

    private static void blur(double t, double strength) {
        if (t <= 0) {
            return;
        }

        double amount = t * t * (3 - 2 * t);

        Minecraft mc = Minecraft.getMinecraft();
        int width = mc.displayWidth;
        int height = mc.displayHeight;
        int w = Math.max(1, width / SMALLER);
        int h = Math.max(1, height / SMALLER);

        GlStateManager.disableDepth();
        GlStateManager.disableBlend();

        full.take(width, height);
        GlStateManager.viewport(0, 0, w, h);
        Picture.draw(1.0 / width, 1.0 / height, 1, 0);
        small.take(w, h);

        Gaussian.blur(small, w, h, strength * amount);

        GlStateManager.viewport(0, 0, width, height);
        full.bind();
        Picture.draw(0, 0, 1, amount * DARK);

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ZERO);
        small.bind();
        Picture.draw(1.0 / w, 1.0 / h, Math.min(1, amount * 7), amount * DARK);

        GlStateManager.disableBlend();
        GlStateManager.enableDepth();
    }
}
