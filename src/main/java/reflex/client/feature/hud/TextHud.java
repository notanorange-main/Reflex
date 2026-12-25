/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.setting.ColorSetting;
import reflex.client.feature.module.setting.SwitchSetting;
import velour.base.draw.Rects;

public abstract class TextHud extends Module {
    protected final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF);
    protected final SwitchSetting shadow = new SwitchSetting("Shadow", true);
    protected final SwitchSetting background = new SwitchSetting("Background", false);
    private Background back;

    public TextHud(String name) {
        super(name);
    }

    protected void addLook() {
        addSetting(shadow);
        addSetting(background);
        back = new Background(this, 0xFF000000, 45);
        back.onlyWhen(background, 1);
    }

    protected abstract String[] lines();

    public void draw() {
        if (background.isOn() && !mini) {
            Rects.rounded(x - 2, y - 2, getWidth() + 4, getHeight() + 4, 3, back.get());
        }
        FontRenderer font = Minecraft.getMinecraft().fontRendererObj;
        String[] lines = lines();
        for (int i = 0; i < lines.length; i++) {
            font.drawString(lines[i], (float) x, (float) (y + i * 10), color.color(), shadow.isOn());
        }
    }

    public int getWidth() {
        int widest = 0;
        for (String line : lines()) {
            widest = Math.max(widest, Minecraft.getMinecraft().fontRendererObj.getStringWidth(line));
        }
        return widest;
    }

    public int getHeight() {
        return lines().length * 10 - 1;
    }
}
