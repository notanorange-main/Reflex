/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.chat;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;
import reflex.client.util.EaseOut;

/**
 * New chat messages slide up and fade in old ones slide out too
 */
public class SmoothChat {
    // How long it takes in ms
    private static final float TIME = 600.0f;

    private static EaseOut ease;
    private static float percent = 1.0f;
    private static int newLines;

    private static int lastTick;
    private static long lastTickAt;
    private static boolean fadingOut;

    // A message comes in
    public static void newMessage() {
        if (SmoothChatModule.on()) {
            ease = new EaseOut(TIME);
        }
    }

    public static void setNewLines(int lines) {
        newLines = lines;
    }

    public static void slide(boolean scrolled, float chatScale) {
        percent = 1.0f;
        fadingOut = false;

        if (ease != null) {
            if (ease.isFinished() || !SmoothChatModule.on()) {
                ease = null;
            } else {
                percent = ease.get();
            }
        }

        if (!scrolled) {
            GlStateManager.translate(0.0f, (9.0f - 9.0f * percent) * chatScale, 0.0f);
        }
    }

    //Only fades in new lines
    public static int fade(int alpha, int line) {
        if (percent >= 1.0f || line > newLines) {
            return alpha;
        }

        return Math.max(4, (int) (alpha * percent));
    }

    public static double oldness(int tick, int madeAt, boolean chatOpen) {
        int ticks = tick - madeAt;

        if (!SmoothChatModule.on()) {
            return ticks;
        }

        long now = Minecraft.getSystemTime();
        if (tick != lastTick) {
            lastTick = tick;
            lastTickAt = now;
        }

        //tick = 50ms i think
        double age = ticks + Math.min(1.0, (now - lastTickAt) / 50.0);

        if (!chatOpen && age > 180.0 && age < 200.0) {
            fadingOut = true;
        }
        return age;
    }

    public static boolean moving() {
        return ease != null || fadingOut;
    }
}