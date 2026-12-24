/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.pacing;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.minecraft.client.Minecraft;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.Setting;

/**
 * the mod for le frame pacing
 */
public class FramePacingModule extends Module {
    private static FramePacingModule instance;

    private final Setting cap = addSetting(new Setting("Steady FPS", "Auto", "30", "60", "OFF"));
    private final Setting chunks = addSetting(new Setting("Smooth chunks", "ON", "OFF"));

    public FramePacingModule() {
        super("Frame Pacing");
        instance = this;
    }

    public static boolean on() {
        return instance != null && instance.enabled;
    }

    // ca;;ed in Minecraft.updateDisplay() incase ur wondering
    public static int cap(int limit) {
        if (!on() || instance.cap.get().equals("OFF")) {
            return limit;
        }
        return Math.min(limit, fps());
    }

    // called in Minecraft.updateDisplay()
    public static void frame() {
        Minecraft mc = Minecraft.getMinecraft();
        FramePacing.frame(EagRuntime.nanoTime(), on() && mc.theWorld != null && mc.inGameHasFocus);
    }

    public static boolean chunksCanWait() {
        return on() && instance.chunks.get().equals("ON") && FramePacing.chunksCanWait(EagRuntime.nanoTime(), fps());
    }

    private static int fps() {
        if (instance.cap.get().equals("30")) {
            return 30;
        }
        return instance.cap.get().equals("60") ? 60 : FramePacing.fps();
    }
}