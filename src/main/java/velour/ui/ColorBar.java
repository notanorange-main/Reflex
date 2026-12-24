/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.ui;

import velour.draw.Rects;
import velour.motion.Follow;
import velour.motion.Numbers;
import velour.theme.Fade;
import velour.theme.Palette;
import velour.theme.Style;

/**
 * the handle on a thin barr
 */
public class ColorBar {
    public static final int HEIGHT = 6;

    private boolean dragging = false;
    private boolean tapped = false;
    private int tapX;

    private final Spot spot = new Spot();
    private final Follow dot = Style.chase();

    public double draw(int x, int y, int width, int mouseX, double value, int color) {
        spot.set(x, y - 3, width, HEIGHT + 6);

        double now = value;
        if (dragging || tapped) {
            now = Numbers.clamp(spot.across(tapped ? tapX : mouseX, 3));
            tapped = false;
        }

        dot.to(now);
        double middle = x + 3 + (width - 6) * dot.get();
        Rects.rounded(middle - 3, y - 2, 6, HEIGHT + 4, 1.5, Fade.color(Palette.TEXT));
        Rects.rounded(middle - 1.5, y - 0.5, 3, HEIGHT + 1, 0.75, Fade.color(color));
        return now;
    }

    //moves the dot w/o gliding
    public void jump(double value) {
        dot.set(value);
    }

    public boolean click(int mouseX, int mouseY) {
        dragging = spot.has(mouseX, mouseY);
        tapped = dragging;
        tapX = mouseX;
        return dragging;
    }

    public void release() {
        dragging = false;
    }
}
