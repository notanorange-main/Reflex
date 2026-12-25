/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.motion.Animation;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;

public class Panel {
    private final int width;
    private final int height;

    private final Animation show = Style.slide();
    private boolean open = true;

    public Panel(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public void begin(double x, double y) {
        show.to(open ? 1 : 0);
        double s = show.get();

        Fade.set(s);
        Transform.push();
        Transform.move(0, 10 * (1 - s));
        Rects.rounded(x, y, width, height, Style.PANEL_ROUND, Fade.color(Palette.PANEL));
    }

    public void end() {
        Transform.pop();
        Fade.set(1);
    }

    public void open() {
        open = true;
    }

    public void close() {
        open = false;
    }

    public void jump(double amount) {
        show.set(amount);
    }

    public double shown() {
        return show.get();
    }

    public boolean isOpen() {
        return open;
    }

    public boolean gone() {
        return !open && show.get() <= 0;
    }
}
