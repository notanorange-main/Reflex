/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.color.Colors;
import velour.base.draw.Text;
import velour.base.motion.Animation;
import velour.base.svg.Svg;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

/**
 * icon + a word
 */
public class SideButton {
    public static final int HEIGHT = 18;

    private final Svg icon;
    private final String name;
    private final Spot spot = new Spot();
    private final Animation glow = Style.slide();

    public SideButton(Svg icon, String name) {
        this.icon = icon;
        this.name = name;
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY, boolean lit) {
        spot.set(x, y, width, HEIGHT);
        glow.to(lit || spot.has(mouseX, mouseY) ? 1 : 0);

        int color = Fade.color(Colors.mix(Palette.QUIET, Palette.TEXT, glow.get()));
        icon.draw(x + 4, y + 4, 10, color);
        Text.draw(name, x + 20, y + 5, color);
    }

    public boolean click(int mouseX, int mouseY) {
        return spot.has(mouseX, mouseY);
    }
}