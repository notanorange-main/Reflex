/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

import net.minecraft.util.ChatAllowedCharacters;
import velour.base.draw.Rects;
import velour.base.motion.Clock;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Words;

public class TextBox {
    public static final int HEIGHT = 20;

    private final int longest;
    private String typed;
    private boolean typing = false;

    private String before = "";

    private boolean all = false;

    private final Row row = new Row();

    public TextBox(String text) {
        this(text, 32);
    }

    public TextBox(String text, int longest) {
        this.longest = longest;
        typed = text;
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        row.draw(x, y, width, HEIGHT, mouseX, mouseY, typing);

        String shown = typed;
        while (Words.width(shown) > width - 18) {
            shown = typing ? shown.substring(1) : shown.substring(0, shown.length() - 1);
        }

        int end = x + 8 + Words.width(shown);
        if (typing) {
            Rects.fill(x + 3, y + HEIGHT - 1, width - 6, 1, Fade.color(Palette.ON));
        }
        if (typing && all) {
            Rects.fill(x + 7, y + 5, end - x - 6, 10, Fade.color(Palette.MAIN_HOVER));
        } else if (typing && Clock.now() % 1000 < 500) {
            Rects.fill(end + 1, y + 5, 1, 10, Fade.color(Palette.TEXT));
        }
        Words.draw(shown, x + 8, y + 6.5, Fade.color(Palette.TEXT));
    }

    public boolean click(int mouseX, int mouseY) {
        boolean hit = row.spot().has(mouseX, mouseY);
        if (hit && typing) {
            all = false;
        } else if (hit) {
            start();
        } else {
            stop();
        }
        return hit;
    }

    public void start() {
        before = typed;
        typing = true;
        all = true;
    }

    public void stop() {
        if (typing && typed.trim().length() == 0) {
            typed = before;
        }
        typing = false;
    }

    public boolean key(char letter, int code) {
        if (!typing) {
            return false;
        }

        if (code == 1) {
            typed = before;
            typing = false;
        } else if (code == 28) {
            stop();
        } else if (code == 14) {
            typed = all || typed.length() == 0 ? "" : typed.substring(0, typed.length() - 1);
            all = false;
        } else if (ChatAllowedCharacters.isAllowedCharacter(letter) && (all || typed.length() < longest)) {
            typed = all ? "" + letter : typed + letter;
            all = false;
        }
        return true;
    }

    public void paste(String text) {
        String next = all ? "" : typed;
        if (text != null) {
            next += ChatAllowedCharacters.filterAllowedCharacters(text);
        }
        typed = next.substring(0, Math.min(longest, next.length()));
        all = false;
    }

    public boolean isTyping() {
        return typing;
    }

    public String get() {
        return typed;
    }

    public void set(String text) {
        typed = text;
        typing = false;
    }
}
