/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.draw.Text;
import velour.base.draw.Transform;
import velour.base.motion.Animation;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

/**
 * button
 */
public class Button {
    public static final int HEIGHT = 20;

    private final String name;
    private final boolean main;

    private final Spot spot = new Spot();
    private final Animation glow = Style.slide();
    private final Animation press = Style.slide();

    public Button(String name, boolean main) {
        this.name = name;
        this.main = main;
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        spot.set(x, y, width, HEIGHT);
        glow.to(spot.has(mouseX, mouseY) ? 1 : 0);
        press.to(0);

        int normal = main ? Palette.WINE : Palette.PLAIN;
        int hovered = main ? Palette.WINE_HOVER : Palette.PLAIN_HOVER;
        double middle = x + width / 2.0;

        Transform.push();
        Transform.scale(middle, y + 10, 1 - 0.06 * press.get());
        Rects.rounded(x, y, width, HEIGHT, Style.ROUND, Fade.color(Colors.mix(normal, hovered, glow.get())));
        Text.centered(name, middle, y + 6, Fade.color(Palette.TEXT));
        Transform.pop();
    }

    public boolean click(int mouseX, int mouseY) {
        if (!spot.has(mouseX, mouseY)) {
            return false;
        }

        press.set(1);
        return true;
    }
}
