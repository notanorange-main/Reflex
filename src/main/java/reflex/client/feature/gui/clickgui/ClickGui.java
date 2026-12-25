/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.clickgui;

import java.io.IOException;

import net.lax1dude.eaglercraft.v1_8.Mouse;
import net.minecraft.client.gui.GuiScreen;
import reflex.client.config.Config;
import reflex.client.feature.gui.hudeditor.HudEditor;
import reflex.client.feature.gui.mainmenu.MainMenu;
import reflex.client.feature.module.ModuleManager;
import velour.base.color.Colors;
import velour.base.draw.Clip;
import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.effect.MenuBlur;
import velour.base.motion.Animation;
import velour.base.svg.Svg;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;
import velour.v2.ui.ColorPicker;
import velour.v2.ui.ColorRow;
import velour.v2.ui.Favorites;
import velour.v2.ui.ModRow;
import velour.v2.ui.Panel;
import velour.v2.ui.Scroll;
import velour.v2.ui.SearchField;
import velour.v2.ui.SideButton;
import velour.v2.ui.Tabs;
import velour.v2.ui.Toggle;

/**
 * The menu for turning modules on and off
 */
public class ClickGui extends GuiScreen {
    public static final String CONFIG = "clickgui";

    private static final String[] CATEGORIES = { "All", "HUD", "Smooth", "Visual", "FPS" };
    private static final int SIDE = 96;
    private static final int GAP = 2;

    private static final ColorRow mainColor = new ColorRow("Main color", velour.v1.theme.Palette.WINE);
    private static final Toggle blur = new Toggle("Blur behind menu", true);
    private static final ColorPicker picker = new ColorPicker();

    private final ModuleManager moduleManager;
    private final ModEntry[] entries;

    private Panel panel;
    private int panelWidth;
    private int panelHeight;

    private final Tabs tabs = new Tabs(CATEGORIES);
    private static final SideButton editHud = new SideButton(new Svg("move", false), "Edit HUD");
    private static final SideButton options = new SideButton(new Svg("settings", false), "Options");
    private boolean inOptions = false;

    private final SearchField search = new SearchField();
    private final Scroll list = new Scroll();
    private final Animation slideIn = Style.slide();

    public ClickGui(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
        slideIn.set(1);

        entries = new ModEntry[moduleManager.modules.size()];
        for (int i = 0; i < entries.length; i++) {
            entries[i] = new ModEntry(moduleManager.modules.get(i));
        }
    }

    public void initGui() {
        panelWidth = Math.min(390, width - 12);
        panelHeight = Math.min(234, height - 12);
        panel = new Panel("", panelWidth, panelHeight);
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (panel.gone()) {
            mc.displayGuiScreen(null);
            return;
        }

        updateColor();
        if (mc.theWorld == null) {
            MainMenu.drawWorld();
        } else if (blur.isOn() && panel.isOpen()) {
            MenuBlur.draw(1);
        } else {
            MenuBlur.fadeOut(1);
        }

        int x = (width - panelWidth) / 2;
        int y = (height - panelHeight) / 2;

        int hoverX = picker.has(mouseX, mouseY) ? -1 : mouseX;

        // everything b4 end() slides + fades w/ the panel
        panel.begin(x, y, mc.theWorld != null);
        drawSide(x, y, hoverX, mouseY);
        drawRight(x + SIDE + 8, y + 8, panelWidth - SIDE - 18, panelHeight - 16, hoverX, mouseY);
        panel.end();

        picker.draw(mouseX, mouseY, width, height);
    }

    private static void updateColor() {
        velour.v1.theme.Palette.WINE = mainColor.get();
        velour.v1.theme.Palette.WINE_HOVER = Colors.mix(velour.v1.theme.Palette.WINE, 0xFFFFFFFF, 0.16);
    }

    private void drawSide(int x, int y, int mouseX, int mouseY) {
        Clip.start(x, y, SIDE, panelHeight);
        Rects.rounded(x, y, SIDE + 10, panelHeight, Style.PANEL_ROUND, Fade.color(Palette.SIDE));
        Clip.stop();
        Rects.fill(x + SIDE - 1, y + 1, 1, panelHeight - 2, Fade.color(Palette.LINE));

        Words.draw("Reflex", x + 14, y + 13, Fade.color(Palette.TEXT));
        tabs.draw(x + 7, y + 34, SIDE - 14);
        editHud.draw(x + 7, y + panelHeight - 44, SIDE - 14, mouseX, mouseY, false);
        options.draw(x + 7, y + panelHeight - 25, SIDE - 14, mouseX, mouseY, inOptions);
    }

