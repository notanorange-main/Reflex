/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.clickgui;

import net.minecraft.client.gui.GuiScreen;
import reflex.client.config.Config;
import reflex.client.feature.gui.hudeditor.HudEditor;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;
import reflex.client.feature.module.Setting;
import velour.draw.Rects;
import velour.draw.Text;
import velour.draw.Transform;
import velour.effect.MenuBlur;
import velour.motion.Animation;
import velour.theme.Fade;
import velour.theme.Palette;
import velour.theme.Style;
import velour.ui.Button;
import velour.ui.Choice;
import velour.ui.ModRow;
import velour.ui.Panel;

/**
 * The menu for turning modules on and off
 */
public class ClickGui extends GuiScreen {
    private static final int LIST = 118;
    private static final int EACH = 20;

    private final ModuleManager moduleManager;

    private Panel panel;
    private int panelWidth;
    private int panelHeight;

    private ModRow[] rows;
    private Choice[] choices;
    private int picked = 0;

    private final Button editHud = new Button("Edit HUD", false);
    private final Animation highlight = Style.slide();
    private final Animation slideIn = Style.slide();

    public ClickGui(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
        slideIn.set(1);
    }

    public void initGui() {
        panelWidth = Math.min(340, width - 12);
        panelHeight = Math.max(180, moduleManager.modules.size() * EACH + 66);
        panel = new Panel("Mods", panelWidth, panelHeight);

        rows = new ModRow[moduleManager.modules.size()];
        for (int i = 0; i < rows.length; i++) {
            Module module = moduleManager.modules.get(i);
            rows[i] = new ModRow(module.name, module.enabled);
        }

        pick(picked);
    }

    private void pick(int index) {
        picked = index;

        Module module = moduleManager.modules.get(index);
        choices = new Choice[module.settings.size()];
        for (int i = 0; i < choices.length; i++) {
            Setting setting = module.settings.get(i);
            choices[i] = new Choice(setting.name, setting.options, setting.index);
        }
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (panel.gone()) {
            mc.displayGuiScreen(null);
            return;
        }

        if (panel.isOpen()) {
            MenuBlur.draw(1);
        } else {
            MenuBlur.fadeOut(1);
        }

        int x = (width - panelWidth) / 2;
        int y = (height - panelHeight) / 2;

        panel.begin(x, y);
        drawMods(x + 10, y + 28, mouseX, mouseY);
        editHud.draw(x + 10, y + panelHeight - 30, LIST, mouseX, mouseY);
        Rects.fill(x + LIST + 20, y + 10, 1, panelHeight - 20, Fade.color(Palette.EDGE));
        drawSettings(x + LIST + 32, y + 11, panelWidth - LIST - 42);
        panel.end();
    }

    private void drawMods(int x, int y, int mouseX, int mouseY) {
        highlight.to(picked);
        Rects.rounded(x, y + highlight.get() * EACH, LIST, ModRow.HEIGHT, Style.ROUND, Fade.color(Palette.ROW_HOVER));

        for (int i = 0; i < rows.length; i++) {
            rows[i].draw(x, y + i * EACH, LIST, mouseX, mouseY);
        }
    }

    private void drawSettings(int x, int y, int width) {
        slideIn.to(1);
        double s = slideIn.get();
        double before = Fade.get();

        Fade.set(before * s);
        Transform.push();
        Transform.move(8 * (1 - s), 0);

        Text.draw(moduleManager.modules.get(picked).name, x, y, Fade.color(Palette.TEXT));
        if (choices.length == 0) {
            Text.draw("No settings", x, y + 17, Fade.color(Palette.QUIET));
        }
        for (int i = 0; i < choices.length; i++) {
            choices[i].draw(x, y + 17 + i * (Choice.HEIGHT + 6), width);
        }

        Transform.pop();
        Fade.set(before);
    }

    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0 || !panel.isOpen()) {
            return;
        }

        if (editHud.click(mouseX, mouseY)) {
            mc.displayGuiScreen(new HudEditor(moduleManager));
            return;
        }

        Module module = moduleManager.modules.get(picked);
        for (int i = 0; i < choices.length; i++) {
            if (choices[i].click(mouseX, mouseY)) {
                module.settings.get(i).index = choices[i].get();
            }
        }

        for (int i = 0; i < rows.length; i++) {
            if (rows[i].clickSwitch(mouseX, mouseY)) {
                moduleManager.modules.get(i).toggle();
            } else if (rows[i].click(mouseX, mouseY) && i != picked) {
                pick(i);
                slideIn.set(0);
            }
        }
    }

    protected void keyTyped(char letter, int code) {
        if (code == 1) {
            panel.close();
        }
    }

    // saves whenever the menu closes
    public void onGuiClosed() {
        Config.save(moduleManager);
    }

    public boolean doesGuiPauseGame() {
        return false;
    }
}