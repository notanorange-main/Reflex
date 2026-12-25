/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.mainmenu;

import net.lax1dude.eaglercraft.v1_8.internal.PlatformRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MusicTicker;
import velour.base.color.Colors;
import velour.base.draw.Clip;
import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.font.Font;
import velour.base.motion.Clock;
import velour.base.motion.Numbers;
import velour.base.svg.Svg;

public class Intro {
    private static final double REFLEX_IN = 0.75;
    private static final double REFLEX_HOLD = 1.5;
    private static final double SHRINK = 1.05;
    private static final double MENU_FADE = 0.9;

    private static final double DROP = REFLEX_IN + 0.9 + REFLEX_HOLD;
    private static final double BAR = DROP + 0.6;
    private static final double FILL = BAR + 0.75;
    private static final double FULL = FILL;
    private static final double HOME = FULL + 0.5;
    private static final double MENU = HOME + 0.7;

    private static final String FIRST = "Press any key to start";
    private static final String NAME = "Reflex";

    private static final Font FONT = new Font("inter", 18, 6.55);
    private static final int WHITE = 0xFFFFFFFF;
    private static final int LOTUS = 0xD9FFFFFF;
    private static final double BIG = 125;
    private static final double SMALL = 46.5;

    private final Svg big = new Svg("lotus", false);
    private final Svg small = new Svg("lotus", false);

    private boolean loaded;
    private boolean rush;
    private double last;
    private double open;
    private double pressed = -1;
    private double spin;
    private double moving;
    private double full;
    private double goal;
    private boolean ready;
    private boolean page;
    private int under;

    public void tick() {
        if (!loaded) {
            loaded = true;
            last = Clock.now();
            return;
        }

        double now = Clock.now();
        double passed = Math.min(0.05, (now - last) / 1000);
        last = now;
        open += passed;
        if (pressed >= 0) {
            pressed += page ? 0 : passed * (rush && pressed < HOME ? 7 : 1);
            if (full < 1 && pressed >= FILL) {
                pressed = FILL;
                bar(passed);
            }
            moving += passed;
            spin += passed * Math.min(1, moving / 0.15) * (1 + 3 * Math.exp(-moving / 0.8));
        }
        if (page && PlatformRuntime.isPageDone()) {
            pressed = FILL;
            spin = PlatformRuntime.getPageSpin();
            if (++under > 3) {
                page = false;
                Minecraft.getMinecraft().func_181535_r().func_181558_a(MusicTicker.MusicType.MENU);
                PlatformRuntime.hideLaunchScreen();
            }
        }
    }

    public void onPage() {
        page = true;
        open = 10;
        pressed = FILL;
        moving = 10;
        full = 1;
    }

    private void bar(double passed) {
        double left = goal - full;
        full += Math.min(left, Math.max(left * (1 - Math.exp(-passed / 0.2)), passed * 0.15));
        if (ready && full > 0.995) {
            full = 1;
        }
    }

    public void fill(double amount) {
        goal = Math.max(goal, amount);
    }

    public void loaded() {
        ready = true;
        goal = 1;
    }

    public boolean atBar() {
        return pressed >= FILL;
    }

    public void press() {
        if (page) {
            return;
        }
        if (pressed >= 0) {
            rush |= pressed > 0.5;
        } else if (open > 0.9) {
            pressed = 0;
            Minecraft.getMinecraft().func_181535_r().func_181558_a(MusicTicker.MusicType.MENU);
        }
    }

    public boolean waiting() {
        return pressed < 0 || page;
    }

    public boolean done() {
        return pressed > MENU + 0.3;
    }

    public double turn() {
        return 36 + spin * 1.5;
    }

    public double clear() {
        return smooth(part(pressed, HOME, SHRINK));
    }

    public double menu() {
        return smooth(part(pressed, MENU, MENU_FADE));
    }

    public void draw(int width, int height, double see) {
        double home = clear();
        double y = -17 * out(part(open, 0.4, 0.9)) + 7 * smooth(part(pressed, DROP + 0.15, 1));
        y += (-33.35 - y) * home;
        double scale = 1 + (SMALL / BIG - 1) * home;
        flower(width / 2, height / 2.0 + y, scale, see);

        if (pressed < HOME) {
            double line = height / 2.0 + y + 37.5 * scale;
            words(width, height, line);
            bar(width, line + 24);
        }
    }

    private void flower(double x, double y, double scale, double see) {
        int color = Colors.fade(LOTUS, see);
        if (scale * BIG <= SMALL + 0.01) {
            small.draw(x - SMALL / 2, y - SMALL / 2, SMALL, color);
            return;
        }
        Transform.push();
        Transform.move(x, y);
        Transform.scale(0, 0, scale);
        big.draw(-BIG / 2, -BIG / 2, BIG, color);
        Transform.pop();
    }

    private void words(int width, int height, double line) {
        if (pressed < 0) {
            double glow = 1 - part(open, 1.4, 0.4) * (0.16 - 0.16 * Math.cos((open - 1.4) * 3.2));
            word(FIRST, width, height, line, out(part(open, 0.5, 0.9)), 0, glow);
        } else if (pressed < REFLEX_IN) {
            word(FIRST, width, height, line, 1, part(pressed, 0, 0.7), 1);
        } else if (pressed < DROP + 0.85) {
            word(NAME, width, height, line, out(part(pressed, REFLEX_IN, 0.9)), part(pressed, DROP, 0.85), 1);
        }
    }

    private void word(String text, int width, int height, double line, double in, double drop, double see) {
        double x = width / 2 - FONT.width(text) / 2.0;
        double y = line + 21 - 29 * (1 - in) + height * 0.62 * drop * drop * drop;
        double alpha = Math.min(1, in * 1.1) * see;

        if (in >= 1 || drop > 0) {
            FONT.draw(text, x, y, Colors.fade(WHITE, alpha));
            return;
        }

        int px = Minecraft.getMinecraft().scaledResolution.getScaleFactor();
        int from = (int) Math.round((line + 1) * px);
        int to = from + 8 * px;
        for (int at = from; at < to; at++) {
            Clip.start(0, (double) at / px, width, 1.0 / px);
            FONT.draw(text, x, y, Colors.fade(WHITE, alpha * (at - from) / (to - from)));
        }
        Clip.start(0, (double) to / px, width, height);
        FONT.draw(text, x, y, Colors.fade(WHITE, alpha));
        Clip.stop();
    }

    private void bar(int width, double y) {
        double size = pressed <= FULL ? out(part(pressed, BAR, 0.75)) : 1 - smooth(part(pressed, FULL + 0.2, 0.5));
        if (size <= 0) {
            return;
        }
        double wide = Math.min(280, width * 0.84) * size;
        double x = width / 2 - wide / 2;
        double see = Math.min(1, size * 4);
        Rects.rounded(x, y, wide, 3, 1.5, Colors.fade(WHITE, 0.24 * see));
        Rects.rounded(x, y, wide * full, 3, 1.5, Colors.fade(WHITE, 0.92 * see));
    }

    static double part(double time, double from, double takes) {
        return Numbers.clamp((time - from) / takes);
    }

    static double out(double t) {
        return 1 - Math.pow(1 - t, 4);
    }

    static double smooth(double t) {
        return t * t * t * (t * (t * 6 - 15) + 10);
    }
}
