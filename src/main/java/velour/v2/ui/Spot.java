/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

public class Spot {
    private int x;
    private int y;
    private int width;
    private int height;

    public void set(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean has(int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public int left() {
        return x;
    }

    public int top() {
        return y;
    }

    public double across(int mouseX, int edge) {
        return (mouseX - x - edge) / (double) (width - edge * 2);
    }
    public double down(int mouseY, int edge) {
        return (mouseY - y - edge) / (double) (height - edge * 2);
    }
}
