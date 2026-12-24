/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.ui;

import velour.color.Colors;
import velour.color.Hsv;
import velour.draw.Gradients;
import velour.draw.Rects;
import velour.motion.Follow;
import velour.motion.Numbers;
import velour.theme.Fade;
import velour.theme.Palette;
import velour.theme.Style;

public class ColorSquare {
    private boolean dragging = false;
    private boolean tapped = false;
    private int tapX;
    private int tapY;

    private final Spot spot = new Spot();
    private final Follow across = Style.chase();
    private final Follow down = Style.chase();

    //changes the color when u drag
    public void draw(int x, int y, int width, int height, int mouseX, int mouseY, Hsv color) {
        spot.set(x, y, width, height);

        if (dragging || tapped) {
            color.saturation = Numbers.clamp(spot.across(tapped ? tapX : mouseX, 0));
            color.brightness = 1 - Numbers.clamp(spot.down(tapped ? tapY : mouseY, 0));
            tapped = false;
        }

        int pure = Colors.hsv(color.hue, 1, 1);
        Gradients.roundedAcross(x, y, width, height, Style.ROUND, Fade.color(0xFFFFFFFF), Fade.color(pure));
        Gradients.rounded(x, y, width, height, Style.ROUND, 0x00000000, Fade.color(0xFF000000));

        across.to(color.saturation);
        down.to(1 - color.brightness);
        double dotX = x + width * across.get();
        double dotY = y + height * down.get();
        int solid = Colors.hsv(color.hue, color.saturation, color.brightness);

        Rects.rounded(dotX - 4, dotY - 4, 8, 8, 2, Fade.color(Palette.TEXT));
        Rects.rounded(dotX - 2.5, dotY - 2.5, 5, 5, 1, Fade.color(solid));
    }

    //moves the dot w/o gliding
    public void jump(Hsv color) {
        across.set(color.saturation);
        down.set(1 - color.brightness);
    }

    public boolean click(int mouseX, int mouseY) {
        dragging = spot.has(mouseX, mouseY);
        tapped = dragging;
        tapX = mouseX;
        tapY = mouseY;
        return dragging;
    }

    public void release() {
        dragging = false;
    }
}
