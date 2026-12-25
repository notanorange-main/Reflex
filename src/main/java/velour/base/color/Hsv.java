/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.color;

/**
 * a color how a picker sees it
 */
public class Hsv {
    public double hue = 0;
    public double saturation = 0;
    public double brightness = 0;
    public double opacity = 1;

    public int get() {
        return Colors.fade(Colors.hsv(hue, saturation, brightness), opacity);
    }

    public void set(int color) {
        double r = (color >> 16 & 255) / 255.0;
        double g = (color >> 8 & 255) / 255.0;
        double b = (color & 255) / 255.0;

        double most = Math.max(r, Math.max(g, b));
        double range = most - Math.min(r, Math.min(g, b));

        opacity = (color >>> 24) / 255.0;
        brightness = most;
        saturation = most == 0 ? 0 : range / most;

        // gray isnt on the rainbow so leave it
        if (range == 0) {
            return;
        }

        if (most == r) {
            hue = ((g - b) / range + 6) % 6 / 6;
        } else if (most == g) {
            hue = ((b - r) / range + 2) / 6;
        } else {
            hue = ((r - g) / range + 4) / 6;
        }
    }
}
