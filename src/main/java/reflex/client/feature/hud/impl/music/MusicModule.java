/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.music;

import net.lax1dude.eaglercraft.v1_8.internal.PlatformMusic;
import net.minecraft.client.Minecraft;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.Setting;

/**
 * plays ur own songs while u play
 */
public class MusicModule extends Module {
    private final Setting volume = addSetting(new Setting("Volume", "50%", "75%", "100%", "10%", "25%"));

    public final MusicCard card = new MusicCard();

    public MusicModule() {
        super("Music");
        x = 4;
        y = 16;
        PlatformMusic.load();
    }

    public void draw() {
        if (!(Minecraft.getMinecraft().currentScreen instanceof MusicScreen)) {
            draw(-1, -1);
        }
    }

    public void draw(int mouseX, int mouseY) {
        if (!PlatformMusic.supported()) {
            return;
        }

        String loud = volume.get();
        PlatformMusic.volume(Integer.parseInt(loud.substring(0, loud.length() - 1)) / 100.0);
        card.draw(x, y, mouseX, mouseY);
    }

    public void toggle() {
        super.toggle();
        if (!enabled) {
            PlatformMusic.pause(true);
        }
    }

    public int getWidth() {
        return PlatformMusic.supported() ? MusicCard.WIDTH : 0;
    }

    public int getHeight() {
        return PlatformMusic.supported() ? MusicCard.HEIGHT : 0;
    }
}
