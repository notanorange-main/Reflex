/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.custom;

import java.util.Calendar;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import reflex.client.feature.hud.TextHud;
import reflex.client.feature.hud.impl.coords.CoordsModule;
import reflex.client.feature.hud.impl.cps.Clicks;
import reflex.client.feature.module.setting.ChipsSetting;
import reflex.client.feature.module.setting.TextSetting;

public class CustomText extends TextHud {
    private final TextSetting text = new TextSetting("Text", "Hello");

    public CustomText(String name) {
        super(name);
        addSetting(text);
        addSetting(new ChipsSetting("Add", text, "fps", "cps", "xyz", "time"));
        addSetting(color);
        addLook();
    }

    protected String[] lines() {
        String shown = fill(text.text).trim();
        return new String[] { shown.isEmpty() ? "Text" : shown };
    }

    static String fill(String text) {
        if (text.indexOf('{') < 0) {
            return text;
        }
        Entity player = Minecraft.getMinecraft().thePlayer;
        return text.replace("{fps}", String.valueOf(Minecraft.getDebugFPS()))
                .replace("{cps}", String.valueOf(Clicks.left()))
                .replace("{x}", String.valueOf(CoordsModule.spot(player, 0)))
                .replace("{y}", String.valueOf(CoordsModule.spot(player, 1)))
                .replace("{z}", String.valueOf(CoordsModule.spot(player, 2)))
                .replace("{time}", time());
    }

    private static String time() {
        Calendar now = Calendar.getInstance();
        int hour = now.get(Calendar.HOUR_OF_DAY);
        int minute = now.get(Calendar.MINUTE);
        return (hour + 11) % 12 + 1 + (minute < 10 ? ":0" : ":") + minute + (hour < 12 ? " AM" : " PM");
    }
}
