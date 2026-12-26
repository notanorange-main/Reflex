/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.mainmenu;

import java.util.ArrayList;
import java.util.List;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import velour.base.color.Colors;
import velour.base.draw.Clip;
import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.font.Font;
import velour.base.motion.Animation;
import velour.base.motion.Clock;
import velour.base.motion.Easing;
import velour.base.motion.Follow;
import velour.base.motion.Numbers;
import velour.base.svg.Svg;
import velour.v2.theme.Style;

public class WhatsNew {
    private static final String TITLE = "What's new";
    private static final Font FONT = new Font("inter", 8, 2.91);
    private static final Font DATE = new Font("inter", 7, 2.55);
    private static final Font BIG = new Font("inter", 12, 4.37);
    private static final int WHITE = 0xFFFFFFFF;

    private static final double WIDE = 250;
    private static final double TALL = 200;
    private static final double TOP = 32;
    private static final double LIST = 166;
    private static final double ROW = 15;

    private final Svg x = new Svg("x", false);
    private final Animation close = Style.slide();
    private final Follow scroll = Style.chase();
    private final String[] lines;
    private final double[] spots;
    private double tall = 0;

    private boolean open;
    private double time;
    private double last;
    private double wanted;
    private boolean dragging;
    private int dragY;

    private double fromX = 4;
    private double fromY = 6;
    private double left;
    private double top;

    public WhatsNew() {
        String text = EagRuntime.getResourceString("/assets/reflex/whatsnew.txt");
        List<String> all = new ArrayList<String>();
        if (text != null) {
            for (String line : text.replace("\r", "").trim().split("\n+")) {
                wrap(line, all);
            }
        }
        lines = all.toArray(new String[0]);
        spots = new double[lines.length];
        for (int i = 0; i < lines.length; i++) {
            if (date(lines[i])) {
                tall += i == 0 ? 6 : 12;
            }
            if (lines[i].startsWith("  ")) {
                tall -= 4;
            }
            spots[i] = tall;
            tall += date(lines[i]) ? 13 : ROW;
        }
        tall += 12;
    }

    private static void wrap(String line, List<String> all) {
        if (date(line)) {
            all.add(line);
            return;
        }
        String start = line.substring(0, 2);
        String row = "";
        for (String word : line.substring(2).split(" ")) {
            String next = row.length() == 0 ? word : row + " " + word;
            if (row.length() > 0 && FONT.width(next) > WIDE - 38) {
                all.add(start + row);
                start = "  ";
                next = word;
            }
            row = next;
        }
        all.add(start + row);
    }

    private static boolean date(String line) {
        return line.length() < 2 || line.charAt(1) != ' ' || "+-/ ".indexOf(line.charAt(0)) < 0;
    }

    public static int width() {
        return FONT.width(TITLE) + 8;
    }

    public static void drawButton(double see) {
        FONT.draw(TITLE, 8, 14, Colors.fade(WHITE, see));
    }

    public void from(double x, double y) {
        fromX = x;
        fromY = y;
    }

    public void show(boolean on) {
        if (on && !open) {
            wanted = 0;
            scroll.set(0);
        }
        open = on;
        dragging = false;
    }

    public boolean isOpen() {
        return open;
    }

    public boolean showing() {
        return time > 0;
    }

    public void tick() {
        double now = Clock.now();
        double passed = Math.min(0.05, (now - last) / 1000);
        last = now;
        time = Numbers.clamp(time + (open ? passed / 0.7 : -passed / 0.45));
    }

    public double gone() {
        return Intro.smooth(Intro.part(time, 0, 0.42));
    }

    public double dim() {
        return Easing.IN_OUT.apply(time);
    }

