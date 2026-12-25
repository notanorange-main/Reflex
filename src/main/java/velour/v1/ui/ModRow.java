/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.draw.Text;
import velour.base.draw.Transform;
import velour.base.motion.Animation;
import velour.base.svg.Svg;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

/**
 * a mod i nthe lsit
 */
public class ModRow {
    public static final int HEIGHT = 26;

    private static final int GOLD = 0xFFFFD447;
    private static final Svg STAR = new Svg("star", false);
    private static final Svg STAR_FULL = new Svg("star-full", false);
    private static final Svg ARROW = new Svg("chevron-right", false);

    private final Svg icon;
    private final String name;

    private int tall = 0;

    private boolean on;
    private boolean open = false;
    private boolean starred = false;
    private boolean showing = false;

    private final Spot spot = new Spot();
    private final Spot starSpot = new Spot();
    private final Spot arrowSpot = new Spot();

    private final Animation glow = Style.slide();
    private final Animation lit = Style.slide();
    private final Animation starShow = Style.slide();
    private final Animation gold = Style.slide();
    private final Animation show = Style.slide();
    private final Animation top = Style.slide();
    private final Animation unfold = Style.slide();

    public ModRow(Svg icon, String name, boolean on) {
        this.icon = icon;
        this.name = name;
        this.on = on;
        lit.set(on ? 1 : 0);
    }

    public void setTall(int value) {
        tall = value;
    }

    public int draw(int x, int y, double pushed, int width, int mouseX, int mouseY) {
        if (!showing) {
            showing = true;
            top.set(y);
            show.set(0);
        }
        top.to(y);
        show.to(1);
        lit.to(on ? 1 : 0);
        gold.to(starred ? 1 : 0);
        unfold.to(open ? 1 : 0);

        int rowY = (int) Math.round(top.get() + pushed);
        int right = x + width;
        spot.set(x, rowY, width, HEIGHT);
        starSpot.set(right - 42, rowY, 18, HEIGHT);
        arrowSpot.set(right - 24, rowY, 24, HEIGHT);

        boolean hovered = spot.has(mouseX, mouseY);
        glow.to(hovered || open ? 1 : 0);
        starShow.to(hovered || starred ? 1 : 0);

        double before = Fade.get();
        Fade.set(before * show.get());

        int color = Colors.mix(Palette.ROW, Palette.ROW_HOVER, glow.get());
        Rects.rounded(x, rowY, width, HEIGHT + extra(), Style.ROUND, Fade.color(color));

        double t = lit.get();
        int middle = rowY + HEIGHT / 2;
        Rects.rounded(x + 5, rowY + 5, 16, 16, Style.ROUND, Fade.color(Colors.mix(Palette.OFF, Palette.WINE, t)));
        icon.draw(x + 8, middle - 5, 10, Fade.color(Colors.mix(Palette.QUIET, Palette.TEXT, t)));
        Text.draw(name, x + 28, middle - 4, Fade.color(Colors.mix(Palette.QUIET, Palette.TEXT, t)));

        int star = Colors.mix(starSpot.has(mouseX, mouseY) ? Palette.TEXT : Palette.QUIET, GOLD, gold.get());
        STAR.draw(right - 38, middle - 5, 10, Fade.color(Colors.fade(star, starShow.get())));
        STAR_FULL.draw(right - 38, middle - 5, 10, Fade.color(Colors.fade(GOLD, gold.get())));

        if (tall > 0) {
            int arrow = Fade.color(arrowSpot.has(mouseX, mouseY) || open ? Palette.TEXT : Palette.QUIET);
            Transform.push();
            Transform.rotate(right - 13, middle, 90 * unfold.get());
            ARROW.draw(right - 18, middle - 5, 10, arrow);
            Transform.pop();
        }

        Fade.set(before);
        return rowY + HEIGHT + 2;
    }

    public double unfolded() {
        return unfold.get();
    }

    // how much taller it is rn
    public double extra() {
        return unfold.get() * tall;
    }

    public void hide() {
        showing = false;
        spot.set(-9999, -9999, 0, 0);
        starSpot.set(-9999, -9999, 0, 0);
        arrowSpot.set(-9999, -9999, 0, 0);
    }

    public boolean click(int mouseX, int mouseY) {
        if (!spot.has(mouseX, mouseY)) {
            return false;
        }

        if (starSpot.has(mouseX, mouseY)) {
            starred = !starred;
        } else if (tall > 0 && arrowSpot.has(mouseX, mouseY)) {
            open = !open;
        } else {
            on = !on;
        }
        return true;
    }

    public String name() {
        return name;
    }

    public void setStarred(boolean value) {
        starred = value;
        gold.set(value ? 1 : 0);
    }

    public boolean isStarred() {
        return starred;
    }

    public boolean isOpen() {
        return open;
    }

    public boolean isOn() {
        return on;
    }
}