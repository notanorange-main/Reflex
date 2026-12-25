/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.settings;

import reflex.client.feature.module.setting.SwitchSetting;
import velour.base.color.Colors;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Words;
import velour.v2.ui.Knob;

public class SwitchRow extends SettingRow {
    private final SwitchSetting setting;
    private final Knob knob = new Knob();

    public SwitchRow(SwitchSetting setting) {
        this.setting = setting;
        knob.set(setting.isOn());
    }

    public double height() {
        return 14;
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        spot.set(x - 8, y - 3, width + 16, 20);
        double t = knob.draw(x + width - Knob.WIDTH, y + 1, setting.isOn());
        Words.draw(setting.name, x, y + 3.7, Fade.color(Colors.mix(Palette.QUIET, Palette.TEXT, t)));
    }

    public void click(int mouseX, int mouseY) {
        if (spot.has(mouseX, mouseY)) {
            setting.next();
        }
    }
}
