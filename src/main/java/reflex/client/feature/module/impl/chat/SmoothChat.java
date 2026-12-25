/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.chat;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;
import reflex.client.util.EaseOut;
import velour.base.draw.Clip;

/**
 * New chat messages slide up, old slide out
 */
public class SmoothChat {
    // How long it takes in ms
    private static final float TIME = 600.0f;

    private static EaseOut ease;

    private static int lastTick;
    private static long lastTickAt;
    private static boolean fadingOut;

    // A message comes in
    public static void newMessage() {
        if (SmoothChatModule.on()) {
            ease = new EaseOut(TIME);
        }
    }

    public static void slide(boolean scrolled, float chatScale) {
        float percent = 1.0f;
        fadingOut = false;

        if (ease != null) {
            if (ease.isFinished() || !SmoothChatModule.on()) {
                ease = null;
            } else {
                percent = ease.get();
            }
        }

        float slideY = scrolled ? 0.0f : (9.0f - 9.0f * percent) * chatScale;
        GlStateManager.translate(0.0f, slideY, 0.0f);
    }

    // how long ago it was sent
    private static double age(int tick, int madeAt) {
        long now = Minecraft.getSystemTime();
        if (tick != lastTick) {
            lastTick = tick;
            lastTickAt = now;
        }

        //tick = 50ms i think
        return tick - madeAt + Math.min(1.0, (now - lastTickAt) / 50.0);
    }

    // how muchh is cut off
    public static float cut(int tick, int madeAt) {
        double age = age(tick, madeAt);
        if (age > 192.0 && age < 200.0) {
            fadingOut = true;
        }

        double done = Math.max(0.0, Math.min(1.0, (age - 194.0) / 6.0));
        return (float) (done * done * (3.0 - 2.0 * done));
    }

    //nothing abvoe the edge gets cut
    public static void startCut(float edge) {
        Clip.start(0, edge, 2000, 100 - edge);
    }

    public static void stopCut() {
        Clip.stop();
    }

    public static boolean moving() {
        return ease != null || fadingOut;
    }
}