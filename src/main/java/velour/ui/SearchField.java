/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.ui;

import net.minecraft.util.ChatAllowedCharacters;
import velour.color.Colors;
import velour.draw.Circles;
import velour.draw.Lines;
import velour.draw.Rects;
import velour.draw.Text;
import velour.motion.Animation;
import velour.motion.Clock;
import velour.theme.Fade;
import velour.theme.Palette;
import velour.theme.Style;

/**
 * search bar
 */
public class SearchField {
    public static final int HEIGHT = 18;

    private static final int SMALL = 66;
    private static final int BIG = 150;

    private String typed = "";
    private boolean open = false;

    private final Spot spot = new Spot();
    private final Spot clearSpot = new Spot();
    private final Animation stretch = Style.slide();
    private final Animation glow = Style.slide();

    public void draw(int right, int y, int mouseX, int mouseY) {
        stretch.to(open ? 1 : 0);
        double t = stretch.get();

        int width = (int) Math.round(SMALL + (BIG - SMALL) * t);
        int x = right - width;
        spot.set(x, y, width, HEIGHT);
        clearSpot.set(right - 18, y, 18, HEIGHT);
        glow.to(open || spot.has(mouseX, mouseY) ? 1 : 0);

        int color = Colors.mix(Palette.ROW, Palette.ROW_HOVER, glow.get());
        int bright = Colors.mix(Palette.QUIET, Palette.TEXT, glow.get());
        Rects.rounded(x, y, width, HEIGHT, Style.ROUND, Fade.color(color));

        double line = (width - 6) * t;
        Rects.fill(x + (width - line) / 2, y + HEIGHT - 1, line, 1, Fade.color(Palette.WINE));

        //magnifying glass
        Circles.ring(x + 9, y + 8, 3.8, 1.1, Fade.color(bright));
        Lines.draw(x + 12, y + 11, x + 14.4, y + 13.4, 1.1, Fade.color(bright));
        if (typed.length() == 0) {
            Text.draw("Search", x + 21, y + 5, Fade.color(open ? Colors.fade(Palette.QUIET, 0.6) : bright));
        } else {
            Text.draw(typed, x + 21, y + 5, Fade.color(Palette.TEXT));
        }

        if (open && Clock.now() % 1000 < 500) {
            Rects.fill(x + 20 + Text.width(typed), y + 4, 1, 10, Fade.color(Palette.TEXT));
        }
        if (open) {
            int cross = Fade.color(Colors.fade(clearSpot.has(mouseX, mouseY) ? Palette.TEXT : Palette.QUIET, t));
            Lines.draw(right - 13.4, y + 5.6, right - 6.6, y + 12.4, 1.1, cross);
            Lines.draw(right - 13.4, y + 12.4, right - 6.6, y + 5.6, 1.1, cross);
        }
    }

    public boolean click(int mouseX, int mouseY) {
        if (!spot.has(mouseX, mouseY)) {
            if (typed.length() == 0) {
                open = false;
            }
            return false;
        }

        if (open && clearSpot.has(mouseX, mouseY)) {
            close();
        } else {
            open = true;
        }
        return true;
    }

    public boolean key(char letter, int code) {
        if (code == 14 && typed.length() > 0) {
            typed = typed.substring(0, typed.length() - 1);
            return true;
        }

        if (!ChatAllowedCharacters.isAllowedCharacter(letter) || typed.length() >= 16) {
            return false;
        }
        typed += letter;
        open = true;
        return true;
    }

    public void close() {
        typed = "";
        open = false;
    }

    public boolean isOpen() {
        return open;
    }

    public boolean isEmpty() {
        return typed.length() == 0;
    }

    public boolean matches(String name) {
        return name.toLowerCase().indexOf(typed.toLowerCase()) >= 0;
    }
}
