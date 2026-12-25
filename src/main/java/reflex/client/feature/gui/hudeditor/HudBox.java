/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.hudeditor;

import reflex.client.feature.module.Module;
import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.motion.Animation;
import velour.base.svg.Svg;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

public class HudBox {
    public static final int PAD = 2;
    public static final int NOTHING = 0;
    public static final int GEAR = 1;
    public static final int CLOSE = 2;

    private static final int EACH = 13;
    private static final double GRIP = 5;
    private static final Svg GEAR_ICON = new Svg("settings", false);
    private static final Svg CLOSE_ICON = new Svg("x", false);

    public final Module module;
    public final Animation show = Style.slide();
    private final Animation glow = Style.slide();
    private final Animation buttons = Style.slide();

    private boolean flat;
    private boolean onLeft;
    private int buttonsX;
    private double buttonsY;
    private int buttonsWide;

    private double viewX;
    private double viewY;
    private double zoom = 1;

    public HudBox(Module module) {
        this.module = module;
    }

    public boolean here() {
        return module.enabled && module.getWidth() > 0;
    }

    public void look(double focus, int roomX, int roomY) {
        viewX = module.x;
        viewY = module.y;
        zoom = 1;
        if (focus <= 0) {
            return;
        }
        double best = Math.min(roomX * 0.6 / module.getWidth(), roomY * 0.55 / module.getHeight());
        double full = Math.max(1, Math.min(2.5, best));
        full = Math.min(full, Math.min(roomX * 0.9 / module.wide(), roomY * 0.88 / module.tall()));
        zoom = 1 + (full - 1) * focus;
        viewX += ((roomX - module.wide() * full) / 2 - module.x) * focus;
        viewY += ((roomY - module.tall() * full) / 2 - module.y) * focus;
    }

    public boolean has(int mouseX, int mouseY) {
        return mouseX >= viewX - PAD * zoom && mouseX < viewX + (module.wide() + PAD) * zoom
                && mouseY >= viewY - PAD * zoom && mouseY < viewY + (module.tall() + PAD) * zoom;
    }

    public void draw(double alpha, boolean lit) {
        glow.to(lit ? 1 : 0);
        double before = Fade.get();
        Fade.set(before * alpha);

        Transform.push();
        Transform.move(viewX, viewY);
        Transform.scale(0, 0, zoom);
        Transform.move(-module.x, -module.y);
        Rects.rounded(module.x - PAD, module.y - PAD, module.wide() + PAD * 2, module.tall() + PAD * 2, Style.ROUND,
                Fade.color(Colors.mix(Palette.PANEL, 0x3DFFFFFF, glow.get())));
        if (Fade.get() > 0.4) {
            module.render();
        }
        Transform.pop();
        Fade.set(before);
    }

    public void drawGrip(double alpha, int width, int height) {
        double size = gripSize();
        Rects.rounded(gripX(width), gripY(height), size, size, size * 0.3,
                Colors.fade(Fade.color(Colors.mix(0xA6FFFFFF, 0xFFFFFFFF, glow.get())), alpha));
    }

    private double gripSize() {
        return GRIP * Math.sqrt(zoom);
    }

    private double gripX(int width) {
        double size = gripSize();
        return Math.min(viewX + (module.wide() + PAD) * zoom - size / 2, width - size);
    }

    private double gripY(int height) {
        double size = gripSize();
        return Math.min(viewY + (module.tall() + PAD) * zoom - size / 2, height - size);
    }

    public boolean onGrip(int mouseX, int mouseY, int width, int height, int slop) {
        double size = gripSize();
        double x = gripX(width);
        double y = gripY(height);
        return mouseX >= x - 1 && mouseX < x + size + slop && mouseY >= y - 1 && mouseY < y + size + slop;
    }

    public double middleX() {
        return viewX + module.wide() * zoom / 2;
    }

    public double middleY() {
        return viewY + module.tall() * zoom / 2;
    }

    public double top() {
        return viewY - PAD * zoom;
    }

    public void findButtons() {
        int x = module.x - PAD;
        int y = module.y - PAD;
        int w = module.wide() + PAD * 2;
        int h = module.tall() + PAD * 2;
        flat = h < EACH * 2;
        buttonsWide = flat ? EACH * 2 : EACH;
        onLeft = x - 3 - buttonsWide >= 1;
        buttonsX = onLeft ? x - 3 - buttonsWide : x + w + 5;
        buttonsY = y + (h - (flat ? EACH : EACH * 2)) / 2.0;
    }

    public void drawButtons(boolean on, int over) {
        buttons.to(on ? 1 : 0);
        double s = buttons.get();
        if (s <= 0) {
            return;
        }
        button(GEAR_ICON, buttonsX, buttonsY, s, over == GEAR);
        button(CLOSE_ICON, flat ? buttonsX + EACH : buttonsX, flat ? buttonsY : buttonsY + EACH, s, over == CLOSE);
    }

    private static void button(Svg icon, double x, double y, double s, boolean over) {
        Rects.rounded(x + 1, y + 1, EACH - 2, EACH - 2, Style.ROUND,
                Colors.fade(Fade.color(over ? 0x3DFFFFFF : Palette.PANEL), s));
        icon.middle(x + EACH / 2.0, y + EACH / 2.0, 7, Colors.fade(Fade.color(Palette.TEXT), s));
    }

    public int button(int mouseX, int mouseY, int slop) {
        double bottom = buttonsY + (flat ? EACH : EACH * 2);
        if (mouseX < buttonsX - (onLeft ? slop : 1) || mouseX >= buttonsX + buttonsWide + (onLeft ? 1 : slop)
                || mouseY < buttonsY - slop || mouseY >= bottom + slop) {
            return NOTHING;
        }
        boolean first = flat ? mouseX < buttonsX + EACH : mouseY < buttonsY + EACH;
        return first ? GEAR : CLOSE;
    }

    public boolean near(int mouseX, int mouseY, int slop) {
        int left = Math.min(module.x - PAD, buttonsX) - slop;
        int right = Math.max(module.x + module.wide() + PAD, buttonsX + buttonsWide) + slop;
        return mouseX >= left && mouseX < right && mouseY >= module.y - PAD - slop
                && mouseY < module.y + module.tall() + PAD + slop;
    }

    public void drawName(String name, double alpha, boolean dragging, int width) {
        int x = module.x - PAD;
        int y = module.y - PAD;
        int w = module.wide() + PAD * 2;
        int wide = Words.width(name);
        double textX = Math.max(3, Math.min(x + 1, width - 3 - wide));
        double textY = y - 10;
        if (y < 13) {
            int away = dragging ? 23 : onLeft ? 6 : buttonsWide + 9;
            textX = x + w + away + wide < width ? x + w + away : x - (dragging ? 23 : buttonsWide + 9) - wide;
            textY = y + (module.tall() + PAD * 2) / 2.0 - 3.3;
        }
        Words.draw(name, textX, textY, Colors.fade(Fade.color(Palette.TEXT), alpha * glow.get()));
    }

    public double lit() {
        return glow.get();
    }
}
