/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.theme;

import velour.base.font.Font;

public class Words {
    private static final Font FONT = new Font("inter", 8, 6.3);

    public static void draw(String text, double x, double y, int color) {
        FONT.draw(text, x, y, color);
    }

    public static void centered(String text, double x, double y, int color) {
        FONT.draw(text, x - FONT.width(text) / 2.0, y, color);
    }

    public static void right(String text, double x, double y, int color) {
        FONT.draw(text, x - FONT.width(text), y, color);
    }

    public static int width(String text) {
        return FONT.width(text);
    }
}
