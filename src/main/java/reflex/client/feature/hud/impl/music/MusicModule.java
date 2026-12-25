/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.music;

import net.lax1dude.eaglercraft.v1_8.internal.PlatformMusic;
import net.minecraft.client.Minecraft;
import reflex.client.feature.hud.Background;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.setting.SliderSetting;

/**
 * plays ur own songs while u play
 */
public class MusicModule extends Module {
    private final SliderSetting volume = new SliderSetting("Volume", 50, 0, 100, "%");

    private final Background back;

    public final MusicCard card = new MusicCard();

    public MusicModule() {
        super("Music");
        addSetting(volume);
        back = new Background(this, 0xFFFFFFFF, 14);
        x = 4;
        y = 16;
        PlatformMusic.load();
    }

    public void draw() {
        if (mini) {
            MusicCard.small(x, y);
            return;
        }
        if (!(Minecraft.getMinecraft().currentScreen instanceof MusicScreen)) {
            draw(-1, -1);
        }
    }

    public void draw(int mouseX, int mouseY) {
        if (!PlatformMusic.supported()) {
            return;
        }

        PlatformMusic.volume(volume.value / 100.0);
        card.draw(x, y, back.get(), mouseX, mouseY);
    }

    public void toggle() {
        super.toggle();
        if (!enabled) {
            PlatformMusic.pause(true);
        }
    }

    public int getWidth() {
        return mini ? 64 : PlatformMusic.supported() ? MusicCard.WIDTH : 0;
    }

    public int getHeight() {
        return mini ? 34 : PlatformMusic.supported() ? MusicCard.HEIGHT : 0;
    }
}
