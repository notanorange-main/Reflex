/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.keystrokes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import reflex.client.feature.hud.Background;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.setting.ColorSetting;
import reflex.client.feature.module.setting.SwitchSetting;
import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.motion.Animation;
import velour.v2.theme.Style;

public class KeystrokesModule extends Module {
    private static final int KEY = 20;

    private final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF);
    private final SwitchSetting mouse = new SwitchSetting("Mouse buttons", true);
    private final SwitchSetting space = new SwitchSetting("Space bar", true);
    private final SwitchSetting shadow = new SwitchSetting("Shadow", true);
    private final ColorSetting pressed = new ColorSetting("Pressed color", 0xFFFFFFFF);
    private final Background back;
    private final Animation[] light = new Animation[7];

    public KeystrokesModule() {
        super("Keystrokes");
        addSetting(color);
        addSetting(mouse);
        addSetting(space);
        addSetting(shadow);
        back = new Background(this, 0xFFFFFFFF, 14);
        addSetting(pressed);
        for (int i = 0; i < light.length; i++) {
            light[i] = Style.slide();
        }
        x = 4;
        y = 66;
    }

    public void draw() {
        GameSettings keys = Minecraft.getMinecraft().gameSettings;
        key(0, keys.keyBindForward, null, 22, 0, KEY, KEY);
        key(1, keys.keyBindLeft, null, 0, 22, KEY, KEY);
        key(2, keys.keyBindBack, null, 22, 22, KEY, KEY);
        key(3, keys.keyBindRight, null, 44, 22, KEY, KEY);
        if (mini) {
            return;
        }

        int down = 44;
        if (mouse.isOn()) {
            key(4, keys.keyBindAttack, "LMB", 0, down, 31, KEY);
            key(5, keys.keyBindUseItem, "RMB", 33, down, 31, KEY);
            down += 22;
        }
        if (space.isOn()) {
            key(6, keys.keyBindJump, "", 0, down, 64, 12);
            Rects.rounded(x + 24, y + down + 5.25, 16, 1.5, 0.75, color.color());
        }
    }

    private void key(int index, KeyBinding bind, String label, int left, int top, int width, int height) {
        light[index].to(bind.isKeyDown() ? 1 : 0);
        Rects.rounded(x + left, y + top, width, height, Style.ROUND,
                Colors.mix(back.get(), Colors.fade(pressed.color(), 0.64), light[index].get()));

        FontRenderer font = Minecraft.getMinecraft().fontRendererObj;
        String text = label == null ? GameSettings.getKeyDisplayString(bind.getKeyCode()) : label;
        float middle = x + left + (width - font.getStringWidth(text)) / 2 + (text.length() == 1 ? 1 : 0);
        font.drawString(text, middle, (float) (y + top + (height - 7) / 2), color.color(), shadow.isOn());
    }

    public int getWidth() {
        return 64;
    }

    public int getHeight() {
        return 42 + (mouse.isOn() && !mini ? 22 : 0) + (space.isOn() && !mini ? 14 : 0);
    }
}
