/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.ui;

import velour.color.Colors;
import velour.draw.Rects;
import velour.draw.Text;
import velour.motion.Animation;
import velour.theme.Fade;
import velour.theme.Palette;
import velour.theme.Style;

/**
 * a mod i nthe lsit
 */
public class ModRow {
    public static final int HEIGHT = 18;

    private final String name;
    private boolean on;

    private final Spot spot = new Spot();
    private final Spot switchSpot = new Spot();
    private final Animation glow = Style.slide();
    private final Knob knob = new Knob();

    public ModRow(String name, boolean on) {
        this.name = name;
        this.on = on;
        knob.set(on);
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        spot.set(x, y, width, HEIGHT);
        switchSpot.set(x + width - 32, y, 32, HEIGHT);
        glow.to(spot.has(mouseX, mouseY) ? 1 : 0);

        Rects.rounded(x, y, width, HEIGHT, Style.ROUND, Fade.color(Colors.fade(Palette.ROW, glow.get())));
        double t = knob.draw(x + width - 27, y + 3, on);
        Text.draw(name, x + 7, y + 5, Fade.color(Colors.mix(Palette.QUIET, Palette.TEXT, t)));
    }

    public boolean clickSwitch(int mouseX, int mouseY) {
        if (!switchSpot.has(mouseX, mouseY)) {
            return false;
        }

        on = !on;
        return true;
    }

    public boolean click(int mouseX, int mouseY) {
        return spot.has(mouseX, mouseY);
    }

    public String name() {
        return name;
    }

    public boolean isOn() {
        return on;
    }
}