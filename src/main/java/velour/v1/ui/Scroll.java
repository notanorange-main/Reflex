/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v1.ui;

import velour.base.draw.Clip;
import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.motion.Follow;
import velour.v1.theme.Fade;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;

/**
 * a box u can scroll draw stuff between begin and end like its not scrolled
 */
public class Scroll {
    private int x;
    private int y;
    private int width;
    private int height;

    private double wanted = 0;
    private double most = 0;
    private final Follow at = Style.chase();

    // tall is how tall all the stuff inside is
    public void begin(int x, int y, int width, int height, int tall) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        most = Math.max(0, tall - height);
        wanted = Math.min(wanted, most);
        at.to(wanted);

        Clip.start(x - 2, y, width + 4, height);
        Transform.push();
        Transform.move(0, -at.get());
    }

    public void end() {
        Transform.pop();
        Clip.stop();

        if (most > 0) {
            double size = height * height / (height + most);
            double spot = (height - size) * at.get() / most;
            Rects.rounded(x + width + 3, y + spot, 2, size, 1, Fade.color(Palette.PLAIN_HOVER));
        }
    }

    // where ur mouse is inside it, super far if its not on it
    public int mouse(int mouseX, int mouseY) {
        boolean over = mouseX >= x - 2 && mouseX < x + width + 2 && mouseY >= y && mouseY < y + height;
        return over ? mouseY + (int) Math.round(wanted) : -9999;
    }

    public void wheel(int amount) {
        wanted = Math.max(0, Math.min(most, wanted - amount * 30));
    }

    public void top() {
        wanted = 0;
        at.set(0);
    }
}
