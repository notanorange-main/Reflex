/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.ui;

import velour.color.Colors;
import velour.draw.Text;
import velour.motion.Animation;
import velour.svg.Svg;
import velour.theme.Fade;
import velour.theme.Palette;
import velour.theme.Style;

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