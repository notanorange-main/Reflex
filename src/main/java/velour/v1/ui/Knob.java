/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.color.Colors;
import velour.base.draw.Circles;
import velour.base.draw.Rects;
import velour.base.motion.Animation;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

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
