/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.ui;

import velour.base.draw.Clip;
import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.motion.Follow;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;

public class Scroll {
    private int x;
    private int y;
    private int width;
    private int height;

    private double wanted = 0;
    private double most = 0;
    private final Follow at = Style.chase();

    private boolean held = false;
    private boolean moved = false;
    private int heldY;
    private double heldAt;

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
            Rects.rounded(x + width + 2, y + spot, 1.5, size, 0.75, Fade.color(0x80FFFFFF));
        }
    }

    public int mouse(int mouseX, int mouseY) {
        boolean over = mouseX >= x - 2 && mouseX < x + width + 2 && mouseY >= y && mouseY < y + height;
        return over ? mouseY + (int) Math.round(wanted) : -9999;
    }

    public void grab(int mouseX, int mouseY) {
        held = mouse(mouseX, mouseY) != -9999;
        moved = false;
        heldY = mouseY;
        heldAt = wanted;
    }

    public void drag(int mouseY) {
        if (Math.abs(mouseY - heldY) > 4) {
            moved = true;
        }
        if (held && moved) {
            wanted = Math.max(0, Math.min(most, heldAt + heldY - mouseY));
            at.set(wanted);
        }
    }

    public boolean drop() {
        boolean was = held && moved;
        held = false;
        moved = false;
        return was;
    }

    public boolean moves() {
        return most > 0;
    }

    public void wheel(int amount) {
        wanted = Math.max(0, Math.min(most, wanted - amount * 30));
    }

    public void show(int from, int tall) {
        wanted = Math.max(0, Math.min(most, Math.max(from + tall - height, Math.min(wanted, from))));
    }

    public void top() {
        wanted = 0;
        at.set(0);
    }
}
