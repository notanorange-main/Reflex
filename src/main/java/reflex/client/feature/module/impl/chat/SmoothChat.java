/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.chat;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import reflex.client.util.EaseOut;

/**
 * New chat messages slide up and fade in
 */
public class SmoothChat {
    // How long it takes in ms
    private static final float TIME = 500.0f;

    private static EaseOut ease;
    private static float percent = 1.0f;
    private static int newLines;

    // a new msg comes in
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

        if (ease != null) {
            if (ease.isFinished() || !SmoothChatModule.on()) {
                ease = null;
            } else {
                percent = ease.get();
            }
        }

        // dont move it if they scrolled up to read
        if (!scrolled) {
            GlStateManager.translate(0.0f, (9.0f - 9.0f * percent) * chatScale, 0.0f);
        }
    }

    // fades in only the new lines
    public static int fade(int alpha, int line) {
        if (percent >= 1.0f || line > newLines) {
            return alpha;
        }

        return Math.max(4, (int) (alpha * percent));
    }

    public static boolean moving() {
        return ease != null;
    }
}