    private void drawRight(int x, int y, int width, int height, int mouseX, int mouseY) {
        String title = inOptions ? "Options" : search.isEmpty() ? tabs.name() : "Results";
        Words.draw(title, x + 2, y + 5, Fade.color(Palette.TEXT));
        if (!inOptions) {
            search.draw(x + width, y, mouseX, mouseY);
        }

        slideIn.to(1);
        double s = slideIn.get();
        double before = Fade.get();

        Fade.set(before * s);
        Transform.push();
        Transform.move(0, 8 * (1 - s));

        if (inOptions) {
            mainColor.draw(x, y + 24, width, mouseX, mouseY);
            blur.draw(x, y + 46, width, mouseX, mouseY);
        } else {
            drawMods(x, y + 24, width, height - 24, mouseX, mouseY);
        }

        Transform.pop();
        Fade.set(before);
    }

    private void drawMods(int x, int y, int width, int height, int mouseX, int mouseY) {
        int shown = 0;
        double open = 0;
        for (ModEntry entry : entries) {
            if (shows(entry)) {
                shown++;
                open += entry.row.extra();
            }
        }
        if (shown == 0) {
            Words.centered("Nothing called that", x + width / 2, y + 40, Fade.color(Palette.QUIET));
        }

        list.begin(x, y, width, height, shown * (ModRow.HEIGHT + GAP) - GAP + (int) Math.round(open));
        int listY = list.mouse(mouseX, mouseY);

        // starred ones 1st then the rest
        int nextY = y;
        double pushed = 0;
        for (int pass = 0; pass < 2; pass++) {
            for (ModEntry entry : entries) {
                ModRow row = entry.row;
                if (row.isStarred() != (pass == 0)) {
                    continue;
                }
                if (!shows(entry)) {
                    row.hide();
                    continue;
                }

                int under = row.draw(x, nextY, pushed, width, mouseX, listY);
                entry.drawSettings(x + 8, under, width - 16);
                nextY += ModRow.HEIGHT + GAP;
                pushed += row.extra();
            }
        }
        list.end();
    }

    private boolean shows(ModEntry entry) {
        if (!search.isEmpty()) {
            return search.matches(entry.module.name);
        }
        return tabs.get() == 0 || tabs.name().equals(entry.module.category);
    }

    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0 || !panel.isOpen()) {
            return;
        }

        if (picker.click(mouseX, mouseY)) {
            return;
        }

        if (editHud.click(mouseX, mouseY)) {
            mc.displayGuiScreen(new HudEditor(moduleManager));
            return;
        }

        if (!inOptions && search.click(mouseX, mouseY)) {
            list.top();
        } else if (tabs.click(mouseX, mouseY)) {
            search.close();
            list.top();
            slideIn.set(0);
            inOptions = false;
        } else if (options.click(mouseX, mouseY)) {
            slideIn.set(0);
            inOptions = !inOptions;
        } else if (inOptions) {
            blur.click(mouseX, mouseY);
            if (mainColor.click(mouseX, mouseY)) {
                picker.open(mainColor);
            }
        } else {
            int listY = list.mouse(mouseX, mouseY);
            for (ModEntry entry : entries) {
                if (shows(entry) && entry.click(mouseX, listY)) {
                    return;
                }
            }
        }
    }

    protected void mouseReleased(int mouseX, int mouseY, int state) {
        picker.release();
    }

    //scroll wheel
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();

        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && !picker.isOpen()) {
            list.wheel(wheel > 0 ? 1 : -1);
        }
    }

    protected void keyTyped(char letter, int code) {
        if (picker.key(letter, code)) {
            return;
        }

        if (code == 1) {
            if (inOptions) {
                inOptions = false;
                slideIn.set(0);
            } else if (search.isOpen()) {
                search.close();
            } else {
                panel.close();
            }
            return;
        }

        if (!inOptions && search.key(letter, code)) {
            list.top();
        }
    }

    //the color + favorites, Config calls this
    public static void save(StringBuilder out) {
        line(out, "color", String.valueOf(mainColor.tint().plain()));
        line(out, "chroma", String.valueOf(mainColor.tint().isChroma()));
        line(out, "speed", String.valueOf(mainColor.tint().getSpeed()));
        line(out, "blur", String.valueOf(blur.isOn()));

        Favorites favorites = picker.favorites();
        for (int i = 0; i < favorites.size(); i++) {
            line(out, "favorite", String.valueOf(favorites.at(i)));
        }
    }

    private static void line(StringBuilder out, String key, String value) {
        out.append(CONFIG).append('.').append(key).append('=').append(value).append('\n');
    }

    public static void load(String key, String value) {
        if (key.equals("color")) {
            mainColor.tint().set(Integer.parseInt(value));
        } else if (key.equals("chroma")) {
            mainColor.tint().setChroma(Boolean.parseBoolean(value));
        } else if (key.equals("speed")) {
            mainColor.tint().setSpeed(Double.parseDouble(value));
        } else if (key.equals("blur")) {
            blur.set(Boolean.parseBoolean(value));
        } else if (key.equals("favorite")) {
            picker.favorites().add(Integer.parseInt(value));
        }
        updateColor();
    }

    // saves whenever the menu closes
    public void onGuiClosed() {
        picker.close();
        Config.save(moduleManager);
    }

    public boolean doesGuiPauseGame() {
        return false;
    }
}