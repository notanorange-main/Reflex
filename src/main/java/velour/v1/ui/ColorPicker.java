/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.color.Colors;
import velour.base.color.Hsv;
import velour.base.color.Tint;
import velour.base.draw.Gradients;
import velour.base.draw.Rects;
import velour.base.draw.Shadows;
import velour.base.draw.Text;
import velour.base.draw.Transform;
import velour.base.motion.Animation;
import velour.base.svg.Svg;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

/**
 * pops up next to a ColorRow
 */
public class ColorPicker {
    public static final int WIDTH = 180;
    public static final int HEIGHT = 230;

    private static final int INSIDE = WIDTH - 20;
    private static final int TOP = 28;
    private static final int STAR = 0xFFFFD447;
    private static final Svg STAR_ICON = new Svg("star", false);
    private static final Svg STAR_FULL = new Svg("star-full", false);
    private static final Svg RESET_ICON = new Svg("rotate-ccw", false);

    private ColorRow row;
    private Tint tint;
    private boolean open = false;
    private boolean fresh = false;

    private final Spot box = new Spot();
    private final Spot resetSpot = new Spot();
    private final Spot starSpot = new Spot();
    private final Animation show = Style.slide();
    private final Animation spin = Style.slide();
    private final Animation starred = Style.slide();

    private final Picker tabs = new Picker(new String[] { "Color", "Chroma" }, 0);
    private final ColorSquare square = new ColorSquare();
    private final HexField hex = new HexField();
    private final ColorBar rainbow = new ColorBar();
    private final ColorBar glass = new ColorBar();
    private final Favorites favorites = new Favorites();

    public void open(ColorRow row) {
        this.row = row;
        tint = row.tint();
        tabs.set(tint.isChroma() ? 1 : 0);
        tabs.setPlain(true);
        open = true;
        fresh = true;
    }

    public void close() {
        open = false;
        hex.stop();
        release();
    }

    public boolean isOpen() {
        return open;
    }

    public boolean has(int mouseX, int mouseY) {
        return open && box.has(mouseX, mouseY);
    }

    //draw this last so its ontop
    public void draw(int mouseX, int mouseY, int screenWidth, int screenHeight) {
        show.to(open ? 1 : 0);
        double s = show.get();
        if (tint == null || s <= 0) {
            return;
        }

        int x = findX(screenWidth);
        int y = Math.max(4, Math.min(screenHeight - HEIGHT - 4, row.top() - 30));
        box.set(x, y, WIDTH, HEIGHT);

        int color = tint.get();
        Hsv hsv = tint.hsv();
        if (fresh) {
            fresh = false;
            jump(hsv);
        }

        Fade.set(s);
        Transform.push();
        Transform.move(0, 8 * (1 - s));

        Shadows.draw(x, y + 4, WIDTH, HEIGHT, Style.PANEL_ROUND, 14, Fade.color(Palette.SHADOW));
        Rects.rounded(x, y, WIDTH, HEIGHT, Style.PANEL_ROUND, Fade.color(Palette.PANEL | 0xFF000000));
        Rects.outline(x, y, WIDTH, HEIGHT, Style.PANEL_ROUND, 1, Fade.color(Palette.EDGE));

        int bar = Fade.color(Palette.BAR);
        Rects.rounded(x, y, WIDTH, TOP, Style.PANEL_ROUND, bar);
        Rects.fill(x, y + TOP - 4, WIDTH, 4, bar);

        drawTop(x + 7, y + 6, mouseX, mouseY, color);
        tabs.draw(x + 10, y + 35, INSIDE);
        square.draw(x + 10, y + 60, INSIDE, 60, mouseX, mouseY, hsv);

        if (tint.isChroma()) {
            drawSpeed(x + 10, y + 126, mouseX);
        } else {
            hex.draw(x + 10, y + 126, INSIDE, mouseX, mouseY, hsv.get(), hsv.opacity);
            drawRainbow(x + 10, y + 151);
            hsv.hue = rainbow.draw(x + 10, y + 151, INSIDE, mouseX, hsv.hue, Colors.hsv(hsv.hue, 1, 1));
        }

        int solid = Colors.hsv(hsv.hue, hsv.saturation, hsv.brightness);
        drawGlass(x + 10, y + 164, solid);
        hsv.opacity = glass.draw(x + 10, y + 164, INSIDE, mouseX, hsv.opacity, solid);

        Text.draw("Favorites", x + 10, y + 177, Fade.color(Palette.QUIET));
        favorites.draw(x + 10, y + 189, INSIDE, mouseX, mouseY);

        Transform.pop();
        Fade.set(1);
    }

    private int findX(int screenWidth) {
        int x = row.right() + 16;
        if (x + WIDTH + 4 > screenWidth) {
            x = row.left() - 16 - WIDTH;
        }
        if (x < 4) {
            x = Math.max(4, screenWidth - WIDTH - 4);
        }
        return x;
    }

