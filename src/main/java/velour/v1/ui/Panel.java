/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.draw.Rects;
import velour.base.draw.Shadows;
import velour.base.draw.Text;
import velour.base.draw.Transform;
import velour.base.motion.Animation;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

/**
 * The box everythin sits in
 */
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

    //draw everything in a panel after this
    public void begin(int x, int y) {
        show.to(open ? 1 : 0);
        double s = show.get();

        Fade.set(s);
        Transform.push();
        Transform.move(0, 12 * (1 - s));

        Shadows.draw(x, y + 4, width, height, Style.PANEL_ROUND, 14, Fade.color(Palette.SHADOW));
        Rects.rounded(x, y, width, height, Style.PANEL_ROUND, Fade.color(Palette.PANEL));
        Rects.outline(x, y, width, height, Style.PANEL_ROUND, 1, Fade.color(Palette.EDGE));
        Text.draw(title, x + 12, y + 11, Fade.color(Palette.TEXT));
    }

    //always call this last u skids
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
