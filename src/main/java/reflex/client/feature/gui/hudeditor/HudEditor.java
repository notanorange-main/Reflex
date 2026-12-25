/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.hudeditor;

import net.minecraft.client.gui.GuiScreen;
import reflex.client.config.Config;
import reflex.client.feature.gui.mainmenu.MainMenu;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;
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
    private final ModuleManager moduleManager;

    // The module being dragged, null when nothing is
    private Module dragging;

    // Where you grabbed it, so it doesnt jump to your mouse
    private int grabX;
    private int grabY;

    private final Animation show = Style.slide();
    private boolean open = true;

    public HudEditor(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        show.to(open ? 1 : 0);

        if (gone()) {
            mc.displayGuiScreen(null);
            return;
        }

        if (mc.theWorld == null) {
            MainMenu.drawWorld();
        }
        if (open) {
            MenuBlur.draw(1);
        } else {
            MenuBlur.fadeOut(1);
        }

        if (dragging != null) {
            // follow the mouse but stay on the screen
            dragging.x = Math.max(0, Math.min(mouseX - grabX, width - dragging.getWidth()));
            dragging.y = Math.max(0, Math.min(mouseY - grabY, height - dragging.getHeight()));
        }

        Fade.set(show.get());
        for (Module module : moduleManager.modules) {
            if (module.enabled && module.getWidth() > 0) {
                drawBox(module);
                module.draw();
            }
        }

        Words.centered("Drag to move", width / 2.0, height - 18, Fade.color(Palette.TEXT));
        Fade.set(1);
    }

    private void drawBox(Module module) {
        int x = module.x - 2;
        int y = module.y - 2;
        int w = module.getWidth() + 2 * 2;
        int h = module.getHeight() + 2 * 2;
        Rects.rounded(x, y, w, h, Style.ROUND,Fade.color(Palette.BOX));
        Rects.outline(x,y,w,h, Style.ROUND,0.5, Fade.color(Palette.EDGE));
    }

    protected void mouseClicked(int mouseX, int mouseY, int button) {
        // 0 is left click i think
        if (button != 0 || !open) {
            return;
        }

        for (Module module : moduleManager.modules) {
            if (module.enabled && mouseX >= module.x && mouseX < module.x + module.getWidth()
                    && mouseY >= module.y && mouseY < module.y + module.getHeight()) {
                dragging = module;
                grabX = mouseX - module.x;
                grabY = mouseY - module.y;
            }
        }
    }

    // Letting go drops it
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = null;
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