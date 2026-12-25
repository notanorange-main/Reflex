/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.hud;

import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.draw.Text;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

/**
 * a name + a number in a lil box
 */
public class HudLabel {
    public static final int HEIGHT = 16;

    private final String name;
    private boolean box = true;

    public HudLabel(String name) {
        this.name = name;
    }

    public void draw(int x, int y, String value) {
        if (box) {
            Rects.rounded(x, y, width(value), HEIGHT, Style.ROUND, Fade.color(Colors.fade(Palette.BAR, 0.7)));
        }

        // shadow or u cant read it w/o the box
        int valueX = x + 6 + (name.length() == 0 ? 0 : Text.width(name) + 4);
        if (box) {
            Text.draw(name, x + 6, y + 4, Fade.color(Palette.QUIET));
            Text.draw(value, valueX, y + 4, Fade.color(Palette.TEXT));
        } else {
            Text.shadow(name, x + 6, y + 4, Fade.color(Palette.QUIET));
            Text.shadow(value, valueX, y + 4, Fade.color(Palette.TEXT));
        }
    }

    // counts every number as a 0 so the box doesnt shake when it changes
    public int width(String value) {
        String same = "";
        for (int i = 0; i < value.length(); i++) {
            char letter = value.charAt(i);
            same += letter >= '0' && letter <= '9' ? '0' : letter;
        }
        return 12 + Text.width(same) + (name.length() == 0 ? 0 : Text.width(name) + 4);
    }

    public void setBox(boolean value) {
        box = value;
    }
}
