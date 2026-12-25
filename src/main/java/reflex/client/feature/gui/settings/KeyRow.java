/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.settings;

import reflex.client.feature.module.setting.KeySetting;
import velour.base.draw.Rects;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

public class KeyRow extends SettingRow {
    private final KeySetting setting;
    private boolean waiting;

    public KeyRow(KeySetting setting) {
        this.setting = setting;
    }

    public double height() {
        return 16;
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        String shown = waiting ? "Press a key" : setting.label();
        int wide = Math.max(28, Words.width(shown) + 12);
        spot.set(x + width - wide, y, wide, 16);
        Words.draw(setting.name, x, y + 4.7, Fade.color(Palette.QUIET));
        Rects.rounded(x + width - wide, y, wide, 16, Style.ROUND,
                Fade.color(waiting || spot.has(mouseX, mouseY) ? Palette.BOX_HOVER : Palette.BOX));
        Words.centered(shown, x + width - wide / 2.0, y + 4.7, Fade.color(Palette.TEXT));
    }

    public void click(int mouseX, int mouseY) {
        waiting = !waiting && spot.has(mouseX, mouseY);
    }

    public boolean key(char letter, int code) {
        if (!waiting) {
            return false;
        }
        setting.key = code == 1 ? 0 : code;
        waiting = false;
        return true;
    }

    public void stop() {
        waiting = false;
    }
}
