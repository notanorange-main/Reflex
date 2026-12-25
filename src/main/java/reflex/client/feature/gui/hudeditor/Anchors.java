/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.hudeditor;

import reflex.client.feature.module.Module;
import velour.base.color.Colors;
import velour.base.draw.Circles;
import velour.base.draw.Lines;
import velour.base.motion.Animation;
import velour.base.motion.Follow;
import velour.base.svg.Svg;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;

public class Anchors {
    private static final int REACH = 150;
    private static final int EDGE = 13;
    private static final double SIZE = 7.5;

    private final Svg icon = new Svg("anchor", false);
    private final Animation show = Style.slide();
    private final Follow iconX = Style.chase();
    private final Follow iconY = Style.chase();

    private int found = -1;
    private double fromX;
    private double fromY;

    public static int near(Module module, int width, int height) {
        int best = -1;
        double closest = REACH;
        for (int i = 0; i < 9; i++) {
            double x = module.x + (module.getWidth() - width) * (i % 3) / 2.0;
            double y = module.y + (module.getHeight() - height) * (i / 3) / 2.0;
            double away = Math.sqrt(x * x + y * y);
            if (away < closest) {
                closest = away;
                best = i;
            }
        }
        return best;
    }

    public int found() {
        return found;
    }

    public void draw(Module module, int pad, int width, int height) {
        found = module == null ? -1 : near(module, width, height);
        if (found >= 0) {
            follow(module, pad, width, height);
        }

        show.to(found >= 0 ? 1 : 0);
        double s = show.get();
        if (s <= 0) {
            return;
        }

        double x = iconX.get();
        double y = iconY.get();
        double length = Math.sqrt((x - fromX) * (x - fromX) + (y - fromY) * (y - fromY));
        if (length > SIZE) {
            double end = 1 - SIZE / length;
            Lines.draw(fromX, fromY, fromX + (x - fromX) * end, fromY + (y - fromY) * end, 0.75,
                    color(Palette.ON, s));
        }
        Circles.fill(x, y, SIZE, color(Palette.BOX_HOVER, s));
        Circles.ring(x, y, SIZE, 0.5, color(Palette.ON, s));
        icon.draw(x - 4.5, y - 4.5, 9, color(Palette.TEXT, s));
    }

    private void follow(Module module, int pad, int width, int height) {
        double left = module.x - pad;
        double top = module.y - pad;
        double right = module.x + module.getWidth() + pad;
        double bottom = module.y + module.getHeight() + pad;

        double x = keep(width * (found % 3) / 2.0, EDGE, width - EDGE);
        double y = keep(height * (found / 3) / 2.0, EDGE, height - EDGE);
        double room = SIZE + 3;
        if (x > left - room && x < right + room && y > top - room && y < bottom + room) {
            x = right + room + 3 < width ? right + room : left - room;
            y = keep((top + bottom) / 2, SIZE + 1, height - SIZE - 1);
        }

        if (show.get() <= 0) {
            iconX.set(x);
            iconY.set(y);
        }
        iconX.to(x);
        iconY.to(y);
        fromX = keep(x, left, right);
        fromY = keep(y, top, bottom);
    }

    private static double keep(double value, double min, double max) {
        return Math.max(min, Math.min(value, max));
    }

    private static int color(int color, double s) {
        return Colors.fade(Fade.color(color), s);
    }
}
