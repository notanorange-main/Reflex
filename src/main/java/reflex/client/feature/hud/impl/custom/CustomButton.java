/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.custom;

import net.minecraft.client.Minecraft;
import reflex.client.feature.hud.Background;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.setting.ColorSetting;
import reflex.client.feature.module.setting.KeySetting;
import reflex.client.feature.module.setting.TextSetting;
import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.motion.Animation;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

public class CustomButton extends Module {
    private final TextSetting label = new TextSetting("Label", "Hub");
    private final TextSetting says = new TextSetting("Says", "/hub");
    private final KeySetting key = new KeySetting("Key", 0);
    private final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF);
    private final Background back;
    private final Animation flash = Style.slide();

    public CustomButton(String name) {
        super(name);
        addSetting(label);
        addSetting(says);
        addSetting(key);
        addSetting(color);
        back = new Background(this, 0xFFFFFFFF, 14);
    }

    public void draw() {
        flash.to(0);
        Rects.rounded(x, y, getWidth(), getHeight(), Style.ROUND,
                Colors.mix(back.get(), 0x80FFFFFF, flash.get()));
        Words.centered(CustomText.fill(label.text), x + getWidth() / 2.0, y + 5.7, color.color());
    }

    public boolean has(int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + wide() && mouseY >= y && mouseY < y + tall();
    }

    public int key() {
        return key.key;
    }

    public void press() {
        flash.set(1);
        Minecraft mc = Minecraft.getMinecraft();
        String text = says.text.trim();
        if (!text.isEmpty() && mc.thePlayer != null) {
            mc.thePlayer.sendChatMessage(text);
        }
    }

    public int getWidth() {
        return Math.max(44, Words.width(CustomText.fill(label.text)) + 18);
    }

    public int getHeight() {
        return 18;
    }
}
