/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.draw.Text;
import velour.base.motion.Animation;
import velour.base.motion.Numbers;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

/**
 * pick one out of many
 */
public class Picker {
    public static final int HEIGHT = 20;

    private final String[] options;
    private int picked;
    private boolean plain = false;

    private final Spot spot = new Spot();
    private final Animation pill = Style.slide();

    public Picker(String[] options, int picked) {
        this.options = options;
        this.picked = picked;
        pill.set(picked);
    }

    public void draw(int x, int y, int width) {
        spot.set(x, y, width, HEIGHT);
        pill.to(picked);

        double p = pill.get();
        double each = (width - 4) / (double) options.length;

        Rects.rounded(x, y, width, HEIGHT, Style.ROUND, Fade.color(Palette.ROW));
        Rects.rounded(x + 2 + p * each, y + 2, each, HEIGHT - 4, Style.ROUND - 1,
                Fade.color(plain ? Palette.PLAIN_HOVER : Palette.WINE));

        for (int i = 0; i < options.length; i++) {
            double near = 1 - Numbers.clamp(Math.abs(p - i));
            int color = Colors.mix(Palette.QUIET, Palette.TEXT, near);
            Text.centered(options[i], x + 2 + (i + 0.5) * each, y + 6, Fade.color(color));
        }
    }

    public boolean click(int mouseX, int mouseY) {
        if (!spot.has(mouseX, mouseY)) {
            return false;
        }

        int index = (int) (spot.across(mouseX, 2) * options.length);
        picked = Math.max(0, Math.min(options.length - 1, index));
        return true;
    }

    public int get() {
        return picked;
    }

    public void set(int index) {
        picked = index;
    }

    //gray instead of red
    public void setPlain(boolean value) {
        plain = value;
    }
}
