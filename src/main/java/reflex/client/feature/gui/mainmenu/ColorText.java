/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.mainmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import velour.base.color.Colors;
import velour.base.font.Font;
import velour.v2.theme.Fade;

class ColorText {
    private static final char MARK = '\u00A7';

    static void draw(Font font, String text, double x, double y, int room, int normal) {
        text = text.trim();
        FontRenderer pixels = Minecraft.getMinecraft().fontRendererObj;
        int color = normal;
        double end = x + room;
        int at = 0;
        while (at < text.length()) {
            char letter = text.charAt(at);
            if (letter == MARK) {
                color = at + 1 < text.length() ? color(text.charAt(at + 1), color, normal) : color;
                at += 2;
                continue;
            }

            int to = at + 1;
            boolean strange = letter > 255;
            while (!strange && to < text.length() && text.charAt(to) != MARK && text.charAt(to) <= 255) {
                to++;
            }
            String part = text.substring(at, to);
            if (strange) {
                int wide = pixels.getStringWidth(part);
                if (x + wide > end) {
                    return;
                }
                pixels.drawString(part, (int) Math.round(x), (int) y, Fade.color(color));
                x += wide;
            } else {
                String shown = fit(font, part, end - x);
                font.draw(shown, x, y, Fade.color(color));
                if (shown.length() < part.length()) {
                    return;
                }
                x += font.width(part);
            }
            at = to;
        }
    }

    private static String fit(Font font, String text, double room) {
        while (text.length() > 0 && font.width(text) > room) {
            text = text.substring(0, text.length() - 1);
        }
        return text;
    }

    private static int color(char code, int now, int normal) {
        code = Character.toLowerCase(code);
        if ("0123456789abcdef".indexOf(code) >= 0) {
            int color = 0xFF000000 | Minecraft.getMinecraft().fontRendererObj.getColorCode(code);
            return "0128".indexOf(code) >= 0 ? Colors.mix(color, 0xFFFFFFFF, 0.4) : color;
        }
        return code == 'r' ? normal : now;
    }
}
