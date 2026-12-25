/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.clickgui;

import reflex.client.feature.module.Module;
import reflex.client.feature.module.Setting;
import velour.v1.theme.Fade;
import velour.v1.ui.Choice;
import velour.v1.ui.ModRow;

/**
 * 1 module in the clickgui, its row + all its settings
 */
public class ModEntry {
    private static final int EACH = Choice.HEIGHT + 6;

    public final Module module;
    public final ModRow row;
    private final Choice[] choices;

    public ModEntry(Module module) {
        this.module = module;
        row = new ModRow(module.icon, module.name, module.enabled);
        row.setStarred(module.starred);

        choices = new Choice[module.settings.size()];
        for (int i = 0; i < choices.length; i++) {
            Setting setting = module.settings.get(i);
            // the numb is which one it starts on (0 is the 1st)
            choices[i] = new Choice(setting.name, setting.options, setting.index);
        }
        row.setTall(choices.length == 0 ? 0 : choices.length * EACH + 2);
    }

    // they fade in while the row gets taller
    public void drawSettings(int x, int y, int width) {
        double t = row.unfolded();
        if (t <= 0) {
            return;
        }

        double before = Fade.get();
        Fade.set(before * t * t);
        for (int i = 0; i < choices.length; i++) {
            choices[i].draw(x, y + i * EACH, width);
        }
        Fade.set(before);
    }

    //true if it used the click
    public boolean click(int mouseX, int mouseY) {
        if (row.click(mouseX, mouseY)) {
            // row.isOn() is if its on now
            if (row.isOn() != module.enabled) {
                module.toggle();
            }
            module.starred = row.isStarred();
            return true;
        }

        if (row.isOpen()) {
            for (int i = 0; i < choices.length; i++) {
                if (choices[i].click(mouseX, mouseY)) {
                    // choices[i].get() is which one u picked, 0 is the 1st
                    module.settings.get(i).index = choices[i].get();
                    return true;
                }
            }
        }
        return false;
    }
}
