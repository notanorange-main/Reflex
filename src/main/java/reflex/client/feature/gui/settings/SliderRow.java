/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.settings;

import reflex.client.feature.module.setting.SliderSetting;
import velour.base.motion.Follow;
import velour.base.motion.Numbers;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;
import velour.v2.ui.Track;

public class SliderRow extends SettingRow {
    private final SliderSetting setting;
    private final Follow fill = Style.chase();
    private boolean dragging;

    public SliderRow(SliderSetting setting) {
        this.setting = setting;
        fill.set(part());
    }

    private double part() {
        return (setting.value - setting.min) / (double) (setting.max - setting.min);
    }

    public double height() {
        return 24;
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        spot.set(x, y + 12, width, 12);
        if (dragging) {
            slide(mouseX);
        }
        fill.to(part());

        Words.draw(setting.name, x, y + 3.7, Fade.color(Palette.QUIET));
        Words.right(setting.value + setting.end, x + width, y + 3.7, Fade.color(Palette.TEXT));
        Track.draw(x, y + 17, width, fill.get(), 0);
    }

    private void slide(int mouseX) {
        double across = Numbers.clamp(spot.across(mouseX, 0));
        setting.value = (int) Math.round(setting.min + across * (setting.max - setting.min));
    }

    public boolean grab(int mouseX, int mouseY) {
        dragging = spot.has(mouseX, mouseY);
        if (dragging) {
            slide(mouseX);
        }
        return dragging;
    }

    public void release() {
        dragging = false;
    }

    public void click(int mouseX, int mouseY) {
    }
}
