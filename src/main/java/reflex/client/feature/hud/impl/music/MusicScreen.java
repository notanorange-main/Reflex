/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.music;

import java.io.IOException;

import net.lax1dude.eaglercraft.v1_8.Mouse;
import net.lax1dude.eaglercraft.v1_8.internal.KeyboardConstants;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformMusic;
import net.minecraft.client.gui.GuiScreen;
import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.draw.Text;
import velour.base.svg.Svg;
import velour.v1.theme.Palette;
import velour.v1.theme.Style;
import velour.v1.ui.Button;
import velour.v1.ui.Scroll;

/**
 * press m, all ur songs are here
 */
public class MusicScreen extends GuiScreen {
    private static final int WIDE = 200;
    private static final int TALL = 160;
    private static final int ROW = 18;

    private static final Svg REMOVE = new Svg("x", false);

    private final MusicModule music;
    private final Button add = new Button("Add songs", true);
    private final Scroll list = new Scroll();

    public MusicScreen(MusicModule music) {
        this.music = music;
    }

    // next to the player if it fits
    private int left() {
        return Math.min(Math.max((width - WIDE) / 2, music.x + MusicCard.WIDTH + 8), width - WIDE - 4);
    }

    private int top() {
        return (height - TALL) / 2;
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int x = left();
        int y = top();
        Rects.rounded(x, y, WIDE, TALL, Style.ROUND, Colors.fade(Palette.BAR, 0.9));
        if (!PlatformMusic.supported()) {
            Text.centered("Music only works in the web version", x + WIDE / 2, y + 74, Palette.TEXT);
            return;
        }

        int count = PlatformMusic.count();
        Text.draw("Music", x + 10, y + 11, Palette.TEXT);
        add.draw(x + WIDE - 76, y + 6, 70, mouseX, mouseY);
        if (count == 0) {
            Text.centered("Add some mp3s off ur pc", x + WIDE / 2, y + 86, Palette.QUIET);
        }

        list.begin(x + 6, y + 32, WIDE - 16, TALL - 38, count * ROW);
        int listY = list.mouse(mouseX, mouseY);
        for (int i = 0; i < count; i++) {
            row(i, x + 6, y + 32 + i * ROW, mouseX, listY);
        }
        list.end();
        music.draw(mouseX, mouseY);
    }

    private void row(int index, int x, int y, int mouseX, int mouseY) {
        boolean on = index == PlatformMusic.index();
        boolean hover = mouseX >= x && mouseX < x + WIDE - 16 && mouseY >= y && mouseY < y + ROW - 2;
        if (on || hover) {
            Rects.rounded(x, y, WIDE - 16, ROW - 2, Style.ROUND, hover ? Palette.ROW_HOVER : Palette.ROW);
        }

        String name = MusicCard.fit(PlatformMusic.name(index), WIDE - 42);
        Text.draw(name, x + 6, y + 4, on ? Palette.WINE_HOVER : Palette.TEXT);
        if (hover) {
            REMOVE.draw(x + WIDE - 29, y + 4, 8, onRemove(x, mouseX) ? Palette.WINE_HOVER : Palette.QUIET);
        }
    }

    private static boolean onRemove(int x, int mouseX) {
        return mouseX >= x + WIDE - 34;
    }

    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0 || !PlatformMusic.supported() || music.card.click(mouseX, mouseY)) {
            return;
        }
        if (add.click(mouseX, mouseY)) {
            PlatformMusic.add();
            return;
        }

        int x = left() + 6;
        int inside = list.mouse(mouseX, mouseY) - top() - 32;
        int index = inside / ROW;
        if (inside < 0 || index >= PlatformMusic.count() || mouseX < x || mouseX >= x + WIDE - 16) {
            return;
        }
        if (onRemove(x, mouseX)) {
            PlatformMusic.remove(index);
        } else {
            PlatformMusic.play(index);
        }
    }

    //scroll wheel
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();

        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            list.wheel(wheel > 0 ? 1 : -1);
        }
    }

    protected void keyTyped(char letter, int code) {
        // esc or M again
        if (code == 1 || code == KeyboardConstants.KEY_M) {
            mc.displayGuiScreen(null);
        }
    }

    public boolean doesGuiPauseGame() {
        return false;
    }
}
