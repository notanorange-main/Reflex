/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.chat;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import reflex.client.util.EaseOut;

/**
 * New chat messages slide up, old slide out
 */
public class SmoothChat {
    // How long it takes in ms
    private static final float TIME = 600.0f;

    private static final int MODELVIEW = 5888;
    private static final int PROJECTION = 5889;

    private static EaseOut ease;
    private static float slideY;
    private static float scale = 1.0f;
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

        scale = chatScale;
        slideY = scrolled ? 0.0f : (9.0f - 9.0f * percent) * chatScale;
        GlStateManager.translate(0.0f, slideY, 0.0f);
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

        if (!chatOpen && age > 192.0 && age < 200.0) {
            fadingOut = true;
        }
        return age;
    }

    // how muchh is cut off
    public static float cut(double age, int updatedCounter) {
        double done = Math.max(0.0, Math.min(1.0, (age - 194.0) / 6.0));
        return (float) (done * done * (3.0 - 2.0 * done));
    }

    //nothing abvoe the edge gets cut
    public static void startCut(float edge) {
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution res = mc.scaledResolution;

        double screenY = res.getScaledHeight() - 28 + slideY + edge * scale;
        int pixels = (int) Math.round(screenY * res.getScaleFactor());
        screenY = (double) pixels / res.getScaleFactor();

        GlStateManager.viewport(0, 0, mc.displayWidth, Math.max(0, mc.displayHeight - pixels));
        GlStateManager.matrixMode(PROJECTION);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0, res.getScaledWidth_double(), res.getScaledHeight_double(), screenY, 1000.0, 3000.0);
        GlStateManager.matrixMode(MODELVIEW);
    }

    public static void stopCut() {
        Minecraft mc = Minecraft.getMinecraft();

        GlStateManager.matrixMode(PROJECTION);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(MODELVIEW);
        GlStateManager.viewport(0, 0, mc.displayWidth, mc.displayHeight);
    }

    public static boolean moving() {
        return ease != null || fadingOut;
    }
}