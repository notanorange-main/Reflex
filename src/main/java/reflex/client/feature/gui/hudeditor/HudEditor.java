/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.hudeditor;

import net.lax1dude.eaglercraft.v1_8.Mouse;
import net.lax1dude.eaglercraft.v1_8.internal.EnumCursorType;
import net.minecraft.client.gui.GuiScreen;
import reflex.client.config.Config;
import reflex.client.feature.gui.mainmenu.MainMenu;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;
import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.effect.MenuBlur;
import velour.base.motion.Animation;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

/**
 * The screen for dragging HUD stuff around
 */
public class HudEditor extends GuiScreen {
    private static final int PAD = 2;

    private final ModuleManager moduleManager;

    // The module being dragged, null when nothing is
    private Module dragging;

    // Where you grabbed it, so it doesnt jump to your mouse
    private int grabX;
    private int grabY;

    private final Snap across = new Snap();
    private final Snap down = new Snap();
    private final Anchors anchors = new Anchors();
    private final Animation[] glow;

    private final Animation hint = Style.slide();

    private final Animation show = Style.slide();
    private boolean open = true;

    public HudEditor(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
        glow = new Animation[moduleManager.modules.size()];
        for (int i = 0; i < glow.length; i++) {
            glow[i] = Style.slide();
        }
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        show.to(open ? 1 : 0);

        if (gone()) {
            mc.displayGuiScreen(null);
            return;
        }

        if (mc.theWorld == null) {
            MainMenu.drawWorld();
        } else if (open) {
            MenuBlur.draw(1);
        } else {
            MenuBlur.fadeOut(1);
        }

        for (Module module : moduleManager.modules) {
            if (module != dragging && shows(module)) {
                module.place(width, height);
            }
        }
        if (dragging != null) {
            // follow the mouse but stay on the screen
            drag(mouseX - grabX, mouseY - grabY);
        }

        double s = show.get();
        Fade.set(s);
        drawLines();

        Module hovered = dragging != null ? dragging : find(mouseX, mouseY);
        boolean any = false;
        for (int i = 0; i < glow.length; i++) {
            Module module = moduleManager.modules.get(i);
            glow[i].to(module == hovered ? 1 : 0);
            if (shows(module)) {
                any = true;
                drawBox(module, glow[i].get());
                module.draw();
            }
        }

        anchors.draw(hovered, PAD, width, height);

        hint.to(dragging == null && anchors.found() != 7 ? 1 : 0);
        Fade.set(s * hint.get());
        String text = any ? "Drag to move, right click to reset" : "Turn on a HUD mod to move it";
        Words.centered(text, width / 2.0, height - 18, Fade.color(Palette.TEXT));
        Fade.set(1);

        if (open && hovered != null) {
            Mouse.showCursor(EnumCursorType.HAND);
        }
    }

    private void drag(int x, int y) {
        across.start(x, dragging.getWidth(), width);
        down.start(y, dragging.getHeight(), height);
        for (Module module : moduleManager.modules) {
            if (module != dragging && shows(module)) {
                across.add(module.x, module.getWidth());
                down.add(module.y, module.getHeight());
            }
        }
        dragging.x = across.get();
        dragging.y = down.get();
        dragging.stick(Math.max(0, Anchors.near(dragging, width, height)), width, height);
    }

    private void drawLines() {
        double x = across.show(dragging != null);
        double y = down.show(dragging != null);
        Rects.fill(across.line() - 0.25, 0, 0.5, height, Colors.fade(Fade.color(Palette.TEXT), 0.6 * x));
        Rects.fill(0, down.line() - 0.25, width, 0.5, Colors.fade(Fade.color(Palette.TEXT), 0.6 * y));
    }

    private void drawBox(Module module, double lit) {
        int x = module.x - PAD;
        int y = module.y - PAD;
        int w = module.getWidth() + PAD * 2;
        int h = module.getHeight() + PAD * 2;

        Rects.rounded(x, y, w, h, Style.ROUND, Fade.color(Colors.mix(Palette.BOX, Palette.BOX_HOVER, lit)));
        Rects.outline(x, y, w, h, Style.ROUND, 0.5, Fade.color(Colors.mix(Palette.EDGE, Palette.ON, lit)));

        int wide = Words.width(module.name);
        double textX = Math.max(3, Math.min(x + 1, width - 3 - wide));
        double textY = y - 10;
        if (y < 13) {
            textX = x + w + 23 + wide < width ? x + w + 23 : x - 23 - wide;
            textY = y + h / 2.0 - 4;
        }
        Words.draw(module.name, textX, textY, Colors.fade(Fade.color(Palette.TEXT), lit));
    }

    private static boolean shows(Module module) {
        return module.enabled && module.getWidth() > 0;
    }

    private Module find(int mouseX, int mouseY) {
        Module found = null;
        for (Module module : moduleManager.modules) {
            if (shows(module) && mouseX >= module.x - PAD && mouseX < module.x + module.getWidth() + PAD
                    && mouseY >= module.y - PAD && mouseY < module.y + module.getHeight() + PAD) {
                found = module;
            }
        }
        return found;
    }

    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (!open || dragging != null) {
            return;
        }

        Module module = find(mouseX, mouseY);
        if (module == null) {
            return;
        }
        // 0 is left click i think
        if (button == 0) {
            dragging = module;
            grabX = mouseX - module.x;
            grabY = mouseY - module.y;
        } else if (button == 1) {
            module.goHome();
        }
    }

    // Letting go drops it
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (state == 0) {
            dragging = null;
        }
    }

    protected void keyTyped(char letter, int code) {
        if (code == 1) {
            open = false;
            dragging = null;
        }
    }

    public void onGuiClosed() {
        Config.save(moduleManager);
    }

    public boolean doesGuiPauseGame() {
        return false;
    }

    public boolean isOpen() {
        return open;
    }

    private boolean gone() {
        return !open && show.get() <= 0;
    }
}