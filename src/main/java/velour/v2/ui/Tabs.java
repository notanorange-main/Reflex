/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.motion.Animation;
import velour.base.motion.Numbers;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

public class Tabs {
    public static final int EACH = 19;
    private static final int TALL = 17;

    private final String[] names;
    private int picked = 0;

    private final Spot spot = new Spot();
    private final Animation box = Style.slide();
    private final Animation show = Style.slide();

    public Tabs(String[] names) {
        this.names = names;
        show.set(1);
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY, boolean lit) {
        spot.set(x, y, width, names.length * EACH);
        box.to(picked);
        show.to(lit ? 1 : 0);
        double at = box.get();
        int hovered = spot.has(mouseX, mouseY) ? (mouseY - y) / EACH : -1;

        Rects.rounded(x, y + at * EACH, width, TALL, Style.ROUND, Colors.fade(Fade.color(0x3DFFFFFF), show.get()));
        for (int i = 0; i < names.length; i++) {
            if (i == hovered && i != picked) {
                Rects.rounded(x, y + i * EACH, width, TALL, Style.ROUND, Fade.color(Palette.BOX));
            }
            double near = i == hovered ? 1 : (1 - Numbers.clamp(Math.abs(at - i))) * show.get();
            int color = Colors.mix(Palette.QUIET, Palette.TEXT, near);
            Words.draw(names[i], x + 7, y + i * EACH + 5.2, Fade.color(color));
        }
    }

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
