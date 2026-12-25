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
 * list on the side; box slides to the one u pick
 */
public class Tabs {
    public static final int EACH = 20;

    private final String[] names;
    private int picked = 0;

    private final Spot spot = new Spot();
    private final Animation box = Style.slide();

    public Tabs(String[] names) {
        this.names = names;
    }

    public void draw(int x, int y, int width) {
        spot.set(x, y, width, names.length * EACH);
        box.to(picked);
        double at = box.get();

        Rects.rounded(x, y + at * EACH, width, EACH - 2, Style.ROUND, Fade.color(Palette.ROW_HOVER));
        for (int i = 0; i < names.length; i++) {
            double near = 1 - Numbers.clamp(Math.abs(at - i));
            int color = Colors.mix(Palette.QUIET, Palette.TEXT, near);
            Text.draw(names[i], x + 7, y + i * EACH + 5, Fade.color(color));
        }
    }

    //true if u picked one
    public boolean click(int mouseX, int mouseY) {
        if (!spot.has(mouseX, mouseY)) {
            return false;
        }

        picked = (int) (spot.down(mouseY, 0) * names.length);
        return true;
    }

    public int get() {
        return picked;
    }

    public String name() {
        return names[picked];
    }
}
