/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.settings;

import reflex.client.feature.module.setting.ColorSetting;
import velour.base.color.Hsv;
import velour.base.color.Tint;
import velour.base.color.Colors;
import velour.base.draw.Gradients;
import velour.base.draw.Rects;
import velour.base.motion.Animation;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;
import velour.v2.ui.ColorBar;
import velour.v2.ui.ColorSquare;
import velour.v2.ui.Knob;
import velour.v2.ui.Spot;

public class ColorRow extends SettingRow {
    private static final int SQUARE = 48;
    private static final int OPEN = SQUARE + 36;

    private final ColorSetting setting;
    private final Animation unfold = Style.slide();
    private final ColorSquare square = new ColorSquare();
    private final ColorBar rainbow = new ColorBar();
    private final Knob knob = new Knob();
    private final Spot chroma = new Spot();
    private boolean open;

    public ColorRow(ColorSetting setting) {
        this.setting = setting;
        knob.set(setting.tint.isChroma());
        square.jump(setting.tint.hsv());
        rainbow.jump(setting.tint.hsv().hue);
    }

    public double height() {
        unfold.to(open ? 1 : 0);
        return 16 + OPEN * unfold.get();
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        spot.set(x - 8, y - 3, width + 16, 22);
        Tint tint = setting.tint;
        int color = setting.color();
        Words.draw(setting.name, x, y + 4.7, Fade.color(Palette.QUIET));
        Rects.rounded(x + width - 18, y + 3, 18, 10, Style.ROUND, Fade.color(color));

        double t = unfold.get();
        if (t < 0.2) {
            return;
        }
        double before = Fade.get();
        double seen = (t - 0.2) / 0.8;
        Fade.set(before * seen * seen);

        Hsv hsv = tint.hsv();
        int top = y + 19;
        square.draw(x, top, width, SQUARE, mouseX, mouseY, hsv);

        int bar = top + SQUARE + 7;
        drawRainbow(x, bar, width);
        double hue = rainbow.draw(x, bar, width, mouseX, hsv.hue, Colors.hsv(hsv.hue, 1, 1));
        if (hue != hsv.hue && !tint.isChroma()) {
            hsv.hue = hue;
            if (hsv.saturation == 0) {
                hsv.saturation = 1;
                hsv.brightness = 1;
            }
        }

        int under = bar + 13;
        chroma.set(x + width / 2, under - 2, width / 2, 16);
        Words.draw(tint.isChroma() ? "Chroma" : Colors.hex(color), x, under + 2.7, Fade.color(Palette.TEXT));
        knob.draw(x + width - Knob.WIDTH, under, tint.isChroma());
        if (!tint.isChroma()) {
            Words.right("Chroma", x + width - Knob.WIDTH - 5, under + 2.7, Fade.color(Palette.QUIET));
        }
        Fade.set(before);
    }

    private static void drawRainbow(int x, int y, int width) {
        Rects.rounded(x, y, width, ColorBar.HEIGHT, 3, Fade.color(0xFFFF0000));
        double each = (width - 6) / 6.0;
        for (int i = 0; i < 6; i++) {
            Gradients.across(x + 3 + i * each, y, each + 0.5, ColorBar.HEIGHT, Fade.color(Colors.hsv(i / 6.0, 1, 1)),
                    Fade.color(Colors.hsv((i + 1) / 6.0, 1, 1)));
        }
    }

    public boolean grab(int mouseX, int mouseY) {
        return open && (square.click(mouseX, mouseY) || rainbow.click(mouseX, mouseY));
    }

    public void release() {
        square.release();
        rainbow.release();
    }

    public void click(int mouseX, int mouseY) {
        if (spot.has(mouseX, mouseY)) {
            open = !open;
        } else if (open && chroma.has(mouseX, mouseY)) {
            setting.tint.setChroma(!setting.tint.isChroma());
        }
    }
}
