/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.settings;

import reflex.client.feature.module.setting.TextSetting;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Words;
import velour.v2.ui.TextBox;

public class TextRow extends SettingRow {
    private static final int LONGEST = 100;

    private final TextSetting setting;
    private final TextBox box;

    public TextRow(TextSetting setting) {
        this.setting = setting;
        box = new TextBox(setting.text, LONGEST);
    }

    public double height() {
        return 33;
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        if (box.isTyping()) {
            setting.text = box.get();
        } else if (!box.get().equals(setting.text)) {
            box.set(setting.text);
        }
        Words.draw(setting.name, x, y + 1.7, Fade.color(Palette.QUIET));
        box.draw(x, y + 13, width, mouseX, mouseY);
    }

    public void click(int mouseX, int mouseY) {
        box.click(mouseX, mouseY);
        setting.text = box.get();
    }

    public boolean key(char letter, int code) {
        if (!box.key(letter, code)) {
            return false;
        }
        setting.text = box.get();
        return true;
    }

    public void stop() {
        box.stop();
        setting.text = box.get();
    }
}
