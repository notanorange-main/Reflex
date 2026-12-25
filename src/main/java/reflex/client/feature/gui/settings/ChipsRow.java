/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.settings;

import reflex.client.feature.module.setting.ChipsSetting;
import velour.base.draw.Rects;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

public class ChipsRow extends SettingRow {
    private final ChipsSetting setting;

    public ChipsRow(ChipsSetting setting) {
        this.setting = setting;
    }

    public double height() {
        return 30;
    }

    private int index(int mouseX) {
        int i = (int) (spot.across(mouseX, 0) * setting.options.length);
        return Math.max(0, Math.min(setting.options.length - 1, i));
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        spot.set(x, y + 13, width, 16);
        Words.draw(setting.name, x, y + 1.7, Fade.color(Palette.QUIET));

        int count = setting.options.length;
        double each = (width - (count - 1) * 2) / (double) count;
        int hovered = spot.has(mouseX, mouseY) ? index(mouseX) : -1;
        for (int i = 0; i < count; i++) {
            double left = x + i * (each + 2);
            Rects.rounded(left, y + 13, each, 16, Style.ROUND,
                    Fade.color(i == hovered ? Palette.BOX_HOVER : Palette.BOX));
            Words.fit(setting.options[i], left + each / 2, y + 17.7, each - 4, Fade.color(Palette.TEXT));
        }
    }

    public void click(int mouseX, int mouseY) {
        if (spot.has(mouseX, mouseY)) {
            setting.add(index(mouseX));
        }
    }
}
