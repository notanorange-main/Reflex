/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

import net.minecraft.client.gui.GuiScreen;
import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.motion.Clock;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Words;

public class HexField {
    public static final int HEIGHT = 18;

    private String typed = "";
    private boolean typing = false;

    private boolean all = false;

    private final Row row = new Row();

    public void draw(int x, int y, int width, int mouseX, int mouseY, int color, double opacity) {
        row.draw(x, y, width, HEIGHT, mouseX, mouseY, typing);

        if (!typing) {
            typed = Colors.hex(color).substring(1) + Colors.hex(color >>> 24).substring(5);
        }

        String text = "#" + typed.toUpperCase();
        int end = x + 32 + Words.width(text);

        if (typing && all) {
            Rects.fill(x + 31, y + 4, end - x - 31, 10, Fade.color(Palette.MAIN));
        } else if (typing && Clock.now() % 1000 < 500) {
            Rects.fill(end, y + 4, 1, 10, Fade.color(Palette.TEXT));
        }

        Words.draw("HEX", x + 8, y + 5, Fade.color(Palette.QUIET));
        Words.draw(text, x + 32, y + 5, Fade.color(Palette.TEXT));
        Words.right((int) Math.round(opacity * 100) + "%", x + width - 7, y + 5, Fade.color(Palette.QUIET));
    }

    public boolean click(int mouseX, int mouseY) {
        typing = row.spot().has(mouseX, mouseY);
        all = typing;
        return typing;
    }

    public void stop() {
        typing = false;
    }

    public boolean isTyping() {
        return typing;
    }

    public boolean key(char letter, int code) {
        if (GuiScreen.isKeyComboCtrlC(code)) {
            GuiScreen.setClipboardString("#" + typed.toUpperCase());
            return false;
        }

        if (GuiScreen.isKeyComboCtrlV(code)) {
            String pasted = GuiScreen.getClipboardString();
            typed = "";
            all = false;
            for (int i = 0; i < pasted.length(); i++) {
                add(pasted.charAt(i));
            }
            return full();
        }

        if (code == 1 || code == 28) {
            typing = false;
            return false;
        }

        if (code == 14) {
            typed = all || typed.length() == 0 ? "" : typed.substring(0, typed.length() - 1);
            all = false;
            return full();
        }

        if (Colors.digit(letter) < 0) {
            return false;
        }
        if (all) {
            typed = "";
            all = false;
        }
        add(letter);
        return full();
    }

    private void add(char letter) {
        if (Colors.digit(letter) >= 0 && typed.length() < 8) {
            typed += letter;
        }
    }

    private boolean full() {
        return typed.length() == 6 || typed.length() == 8;
    }

    public int get() {
        return Colors.parse(typed);
    }
}
