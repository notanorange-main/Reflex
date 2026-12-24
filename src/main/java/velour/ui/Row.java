/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.ui;

import velour.color.Colors;
import velour.draw.Rects;
import velour.motion.Animation;
import velour.theme.Fade;
import velour.theme.Palette;
import velour.theme.Style;

/**
 * The rounded bar behind things, lights up when your mouse is on it
 */
public class Row {
    private final Spot spot = new Spot();
    private final Animation glow = Style.slide();

    // lit keeps it glowing even if the mouse left
    public void draw(int x, int y, int width, int height, int mouseX, int mouseY, boolean lit) {
        spot.set(x, y, width, height);
        glow.to(lit || spot.has(mouseX, mouseY) ? 1 : 0);

        int color = Colors.mix(Palette.ROW, Palette.ROW_HOVER, glow.get());
        Rects.rounded(x, y, width, height, Style.ROUND, Fade.color(color));
    }

    public Spot spot() {
        return spot;
    }

    public double glow() {
        return glow.get();
    }
}
