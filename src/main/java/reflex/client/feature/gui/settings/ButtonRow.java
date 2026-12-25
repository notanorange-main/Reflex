/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.settings;

import reflex.client.feature.module.setting.ButtonSetting;
import velour.base.draw.Rects;
import velour.base.motion.Clock;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

public class ButtonRow extends SettingRow {
    private final ButtonSetting setting;
    private double asked = -9999;

    public ButtonRow(ButtonSetting setting) {
        this.setting = setting;
    }

    private boolean asking() {
        return Clock.now() - asked < 2000;
    }

    public double height() {
        return 18;
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        spot.set(x, y, width, 18);
        Rects.rounded(x, y, width, 18, Style.ROUND,
                Fade.color(asking() || spot.has(mouseX, mouseY) ? Palette.BOX_HOVER : Palette.BOX));
        Words.centered(asking() ? setting.sure : setting.name, x + width / 2.0, y + 5.7, Fade.color(Palette.TEXT));
    }

    public void click(int mouseX, int mouseY) {
        if (!spot.has(mouseX, mouseY)) {
            return;
        }
        if (asking()) {
            setting.press();
        } else {
            asked = Clock.now();
        }
    }
}
