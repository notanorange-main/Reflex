/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.motion.Animation;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;

public class Row {
    private final Spot spot = new Spot();
    private final Animation glow = Style.slide();

    public void draw(int x, int y, int width, int height, int mouseX, int mouseY, boolean lit) {
        spot.set(x, y, width, height);
        glow.to(lit || spot.has(mouseX, mouseY) ? 1 : 0);

        int color = Colors.mix(Palette.BOX, Palette.BOX_HOVER, glow.get());
        Rects.rounded(x, y, width, height, Style.ROUND, Fade.color(color));
    }

    public Spot spot() {
        return spot;
    }

    public double glow() {
        return glow.get();
    }
}
