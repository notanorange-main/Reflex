/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.hud;

import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

/**
 * moves hud stuff w/ ur mouse
 */
public class HudDrag {
    private static final int EDGE = 4;
    private static final int SNAP = 4;

    private HudSpot spot;
    private int grabX;
    private int grabY;
    private int width;
    private int height;

    public boolean grab(HudSpot spot, int x, int y, int width, int height, int mouseX, int mouseY) {
        if (!on(x, y, width, height, mouseX, mouseY)) {
            return false;
        }

        this.spot = spot;
        this.width = width;
        this.height = height;
        grabX = mouseX - x;
        grabY = mouseY - y;
        return true;
    }

    // call it every frame b4 u draw them
    public void move(int mouseX, int mouseY, int screenWidth, int screenHeight) {
        if (spot == null) {
            return;
        }

        int x = mouseX - grabX;
        int y = mouseY - grabY;
        int middleX = (screenWidth - width) / 2;
        int middleY = (screenHeight - height) / 2;
        x = snap(x, EDGE, middleX, screenWidth - width - EDGE);
        y = snap(y, EDGE, middleY, screenHeight - height - EDGE);
        spot.move(x, y, width, height, screenWidth, screenHeight);

        if (x == middleX) {
            Rects.fill(screenWidth / 2.0 - 0.5, 0, 1, screenHeight, Fade.color(Palette.WINE));
        }
        if (y == middleY) {
            Rects.fill(0, screenHeight / 2.0 - 0.5, screenWidth, 1, Fade.color(Palette.WINE));
        }
    }

    private static int snap(int at, int first, int middle, int last) {
        if (Math.abs(at - first) <= SNAP) {
            return first;
        }
        if (Math.abs(at - middle) <= SNAP) {
            return middle;
        }
        return Math.abs(at - last) <= SNAP ? last : at;
    }

    public void outline(HudSpot spot, int x, int y, int width, int height, int mouseX, int mouseY) {
        boolean lit = this.spot == spot || this.spot == null && on(x, y, width, height, mouseX, mouseY);
        int color = lit ? Palette.WINE : Colors.fade(Palette.TEXT, 0.35);
        Rects.outline(x - 2, y - 2, width + 4, height + 4, Style.ROUND, 1, Fade.color(color));
    }

    public void release() {
        spot = null;
    }

    private static boolean on(int x, int y, int width, int height, int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
