/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Words;

public class Choice {
    public static final int HEIGHT = 34;

    private final String name;
    private final Picker picker;

    public Choice(String name, String[] options, int picked) {
        this.name = name;
        picker = new Picker(options, picked);
    }

    public void draw(int x, int y, int width) {
        Words.draw(name, x, y + 2, Fade.color(Palette.QUIET));
        picker.draw(x, y + 14, width);
    }

    public boolean click(int mouseX, int mouseY) {
        return picker.click(mouseX, mouseY);
    }

    public int get() {
        return picker.get();
    }
}
