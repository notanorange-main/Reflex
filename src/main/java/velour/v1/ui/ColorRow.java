/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.color.Tint;
import velour.base.draw.Rects;
import velour.base.draw.Text;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

/**
 * name + its color open a ColorPicker when u click it
 */
public class ColorRow {
    public static final int HEIGHT = 20;

    private final String name;
    private final Tint tint;

    private int x;
    private int y;
    private int width;
    private final Row row = new Row();

    public ColorRow(String name, int color) {
        this.name = name;
        tint = new Tint(color);
    }

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        this.x = x;
        this.y = y;
        this.width = width;

        row.draw(x, y, width, HEIGHT, mouseX, mouseY, false);
        Text.draw(name, x + 8, y + 6, Fade.color(Palette.TEXT));

        Rects.rounded(x + width - 30, y + 4, 22, 12, Style.ROUND, Fade.color(tint.get()));
    }

    public boolean click(int mouseX, int mouseY) {
        return row.spot().has(mouseX, mouseY);
    }

    public int get() {
        return tint.get();
    }

    public Tint tint() {
        return tint;
    }

    public String name() {
        return name;
    }

    public int left() {
        return x;
    }

    public int right() {
        return x + width;
    }

    public int top() {
        return y;
    }
}
