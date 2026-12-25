/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.music;

import net.lax1dude.eaglercraft.v1_8.internal.PlatformMusic;
import velour.base.draw.Circles;
import velour.base.draw.Rects;
import velour.base.motion.Follow;
import velour.base.motion.Numbers;
import velour.base.svg.Svg;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

/**
 * the song + the buttons
 */
public class MusicCard {
    public static final int WIDTH = 150;
    public static final int HEIGHT = 58;

    private static final Svg PLAY = new Svg("play", false);
    private static final Svg PAUSE = new Svg("pause", false);
    private static final Svg BACK = new Svg("skip-back", false);
    private static final Svg NEXT = new Svg("skip-forward", false);

    private final Follow bar = Style.chase();
    private int x;
    private int y;

    public void draw(int x, int y, int background, int mouseX, int mouseY) {
        this.x = x;
        this.y = y;

        Rects.rounded(x, y, WIDTH, HEIGHT, Style.ROUND, background);
        Words.draw(fit(title(), WIDTH - 12), x + 6, y + 6, Palette.TEXT);
        Words.draw(fit(artist(), WIDTH - 12), x + 6, y + 18, Palette.QUIET);

        double length = PlatformMusic.length();
        double time = PlatformMusic.time();
        bar.to(length > 0 ? Numbers.clamp(time / length) : 0);
        double done = (WIDTH - 12) * bar.get();
        Rects.rounded(x + 6, y + 32, WIDTH - 12, 2, 1, Palette.BOX_HOVER);
        Rects.rounded(x + 6, y + 32, done, 2, 1, Palette.TEXT);
        Circles.fill(x + 6 + done, y + 33, 2.5, Palette.TEXT);

        Words.draw(clock(time), x + 6, y + 43, Palette.QUIET);
        Words.right(clock(length), x + WIDTH - 6, y + 43, Palette.QUIET);
        button(BACK, -22, mouseX, mouseY);
        button(PlatformMusic.playing() ? PAUSE : PLAY, 0, mouseX, mouseY);
        button(NEXT, 22, mouseX, mouseY);
    }

    public boolean click(int mouseX, int mouseY) {
        if (near(-22, mouseX, mouseY)) {
            if (PlatformMusic.time() > 3) {
                PlatformMusic.seek(0);
            } else {
                PlatformMusic.play(PlatformMusic.index() - 1);
            }
        } else if (near(0, mouseX, mouseY)) {
            PlatformMusic.pause(PlatformMusic.playing());
        } else if (near(22, mouseX, mouseY)) {
            PlatformMusic.play(PlatformMusic.index() + 1);
        } else if (mouseX >= x && mouseX < x + WIDTH && Math.abs(mouseY - y - 33) <= 4) {
            PlatformMusic.seek(Numbers.clamp((mouseX - x - 6) / (WIDTH - 12.0)) * PlatformMusic.length());
        } else {
            return false;
        }
        return true;
    }

    public static void small(int x, int y) {
        BACK.draw(x + 5, y + 4, 14, Palette.TEXT);
        PLAY.draw(x + 25, y + 4, 14, Palette.TEXT);
        NEXT.draw(x + 45, y + 4, 14, Palette.TEXT);
        Rects.rounded(x + 2, y + 27, 60, 3, 1.5, Palette.BOX_HOVER);
        Rects.rounded(x + 2, y + 27, 22, 3, 1.5, Palette.TEXT);
        Circles.fill(x + 24, y + 28.5, 3, Palette.TEXT);
    }

    private void button(Svg icon, int side, int mouseX, int mouseY) {
        int color = near(side, mouseX, mouseY) ? 0xFFFFFFFF : 0xE0F2F2F2;
        icon.draw(x + WIDTH / 2 + side - 5, y + 42, 10, color);
    }

    private boolean near(int side, int mouseX, int mouseY) {
        return Math.abs(mouseX - x - WIDTH / 2 - side) <= 9 && Math.abs(mouseY - y - 47) <= 9;
    }

    private static String title() {
        if (PlatformMusic.count() == 0) {
            return "No songs yet";
        }
        String name = PlatformMusic.name(PlatformMusic.index());
        int dash = name.indexOf(" - ");
        return dash < 0 ? name : name.substring(dash + 3);
    }

    private static String artist() {
        if (PlatformMusic.count() == 0) {
            return "Press M to add some";
        }
        if (PlatformMusic.broken()) {
            return "Cant play this file";
        }
        String name = PlatformMusic.name(PlatformMusic.index());
        int dash = name.indexOf(" - ");
        return dash < 0 ? "" : name.substring(0, dash);
    }

    public static String fit(String text, int room) {
        if (Words.width(text) <= room) {
            return text;
        }
        String shown = text;
        while (!shown.isEmpty() && Words.width(shown + "...") > room) {
            shown = shown.substring(0, shown.length() - 1);
        }
        return shown + "...";
    }

    private static String clock(double seconds) {
        int all = (int) seconds;
        int rest = all % 60;
        return all / 60 + (rest < 10 ? ":0" : ":") + rest;
    }
}
