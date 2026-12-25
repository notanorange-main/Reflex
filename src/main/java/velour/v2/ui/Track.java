/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

import velour.base.draw.Circles;
import velour.base.draw.Rects;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;

public class Track {
    public static void draw(double x, double y, double width, double value, double glow) {
        Rects.rounded(x, y, width, 3, 1.5, Fade.color(Palette.BOX_HOVER));
        Rects.rounded(x, y, width * value, 3, 1.5, Fade.color(Palette.ON));
        Circles.fill(x + width * value, y + 1.5, 3.5 + glow, Fade.color(0xFFFFFFFF));
    }
}