    private void drawTop(int x, int y, int mouseX, int mouseY, int color) {
        Rects.rounded(x, y, 16, 16, Style.ROUND, Fade.color(color));
        Text.draw(row.name(), x + 23, y + 4, Fade.color(Palette.TEXT));

        int right = x + WIDTH - 14;
        resetSpot.set(right - 36, y, 16, 16);
        starSpot.set(right - 17, y, 16, 16);

        spin.to(0);
        Transform.push();
        Transform.rotate(right - 28, y + 8, 360 * spin.get());
        int resetColor = resetSpot.has(mouseX, mouseY) ? Palette.TEXT : Palette.QUIET;
        RESET_ICON.draw(right - 33, y + 3, 10, Fade.color(resetColor));
        Transform.pop();

        starred.to(favorites.has(tint.hsv().get()) ? 1 : 0);
        double t = starred.get();
        int starColor = Colors.mix(starSpot.has(mouseX, mouseY) ? Palette.TEXT : Palette.QUIET, STAR, t);
        STAR_ICON.draw(right - 14, y + 3, 10, Fade.color(starColor));
        STAR_FULL.draw(right - 14, y + 3, 10, Fade.color(Colors.fade(STAR, t)));
    }

    private void drawSpeed(int x, int y, int mouseX) {
        int tenths = (int) Math.round(tint.lap() / 100);
        int seconds = tenths / 10;

        Rects.rounded(x, y, INSIDE, HexField.HEIGHT, Style.ROUND, Fade.color(Palette.ROW));
        Text.draw("Speed", x + 8, y + 5, Fade.color(Palette.TEXT));
        Text.right(seconds + "." + tenths % 10 + "s", x + INSIDE - 7, y + 5, Fade.color(Palette.QUIET));

        Rects.rounded(x, y + 25, INSIDE, ColorBar.HEIGHT, 1.5, Fade.color(Palette.OFF));
        tint.setSpeed(rainbow.draw(x, y + 25, INSIDE, mouseX, tint.getSpeed(), Palette.WINE));
    }

    private void drawRainbow(int x, int y) {
        Rects.rounded(x, y, INSIDE, ColorBar.HEIGHT, 1.5, Fade.color(0xFFFF0000));

        double each = (INSIDE - 6) / 6.0;
        for (int i = 0; i < 6; i++) {
            int left = Fade.color(Colors.hsv(i / 6.0, 1, 1));
            int right = Fade.color(Colors.hsv((i + 1) / 6.0, 1, 1));

            // they overlap a lil or u see lines between them
            Gradients.across(x + 3 + i * each, y, each + 0.5, ColorBar.HEIGHT, left, right);
        }
    }

    private void drawGlass(int x, int y, int color) {
        Rects.rounded(x, y, INSIDE, ColorBar.HEIGHT, 1.5, Fade.color(0xFF4A4546));
        for (int i = 1; i < INSIDE / 4 - 1; i += 2) {
            Rects.fill(x + i * 4, y, 4, ColorBar.HEIGHT, Fade.color(0xFF7D7678));
        }
        Gradients.roundedAcross(x, y, INSIDE, ColorBar.HEIGHT, 1.5, Colors.fade(color, 0), Fade.color(color));
    }

    private void jump(Hsv hsv) {
        square.jump(hsv);
        glass.jump(hsv.opacity);
        rainbow.jump(tint.isChroma() ? tint.getSpeed() : hsv.hue);
    }

    public boolean click(int mouseX, int mouseY) {
        if (!open) {
            return false;
        }
        if (!box.has(mouseX, mouseY)) {
            close();
            return true;
        }

        if (tint.isChroma()) {
            hex.stop();
        } else {
            hex.click(mouseX, mouseY);
        }
        square.click(mouseX, mouseY);
        rainbow.click(mouseX, mouseY);
        glass.click(mouseX, mouseY);

        if (tabs.click(mouseX, mouseY)) {
            tint.setChroma(tabs.get() == 1);
        }

        int color = tint.hsv().get();
        if (resetSpot.has(mouseX, mouseY)) {
            tint.reset();
            tabs.set(0);
            spin.set(1);
        } else if (starSpot.has(mouseX, mouseY)) {
            if (favorites.has(color)) {
                favorites.remove(color);
            } else {
                favorites.add(color);
            }
        } else if (favorites.click(mouseX, mouseY)) {
            tint.set(favorites.get());
            tabs.set(0);
        }
        return true;
    }

    public void release() {
        square.release();
        rainbow.release();
        glass.release();
    }

    public boolean key(char letter, int code) {
        if (!open) {
            return false;
        }

        if (hex.isTyping()) {
            if (hex.key(letter, code)) {
                tint.set(hex.get());
            }
            return true;
        }

        if (code == 1) {
            close();
            return true;
        }
        return false;
    }

    public Favorites favorites() {
        return favorites;
    }
}