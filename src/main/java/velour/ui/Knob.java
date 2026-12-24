/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.ui;

import velour.color.Colors;
import velour.draw.Circles;
import velour.draw.Rects;
import velour.motion.Animation;
import velour.theme.Fade;
import velour.theme.Palette;
import velour.theme.Style;

/**
 * Little switch on a toggle
 */
public class Knob {
    public static final int WIDTH = 23;
    public static final int HEIGHT = 12;

    private final Animation slide = Style.slide();

    public void set(boolean on) {
        slide.set(on ? 1 : 0);
    }

    public double draw(int x, int y, boolean on) {
        slide.to(on ? 1 : 0);
        double t = slide.get();

        Rects.rounded(x, y, WIDTH, HEIGHT, HEIGHT / 2.0, Fade.color(Colors.mix(Palette.OFF, Palette.WINE, t)));
        Circles.fill(x + 6 + 11 * t, y + 6, 4, Fade.color(Palette.TEXT));
        return t;
    }
}
