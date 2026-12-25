/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.draw.Rects;
import velour.base.svg.Svg;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

/**
 * 2 rows of saved colors
 */
public class Favorites {
    private static final int MOST = 16;
    private static final Svg TRASH = new Svg("trash-2", false);

    private final int[] colors = new int[MOST];
    private int count = 0;

    private int left;
    private int top;
    private double each;

    private int hovered = -1;
    private int picked;

    public void draw(int x, int y, int width, int mouseX, int mouseY) {
        left = x;
        top = y;
        each = (width - 14) / 7.0;
        hovered = -1;

        for (int i = 0; i < MOST; i++) {
            double middleX = middleX(i);
            double middleY = middleY(i);

            if (i >= count) {
                Rects.rounded(middleX - 7, middleY - 7, 14, 14, Style.ROUND, Fade.color(Palette.ROW));
                continue;
            }

            Rects.rounded(middleX - 7, middleY - 7, 14, 14, Style.ROUND, Fade.color(colors[i]));

            if (on(i, mouseX, mouseY)) {
                hovered = i;
                Rects.rounded(middleX, middleY - 8, 9, 9, 2, Fade.color(Palette.BAR));
                TRASH.draw(middleX + 1, middleY - 7, 7, Fade.color(Palette.TEXT));
            }
        }
    }

    public boolean click(int mouseX, int mouseY) {
        for (int i = 0; i < count; i++) {
            if (!on(i, mouseX, mouseY)) {
                continue;
            }

            if (hovered == i && mouseX >= middleX(i) + 1 && mouseY <= middleY(i)) {
                removeAt(i);
                return false;
            }
            picked = colors[i];
            return true;
        }
        return false;
    }

    public int get() {
        return picked;
    }

    public boolean has(int color) {
        return find(color) >= 0;
    }

    public void add(int color) {
        if (count == MOST) {
            removeAt(0);
        }
        colors[count] = color;
        count++;
    }

    public void remove(int color) {
        int index = find(color);
        if (index >= 0) {
            removeAt(index);
        }
    }

    //for saving them
    public int size() {
        return count;
    }

    public int at(int index) {
        return colors[index];
    }

    private int find(int color) {
        for (int i = 0; i < count; i++) {
            if (colors[i] == color) {
                return i;
            }
        }
        return -1;
    }

    private void removeAt(int index) {
        count--;
        for (int i = index; i < count; i++) {
            colors[i] = colors[i + 1];
        }
    }

    private boolean on(int i, int mouseX, int mouseY) {
        return Math.abs(mouseX - middleX(i)) <= 9 && Math.abs(mouseY - middleY(i)) <= 8;
    }

    private double middleX(int i) {
        return left + 7 + i % 8 * each;
    }

    private double middleY(int i) {
        return top + (i < 8 ? 7 : 24);
    }
}