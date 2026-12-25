/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.settings;

import reflex.client.feature.module.Setting;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Words;
import velour.v2.ui.Picker;

public class PickRow extends SettingRow {
    private final Setting setting;
    private final Picker picker;

    public PickRow(Setting setting) {
        this.setting = setting;
        // the numb is which one it starts on (0 is the 1st)
        picker = new Picker(setting.options, setting.index);
    }

    public double height() {
        return 34;
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        picker.set(setting.index);
        Words.draw(setting.name, x, y + 1.7, Fade.color(Palette.QUIET));
        picker.draw(x, y + 14, width);
    }

    public void click(int mouseX, int mouseY) {
        if (picker.click(mouseX, mouseY)) {
            setting.index = picker.get();
        }
    }
}
