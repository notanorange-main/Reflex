/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.draw.Text;
import velour.base.motion.Follow;
import velour.base.motion.Numbers;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

/**
 * draw it from one numb to next
 */
public class Slider {
    public static final int HEIGHT = 28;

    private final String name;
    private double value;
    private boolean dragging = false;

    private final Row row = new Row();
    private final Follow fill = Style.chase();

    public Slider(String name, double value) {
        this.name = name;
        this.value = value;
        fill.set(value);
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        row.draw(x, y, width, HEIGHT, mouseX, mouseY, dragging);

        if (dragging) {
            grab(mouseX);
        }

        fill.to(value);
        double shown = fill.get();
        String percent = (int) Math.round(shown * 100) + "%";

        Text.draw(name, x + 8, y + 5, Fade.color(Palette.TEXT));
        Text.right(percent, x + width - 8, y + 5, Fade.color(Palette.QUIET));
        Track.draw(x + 8, y + 19, width - 16, shown, row.glow());
    }

    public boolean click(int mouseX, int mouseY) {
        dragging = row.spot().has(mouseX, mouseY);

        if (dragging) {
            grab(mouseX);
        }
        return dragging;
    }

    public void release() {
        dragging = false;
    }

    private void grab(int mouseX) {
        value = Numbers.clamp(row.spot().across(mouseX, 8));
    }

    public double get() {
        return value;
    }

    public void set(double number) {
        value = Numbers.clamp(number);
    }
}
