/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.draw.Text;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;

/**
 * picker + name 4 it
 */
public class Choice {
    public static final int HEIGHT = 34;

    private final String name;
    private final Picker picker;

    public Choice(String name, String[] options, int picked) {
        this.name = name;
        picker = new Picker(options, picked);
    }

    public void draw(int x, int y, int width) {
        Text.draw(name, x, y + 2, Fade.color(Palette.QUIET));
        picker.draw(x, y + 14, width);
    }

    public boolean click(int mouseX, int mouseY) {
        return picker.click(mouseX, mouseY);
    }

    public int get() {
        return picker.get();
    }
}