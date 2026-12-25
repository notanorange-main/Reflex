/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.font;

/**
 * turns lines and curves into pixels
 * finds how much of every pixel is
 * covered so the edges are smooth
 */
public class Raster {
    private final int width;
    private final int height;

    // lines only mark where the inside starts + stops, cover() fills the rest
    private final float[] marks;
    private final int row;

    private double penX;
    private double penY;

    public Raster(int width, int height) {
        this.width = width;
        this.height = height;
        row = width + 2;
        marks = new float[row * height];
    }

    public void start(double x, double y) {
        penX = x;
        penY = y;
    }

    public void line(double x, double y) {
        edge(penX, penY, x, y);
        penX = x;
        penY = y;
    }

    // goes to x and y but bends to the other one, its rlly jst tiny lines
    public void curve(double bendX, double bendY, double x, double y) {
        double fromX = penX;
        double fromY = penY;

        // more bend = more lines
        double overX = fromX - 2 * bendX + x;
        double overY = fromY - 2 * bendY + y;
        double bend = Math.sqrt(overX * overX + overY * overY);
        int steps = 1 + (int) Math.sqrt(bend * 6);

        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            double left = 1 - t;
            line(left * left * fromX + 2 * left * t * bendX + t * t * x,
                    left * left * fromY + 2 * left * t * bendY + t * t * y);
        }
    }

    private void edge(double x1, double y1, double x2, double y2) {
        if (y1 == y2) {
            return;
        }

        // always go down, up jst counts backwards
        double way = 1;
        if (y1 > y2) {
            way = -1;
            double x = x1;
            double y = y1;
            x1 = x2;
            y1 = y2;
            x2 = x;
            y2 = y;
        }

        double slope = (x2 - x1) / (y2 - y1);
        double x = x1;
        if (y1 < 0) {
            x -= y1 * slope;
            y1 = 0;
        }

        int bottom = (int) Math.min(height, Math.ceil(y2));
        for (int y = (int) y1; y < bottom; y++) {
            //how much of this row it goes thru
            double tall = Math.min(y + 1, y2) - Math.max(y, y1);
            double nextX = x + slope * tall;
            markRow(y * row, Math.min(x, nextX), Math.max(x, nextX), tall * way);
            x = nextX;
        }
    }

    // splits it between every pixel it touches in this row
    private void markRow(int at, double left, double right, double amount) {
        left = Math.max(0, Math.min(width, left));
        right = Math.max(0, Math.min(width, right));

        int first = (int) left;
        int last = (int) Math.ceil(right);
        if (last <= first + 1) {
            double middle = (left + right) / 2 - first;
            marks[at + first] += amount * (1 - middle);
            marks[at + first + 1] += amount * middle;
            return;
        }

        // whats right of the line in each pixel - what the ones b4 already added
        double wide = right - left;
        double before = 0;
        for (int i = first; i < last; i++) {
            double from = Math.max(left, i);
            double to = Math.min(right, i + 1);
            double part = (to - from) / wide;
            double done = (from - left) / wide;
            double covered = done + part * (i + 1 - (from + to) / 2);
            marks[at + i] += amount * (covered - before);
            before = covered;
        }
        marks[at + last] += amount * (1 - before);
    }

    // puts it in a bigger picture, always white
    public void copy(int[] picture, int pictureWidth, int x, int y) {
        float[] cover = cover(false);
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                int alpha = Math.round(cover[i * width + j] * 255.0f);
                picture[(y + i) * pictureWidth + x + j] = alpha << 24 | 0xFFFFFF;
            }
        }
    }

    // how much of every pixel is filled from 0 to 1, evenOdd makes a hole where it overlaps itself
    public float[] cover(boolean evenOdd) {
        float[] out = new float[width * height];
        for (int i = 0; i < height; i++) {
            float total = 0;
            for (int j = 0; j < width; j++) {
                total += marks[i * row + j];
                float much = Math.abs(total);
                if (evenOdd) {
                    much %= 2.0f;
                    much = much > 1.0f ? 2.0f - much : much;
                }
                out[i * width + j] = Math.min(1.0f, much);
            }
        }
        return out;
    }
}
