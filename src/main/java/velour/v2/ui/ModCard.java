/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.motion.Animation;
import velour.base.svg.Svg;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

public class ModCard {
    public static final int ROW = 26;

    public static final int NOTHING = 0;
    public static final int BODY = 1;
    public static final int STAR = 2;
    public static final int MORE = 3;

    private static final Svg EMPTY = new Svg("star", false);
    private static final Svg FULL = new Svg("star-full", false);
    private static final Svg ARROW = new Svg("chevron-right", false);
    private static final Svg GEAR = new Svg("settings", false);

    private final Svg icon;
    private final String name;
    private final boolean more;

    private final Animation glow = Style.slide();
    private final Animation lit = Style.slide();
    private final Animation near = Style.slide();
    private final Animation gold = Style.slide();
    private final Animation unfold = Style.slide();

    public ModCard(Svg icon, String name, boolean more, boolean on, boolean starred) {
        this.icon = icon;
        this.name = name;
        this.more = more;
        lit.set(on ? 1 : 0);
        gold.set(starred ? 1 : 0);
    }

    private void step(boolean on, boolean starred, boolean open, boolean corners, int over) {
        glow.to(over != NOTHING || open ? 1 : 0);
        near.to(over != NOTHING || starred || corners ? 1 : 0);
        lit.to(on ? 1 : 0);
        gold.to(starred ? 1 : 0);
        unfold.to(open ? 1 : 0);
    }

    public void row(int x, double y, int width, double extra, boolean on, boolean starred, boolean open,
            boolean corners, int over, int main) {
        step(on, starred, open, corners, over);
        double middle = y + ROW / 2.0;
        int right = x + width;

        back(x, y, width, ROW + extra, ROW, main);
        icon.middle(x + 14, middle, 11, Fade.color(strong()));
        Words.draw(name, x + 27, middle - 3.3, Fade.color(strong()));
        star(right - 33, middle, 10, over);

        if (more) {
            Transform.push();
            Transform.rotate(right - 13, middle, 90 * unfold.get());
            ARROW.middle(right - 13, middle, 10, Fade.color(over == MORE || open ? Palette.TEXT : Palette.QUIET));
            Transform.pop();
        }
    }

    public void square(double x, double y, double size, boolean on, boolean starred, boolean corners, int over,
            int main) {
        step(on, starred, false, corners, over);

        back(x, y, size, size, size, main);
        icon.middle(x + size / 2, y + size * 0.42, 16, Fade.color(strong()));
        Words.fit(name, x + size / 2, y + size - 12.8, size - 6, Fade.color(strong()));
        star(x + size - 9, y + 9, 9, over);
        if (more) {
            double show = Math.max(glow.get(), corners ? 1 : 0);
            GEAR.middle(x + 9, y + 9, 9, Fade.color(Colors.fade(over == MORE ? Palette.TEXT : Palette.QUIET, show)));
        }
    }

    private void back(double x, double y, double w, double h, double top, int main) {
        int color = Colors.mix(Palette.BOX, 0x33FFFFFF, glow.get());
        Rects.rounded(x, y, w, h, Style.ROUND, Fade.color(color));
        Rects.rounded(x, y, w, top, Style.ROUND, Colors.fade(Fade.color(main), 0.3 * lit.get()));
    }

    private int strong() {
        return Colors.mix(Palette.QUIET, Palette.TEXT, lit.get());
    }

    private void star(double x, double y, double size, int over) {
        int color = over == STAR ? Palette.TEXT : Palette.QUIET;
        EMPTY.middle(x, y, size, Fade.color(Colors.fade(color, near.get() * (1 - gold.get()))));
        FULL.middle(x, y, size, Fade.color(Colors.fade(Palette.TEXT, gold.get())));
    }

    public double unfolded() {
        return unfold.get();
    }

    public int rowPart(int fromRight) {
        if (more && fromRight <= 24) {
            return MORE;
        }
        return fromRight > 24 && fromRight <= 42 ? STAR : BODY;
    }

    public int squarePart(double across, double down, double size, int corner) {
        if (down < corner && more && across < corner) {
            return MORE;
        }
        return down < corner && across >= size - corner ? STAR : BODY;
    }
}
