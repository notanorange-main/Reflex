/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

import net.minecraft.util.ChatAllowedCharacters;
import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.motion.Animation;
import velour.base.motion.Clock;
import velour.base.svg.Svg;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

public class SearchBar {
    public static final int HEIGHT = 20;

    private static final Svg SEARCH = new Svg("search", false);
    private static final Svg CLOSE = new Svg("x", false);

    private final String hint;
    private String typed = "";
    private boolean typing = false;

    private final Spot spot = new Spot();
    private final Spot clearSpot = new Spot();
    private final Animation glow = Style.slide();

    public SearchBar(String hint) {
        this.hint = hint;
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        spot.set(x, y, width, HEIGHT);
        clearSpot.set(x + width - 18, y, 18, HEIGHT);
        glow.to(typing || spot.has(mouseX, mouseY) ? 1 : 0);

        Rects.rounded(x, y, width, HEIGHT, Style.ROUND,
                Fade.color(Colors.mix(Palette.BOX, Palette.BOX_HOVER, glow.get())));
        SEARCH.middle(x + 8.5, y + 9.5, 9, Fade.color(Palette.TEXT));

        boolean empty = typed.length() == 0;
        Words.draw(empty ? hint : typed, x + 18, y + 6, Fade.color(empty ? Palette.QUIET : Palette.TEXT));
        if (typing && Clock.now() % 1000 < 500) {
            Rects.fill(x + 17 + Words.width(typed), y + 5, 1, 10, Fade.color(Palette.TEXT));
        }
        if (!empty) {
            int color = clearSpot.has(mouseX, mouseY) ? Palette.TEXT : Palette.QUIET;
            CLOSE.middle(x + width - 10, y + 10, 10, Fade.color(color));
        }
    }

    public boolean click(int mouseX, int mouseY) {
        typing = spot.has(mouseX, mouseY);
        if (typing && typed.length() > 0 && clearSpot.has(mouseX, mouseY)) {
            typed = "";
        }
        return typing;
    }

    public boolean key(char letter, int code) {
        if (code == 14 && typed.length() > 0) {
            typed = typed.substring(0, typed.length() - 1);
            return true;
        }
        if (!ChatAllowedCharacters.isAllowedCharacter(letter) || typed.length() >= 24) {
            return false;
        }
        typed += letter;
        typing = true;
        return true;
    }

    public boolean clear() {
        boolean was = typing || typed.length() > 0;
        typed = "";
        typing = false;
        return was;
    }

    public boolean isEmpty() {
        return typed.length() == 0;
    }

    public boolean matches(String name) {
        return name.toLowerCase().indexOf(typed.toLowerCase()) >= 0;
    }
}
