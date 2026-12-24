/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.ui;

import velour.draw.Circles;
import velour.draw.Rects;
import velour.theme.Fade;
import velour.theme.Palette;

/**
 * line and dot on a slider
 */
public class Track {
    public static void draw(double x, double y, double width, double value, double glow) {
        Rects.rounded(x, y, width, 3, 1.5, Fade.color(Palette.OFF));
        Rects.rounded(x, y, width * value, 3, 1.5, Fade.color(Palette.WINE));
        Circles.fill(x + width * value, y + 1.5, 3.5 + glow, Fade.color(Palette.TEXT));
    }
}
