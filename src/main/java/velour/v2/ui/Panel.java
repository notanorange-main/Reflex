/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.effect.Glass;
import velour.base.motion.Animation;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

public class Panel {
    private final String title;
    private final int width;
    private final int height;

    private final Animation show = Style.slide();
    private boolean open = true;

    public Panel(String title, int width, int height) {
        this.title = title;
        this.width = width;
        this.height = height;
    }

    public void begin(int x, int y, boolean blur) {
        show.to(open ? 1 : 0);
        double s = show.get();

        Fade.set(s);
        Transform.push();
        Transform.move(0, 12 * (1 - s));

        if (blur) {
            Glass.draw(x, y, width, height, Style.PANEL_ROUND, Palette.GLASS, s);
        } else {
            Rects.rounded(x, y, width, height, Style.PANEL_ROUND, Colors.fade(0xFF000000, Palette.GLASS * s));
        }
        Rects.rounded(x, y, width, height, Style.PANEL_ROUND, Fade.color(Palette.PANEL));
        Rects.outline(x, y, width, height, Style.PANEL_ROUND, 1, Fade.color(Palette.EDGE));
        Words.draw(title, x + 12, y + 11, Fade.color(Palette.TEXT));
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

    public boolean isOpen() {
        return open;
    }

    public boolean gone() {
        return !open && show.get() <= 0;
    }
}