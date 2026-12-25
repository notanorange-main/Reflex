/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.color.Colors;
import velour.base.draw.Text;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;

/**
 *  on and off switch
 */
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
        Text.draw(name, x + 8, y + 6, Fade.color(Colors.mix(Palette.QUIET, Palette.TEXT, t)));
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
