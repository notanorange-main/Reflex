/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.hudeditor;

import reflex.client.feature.gui.settings.SettingList;
import reflex.client.feature.module.Module;
import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.motion.Animation;
import velour.base.svg.Svg;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;
import velour.v2.ui.Scroll;
import velour.v2.ui.Spot;

public class Sidebar {
    public static final int WIDTH = 132;
    private static final Svg CLOSE = new Svg("x", false);

    private final Animation show = Style.slide();
    private final Scroll list = new Scroll();
    private final Spot shut = new Spot();

    private Module module;
    private SettingList settings;
    private boolean open;
    private boolean grabbed;
    private int left;
    private int height;

    public void open(Module module) {
        this.module = module;
        settings = new SettingList(module.settings);
        list.top();
        open = true;
    }

    public void close() {
        if (open) {
            settings.stop();
        }
        open = false;
    }

    public boolean isOpen() {
        return open;
    }

    public Module module() {
        return module;
    }

    public double shown() {
        return show.get();
    }

    public void draw(int screenWidth, int screenHeight, int mouseX, int mouseY) {
        show.to(open ? 1 : 0);
        double s = show.get();
        left = screenWidth - WIDTH - 4;
        height = screenHeight - 8;
        if (s <= 0) {
            return;
        }

        Transform.push();
        Transform.move((WIDTH + 8) * (1 - s), 0);
        Rects.rounded(left, 4, WIDTH, height, Style.PANEL_ROUND, Fade.color(Palette.PANEL));
        Words.big(module.name, left + 7, 10.6, Fade.color(Palette.TEXT));
        shut.set(left + WIDTH - 21, 8, 14, 14);
        Rects.rounded(left + WIDTH - 21, 8, 14, 14, Style.ROUND,
                Fade.color(shut.has(mouseX, mouseY) ? 0x3DFFFFFF : Palette.PANEL));
        CLOSE.middle(left + WIDTH - 14, 15, 8, Fade.color(Palette.TEXT));

        list.begin(left + 5, 28, WIDTH - 10, height - 28, (int) Math.round(settings.boxedHeight()));
        settings.drawBoxed(left + 5, 28, WIDTH - 10, mouseX, list.mouse(mouseX, mouseY));
        list.end();
        Transform.pop();
    }

    public boolean has(int mouseX, int mouseY) {
        return open && mouseX >= left && mouseX < left + WIDTH && mouseY >= 4 && mouseY < height + 4;
    }

    public void press(int mouseX, int mouseY) {
        int y = list.mouse(mouseX, mouseY);
        grabbed = y != -9999 && settings.grab(mouseX, y);
        if (!grabbed) {
            list.grab(mouseX, mouseY);
        }
    }

    public void drag(int mouseY) {
        if (!grabbed) {
            list.drag(mouseY);
        }
    }

    public void release(int mouseX, int mouseY) {
        boolean moved = list.drop();
        if (grabbed) {
            settings.release();
            grabbed = false;
        } else if (!moved && shut.has(mouseX, mouseY)) {
            close();
        } else if (!moved) {
            settings.click(mouseX, list.mouse(mouseX, mouseY));
        }
    }

    public void wheel(int amount) {
        list.wheel(amount);
    }

    public boolean key(char letter, int code) {
        return open && settings.key(letter, code);
    }
}
