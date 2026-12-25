/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

import velour.base.color.Colors;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Words;

public class Toggle {
    public static final int HEIGHT = 20;

    private final String name;
    private boolean on;

    private final Row row = new Row();
    private final Knob knob = new Knob();

    public Toggle(String name, boolean on) {
        this.name = name;
        this.on = on;
        knob.set(on);
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        row.draw(x, y, width, HEIGHT, mouseX, mouseY, false);
        double t = knob.draw(x + width - 30, y + 4, on);
        Words.draw(name, x + 8, y + 6.5, Fade.color(Colors.mix(Palette.QUIET, Palette.TEXT, t)));
    }

    public boolean click(int mouseX, int mouseY) {
        if (!row.spot().has(mouseX, mouseY)) {
            return false;
        }

        on = !on;
        return true;
    }

    public boolean isOn() {
        return on;
    }

    public void set(boolean value) {
        on = value;
    }
}
