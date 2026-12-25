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

public class Segments {
    public static final int HEIGHT = 17;
    private static final int GAP = 4;

    private final String[] names;
    private int picked = 0;

    private final Spot spot = new Spot();
    private final Animation box = Style.slide();

    public Segments(String... names) {
        this.names = names;
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        spot.set(x, y, width, HEIGHT);
        box.to(picked);
        double at = box.get();
        double each = (width - (names.length - 1) * GAP) / (double) names.length;
        int hovered = spot.has(mouseX, mouseY) ? index(mouseX) : -1;

        for (int i = 0; i < names.length; i++) {
            Rects.rounded(x + i * (each + GAP), y, each, HEIGHT, Style.ROUND,
                    Fade.color(i == hovered ? Palette.BOX_HOVER : Palette.BOX));
        }
        Rects.rounded(x + at * (each + GAP), y, each, HEIGHT, Style.ROUND, Fade.color(0x3DFFFFFF));
        for (int i = 0; i < names.length; i++) {
            double near = 1 - Numbers.clamp(Math.abs(at - i));
            Words.centered(names[i], x + i * (each + GAP) + each / 2, y + 5.2,
                    Fade.color(Colors.mix(Palette.QUIET, Palette.TEXT, near)));
        }
    }

    private int index(int mouseX) {
        int i = (int) (spot.across(mouseX, 0) * names.length);
        return Math.max(0, Math.min(names.length - 1, i));
    }

    public boolean click(int mouseX, int mouseY) {
        if (!spot.has(mouseX, mouseY)) {
            return false;
        }
        picked = index(mouseX);
        return true;
    }

    public String name() {
        return names[picked];
    }

    public void set(String name) {
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(name)) {
                picked = i;
            }
        }
    }
}
