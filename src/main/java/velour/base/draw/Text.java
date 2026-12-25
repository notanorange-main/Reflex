/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.draw;

import velour.base.font.Font;

/**
 * change the font here and every menu uses it
 */
public class Text {
    private static final Font font = new Font("inter", 9.25, 7.3);

    public static void draw(String text, double x, double y, int color) {
        font.draw(text, x, y, color);
    }

    public static void shadow(String text, double x, double y, int color) {
        int dark = color & 0xFF000000 | (color & 0xFCFCFC) >> 2;
        font.draw(text, x + 0.75, y + 0.75, dark);
        font.draw(text, x, y, color);
    }

    //x is the middle
    public static void centered(String text, double x, double y, int color) {
        font.draw(text, x - width(text) / 2.0, y, color);
    }

    //x is the right side
    public static void right(String text, double x, double y, int color) {
        font.draw(text, x - width(text), y, color);
    }

    public static int width(String text) {
        return font.width(text);
    }
}