    public void draw(int width, int height, int mouseX, int mouseY) {
        if (time <= 0) {
            return;
        }

        double a = Easing.IN_OUT.apply(Numbers.clamp(time / 0.72));
        double b = Easing.IN_OUT.apply(Numbers.clamp((time - 0.08) / 0.72));
        double see = Numbers.clamp(time * 5);
        left = mix(fromX, (width - WIDE) / 2.0, a);
        top = mix(fromY, (height - TALL) / 2.0, b);
        double w = mix(width(), WIDE, a);
        double h = mix(16, TALL, b);

        Rects.rounded(left, top, w, h, mix(3, 6, b), Colors.fade(WHITE, 0.14 * see));
        title(left + mix(4, 12, a), top + mix(8, 16, b), mix(8, 12, b));
        list(w, h);

        double cross = Intro.part(time, 0.62, 0.25);
        close.to(overClose(mouseX, mouseY) ? 1 : 0);
        Rects.rounded(left + w - 24, top + 8, 16, 16, 3, Colors.fade(WHITE, (0.14 + 0.1 * close.get()) * cross));
        x.draw(left + w - 21, top + 11, 10, Colors.fade(WHITE, cross));
    }

    private void title(double x, double y, double size) {
        if (size <= 8 || size >= 12) {
            (size <= 8 ? FONT : BIG).draw(TITLE, x, y, WHITE);
            return;
        }
        Transform.push();
        Transform.move(x, y);
        Transform.scale(0, 0, size / 12);
        BIG.draw(TITLE, 0, 0, WHITE);
        Transform.pop();
    }

    private void list(double w, double h) {
        if (time < 0.45) {
            return;
        }
        scroll.to(wanted);
        double at = scroll.get();
        double y = top + TOP;
        double shows = Math.min(LIST, h - TOP);
        if (shows <= 0) {
            return;
        }

        Clip.start(left, y, w, shows);
        for (int i = 0; i < lines.length; i++) {
            double spot = spots[i] + 5 - at;
            if (spot < -8 || spot > LIST + 8) {
                continue;
            }
            double in = Intro.out(Intro.part(time, 0.45 + Math.min(i, 12) * 0.025, 0.25));
            double see = in * Numbers.clamp(spot / 6) * Numbers.clamp((LIST - spot) / 14);
            row(i, left + 12, y + spot + 6 * (1 - in), see);
        }
        Clip.stop();

        double most = most();
        if (most > 0) {
            double size = LIST * LIST / tall;
            double see = 0.3 * Intro.part(time, 0.8, 0.2);
            Rects.rounded(left + w - 5, y + (LIST - 8 - size) * at / most, 2, size, 1, Colors.fade(WHITE, see));
        }
    }

    private void row(int i, double x, double y, double see) {
        if (date(lines[i])) {
            DATE.draw(lines[i], x, y, Colors.fade(WHITE, 0.65 * see));
            return;
        }
        if (lines[i].charAt(0) != ' ') {
            FONT.draw("[" + lines[i].charAt(0) + "]", x, y, Colors.fade(WHITE, 0.6 * see));
        }
        FONT.draw(lines[i].substring(2), x + 14, y, Colors.fade(WHITE, see));
    }

    public void click(int mouseX, int mouseY, int button) {
        boolean inside = mouseX >= left && mouseX < left + WIDE && mouseY >= top && mouseY < top + TALL;
        dragging = inside && mouseY >= top + TOP;
        dragY = mouseY;
        if (button == 0 && (!inside || overClose(mouseX, mouseY))) {
            show(false);
        }
    }

    public void drag(int mouseY) {
        if (dragging) {
            move(dragY - mouseY);
            dragY = mouseY;
        }
    }

    public void move(double amount) {
        wanted = Math.max(0, Math.min(most(), wanted + amount));
    }

    private double most() {
        return Math.max(0, tall - LIST);
    }

    public boolean overClose(int mouseX, int mouseY) {
        double x = left + WIDE - 24;
        return mouseX >= x && mouseX < x + 16 && mouseY >= top + 8 && mouseY < top + 24;
    }

    private static double mix(double from, double to, double t) {
        return from + (to - from) * t;
    }
}
