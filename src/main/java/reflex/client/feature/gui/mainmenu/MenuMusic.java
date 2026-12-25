/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.mainmenu;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.EaglerInputStream;
import net.lax1dude.eaglercraft.v1_8.internal.EnumPlatformType;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformAudio;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSound;
import net.minecraft.util.ResourceLocation;

public class MenuMusic extends PositionedSound {
    private static final String FILE = "sounds/music/menu/snowfall.ogg";

    public MenuMusic() {
        super(new ResourceLocation("minecraft:music.menu"));
        repeat = true;
        attenuationType = ISound.AttenuationType.NONE;
    }

    public static void load() {
        if (!PlatformAudio.available()) {
            return;
        }
        if (EagRuntime.getPlatformType() == EnumPlatformType.DESKTOP) {
            PlatformAudio.loadAudioData("/assets/minecraft/" + FILE, true);
            return;
        }
        PlatformAudio.loadAudioDataNew("minecraft:" + FILE, true, name -> {
            try {
                return EaglerInputStream.inputStreamToBytesQuiet(Minecraft.getMinecraft().getResourceManager()
                        .getResource(new ResourceLocation(name)).getInputStream());
            } catch (Exception e) {
                return null;
            }
        });
    }
}
