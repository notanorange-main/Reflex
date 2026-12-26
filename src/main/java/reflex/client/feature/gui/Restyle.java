/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui;

import net.minecraft.client.Minecraft;
import reflex.client.Reflex;
import reflex.client.feature.gui.mainmenu.ColorText;
import reflex.client.feature.gui.mainmenu.MainMenu;
import velour.base.color.Colors;
import velour.base.draw.Circles;
import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.svg.Svg;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

public class Restyle {
    private static final double OFF = 0.45;

    public static void background(int width, int height) {
        MainMenu.drawWorld();
        Rects.fill(0, 0, width, height, 0x59000000);
        version(height);
    }

    public static void version(int height) {
        Words.FONT.draw(Reflex.fullName(), 8, height - 10.8, Colors.fade(Palette.TEXT, 0.6));
    }

    public static void box(int x, int y, int width, int height, double glow, boolean enabled) {
        int color = Colors.mix(Palette.BOX, Palette.BOX_HOVER, glow);
        Rects.rounded(x, y, width, height, Style.ROUND, enabled ? color : Colors.fade(color, OFF));
    }

    public static void label(String text, double middle, double y, double room, boolean enabled) {
        int color = enabled ? Palette.TEXT : Colors.fade(Palette.TEXT, OFF);
        double wide = ColorText.width(Words.FONT, text);
        double size = Math.min(1, room / Math.max(1, wide));
        Transform.push();
        Transform.scale(middle, y + 4, size);
        ColorText.line(Words.FONT, text, middle - wide / 2, y, 9999, color);
        Transform.pop();
    }

    public static void track(int x, int y, int width, int height, double value, double glow) {
        double left = x + 6;
        double wide = width - 12;
        double line = y + height - 5.5;
        Rects.rounded(left, line, wide, 2, 1, Palette.BOX_HOVER);
        Rects.rounded(left, line, wide * value, 2, 1, Palette.ON);
        Circles.fill(left + wide * value, line + 1, 3 + 0.8 * glow, 0xFFFFFFFF);
    }

    public static void icon(Svg icon, int x, int y, int width, int height, boolean enabled) {
        icon.middle(x + width / 2.0, y + height / 2.0, 11,
                enabled ? Palette.TEXT : Colors.fade(Palette.TEXT, OFF));
    }

    public static void field(int x, int y, int width, int height, boolean focused, boolean enabled) {
        box(x, y, width, height, focused ? 1 : 0, enabled);
        if (focused) {
            Rects.fill(x + 3, y + height - 1, width - 6, 1, Palette.ON);
        }
    }

    public static void picked(double x, double y, double width, double height) {
        Rects.rounded(x, y, width, height, Style.ROUND, Palette.MAIN);
    }

    public static void scrollBar(double x, double top, double tall, double y, double size) {
        Rects.rounded(x + 2, top, 2, tall, 1, Palette.LINE);
        Rects.rounded(x + 2, y, 2, size, 1, 0x80FFFFFF);
    }

    public static void centered(String text, double middle, double y, int color) {
        text(text, middle - ColorText.width(Words.FONT, text) / 2.0, y, color);
    }

    public static double text(String text, double x, double y, int color) {
        if ((color & 0xFC000000) == 0) {
            color |= 0xFF000000;
        }
        return ColorText.line(Words.FONT, text, x, y, 9999, color);
    }

    public static void text(String text, int x, int y, int color, int screen) {
        int old = Minecraft.getMinecraft().fontRendererObj.getStringWidth(text);
        if (Math.abs(x * 2 + old - screen) <= 2) {
            centered(text, screen / 2.0, y, color);
        } else if (x > screen / 2 && x + old > screen - 12) {
            text(text, x + old - width(text), y, color);
        } else {
            text(text, x, y, color);
        }
    }

    public static int width(String text) {
        return ColorText.width(Words.FONT, text);
    }

    public static String trim(String text, int room, boolean fromEnd) {
        while (text.length() > 0 && width(text) > room) {
            text = fromEnd ? text.substring(1) : text.substring(0, text.length() - 1);
        }
        return text;
    }
}
