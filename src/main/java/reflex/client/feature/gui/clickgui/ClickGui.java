/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.clickgui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import net.lax1dude.eaglercraft.v1_8.Mouse;
import net.lax1dude.eaglercraft.v1_8.PointerInputAbstraction;
import net.lax1dude.eaglercraft.v1_8.internal.EnumCursorType;
import net.minecraft.client.gui.GuiScreen;
import reflex.client.config.Config;
import reflex.client.feature.gui.hudeditor.HudEditor;
import reflex.client.feature.gui.mainmenu.MainMenu;
import reflex.client.feature.gui.settings.SettingList;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;
import reflex.client.feature.module.Setting;
import reflex.client.feature.module.setting.ColorSetting;
import reflex.client.feature.module.setting.SwitchSetting;
import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.effect.MenuBlur;
import velour.base.font.Font;
import velour.base.motion.Animation;
import velour.base.svg.Svg;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;
import velour.v2.ui.Knob;
import velour.v2.ui.ModCard;
import velour.v2.ui.Panel;
import velour.v2.ui.Scroll;
import velour.v2.ui.SearchField;
import velour.v2.ui.Segments;
import velour.v2.ui.SideButton;
import velour.v2.ui.Spot;
import velour.v2.ui.Tabs;

/**
 * The menu for turning modules on and off
 */
public class ClickGui extends GuiScreen {
    public static final String CONFIG = "clickgui";

    private static final String[] CATEGORIES = { "All", "HUD", "Movement", "Smooth", "Visual", "FPS" };
    private static final int SIDE = 82;
    private static final int GAP = 4;

    private static final Setting layout = new Setting("Layout", "List", "Grid");
    private static final ColorSetting mainColor = new ColorSetting("Main color", 0xFFFFFFFF);
    private static final SwitchSetting blur = new SwitchSetting("Blur behind menu", true);
    private static final SwitchSetting font = new SwitchSetting("Custom font", true);
    private static final List<Setting> OPTIONS = Arrays.asList(layout, mainColor, blur, font);
    private static final Segments sort = new Segments("Normal", "Alphabetical", "On first");

    private static final Svg LOGO = new Svg("lotus", false);
    private static final Svg BACK = new Svg("chevron-left", false);

    private final ModuleManager moduleManager;
    private final List<ModEntry> entries = new ArrayList<ModEntry>();
    private List<ModEntry> shown = new ArrayList<ModEntry>();

    private Panel panel;
    private int panelWidth;
    private int panelHeight;
    private int size;

    private final Tabs tabs = new Tabs(CATEGORIES);
    private final SideButton editHud = new SideButton(new Svg("move", false), "Edit HUD");
    private final SideButton options = new SideButton(new Svg("settings", false), "Options");
    private final SettingList optionList = new SettingList(OPTIONS);
    private boolean inOptions = false;
    private ModEntry detail;

    private final SearchField search = new SearchField();
    private final Animation sortShow = Style.slide();
    private final Animation slideIn = Style.slide();
    private final Scroll list = new Scroll();
    private final Scroll page = new Scroll();
    private final Spot back = new Spot();
    private final Spot power = new Spot();
    private final Knob knob = new Knob();
    private final Animation dim = Style.slide();

    private SettingList grabbed;
    private boolean pressed;
    private int pressX;
    private int pressY;
    private int lastLayout = layout.index;

    public ClickGui(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
        slideIn.set(1);
        for (Module module : moduleManager.modules) {
            entries.add(new ModEntry(module));
        }
    }

    public void initGui() {
        panelWidth = Math.min(366, width - 10);
        panelHeight = Math.min(228, height - 10);
        if (panel == null || !panel.isOpen()) {
            panel = new Panel(panelWidth, panelHeight);
        } else {
            double before = panel.shown();
            panel = new Panel(panelWidth, panelHeight);
            panel.jump(before);
        }
    }

    private int left() {
        return (width - panelWidth) / 2;
    }

    private int top() {
        return (height - panelHeight) / 2;
    }

    private static boolean grid() {
        return layout.index == 1;
    }

    private static boolean touching() {
        return PointerInputAbstraction.isTouchMode();
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (panel.gone()) {
            mc.displayGuiScreen(null);
            return;
        }

        velour.v1.theme.Palette.WINE = mainColor.color();
        Font.on = font.isOn();
        velour.v1.theme.Palette.WINE_HOVER = Colors.mix(velour.v1.theme.Palette.WINE, 0xFFFFFFFF, 0.16);
        drawBehind();
        clean();

        int x = left();
        int y = top();
        // everything b4 end() slides + fades w/ the panel
        panel.begin(x, y);
        drawSide(x, y, mouseX, mouseY);
        drawRight(x + SIDE + 6, y, panelWidth - SIDE - 12, mouseX, mouseY);
        panel.end();

        if (hand(mouseX, mouseY)) {
            Mouse.showCursor(EnumCursorType.HAND);
        }
    }

    private void drawBehind() {
        boolean blurring = blur.isOn() && mc.theWorld != null;
        if (mc.theWorld == null) {
            MainMenu.drawWorld();
        } else if (blurring && panel.isOpen()) {
            MenuBlur.draw(1);
        } else {
            MenuBlur.fadeOut(1);
        }
        dim.to(panel.isOpen() && !blurring ? 1 : 0);
        Rects.fill(0, 0, width, height, Colors.fade(0x40000000, dim.get()));
    }

    private void clean() {
        for (int i = entries.size() - 1; i >= 0; i--) {
            ModEntry entry = entries.get(i);
            if (!moduleManager.modules.contains(entry.module)) {
                entries.remove(i);
                if (detail == entry) {
                    leaveDetail();
                }
            }
        }
        if (lastLayout != layout.index) {
            lastLayout = layout.index;
            list.top();
            for (ModEntry entry : entries) {
                entry.forget();
            }
        }
    }

    private void drawSide(int x, int y, int mouseX, int mouseY) {
        LOGO.draw(x + 9, y + 5, 18, Fade.color(Palette.TEXT));
        Words.big("Reflex", x + 31, y + 9.6, Fade.color(Palette.TEXT));
        tabs.draw(x + 6, y + 29, SIDE - 6, mouseX, mouseY, !inOptions && search.isEmpty());
        editHud.draw(x + 6, y + panelHeight - 42, SIDE - 6, mouseX, mouseY, false);
        options.draw(x + 6, y + panelHeight - 23, SIDE - 6, mouseX, mouseY, inOptions);
    }

    private void drawRight(int x, int y, int width, int mouseX, int mouseY) {
        slideIn.to(1);
        double s = slideIn.get();
        double before = Fade.get();

        String title = inOptions ? "Options" : detail != null ? detail.module.name
                : search.isEmpty() ? tabs.name() : "Results";
        if (detail != null) {
            back.set(x, y + 7, 16, 16);
            Rects.rounded(x, y + 7, 16, 16, Style.ROUND,
                    Fade.color(back.has(mouseX, mouseY) ? 0x3DFFFFFF : Palette.PANEL));
            BACK.middle(x + 8, y + 15, 10, Fade.color(Palette.TEXT));
            power.set(x + width - Knob.WIDTH - 2, y + 6, Knob.WIDTH + 4, 18);
            knob.draw(x + width - Knob.WIDTH, y + 9, detail.module.enabled);
        }
        Words.big(title, x + (detail != null ? 22 : 1), y + 9.6, Fade.color(Palette.TEXT));

        boolean inside = inOptions || detail != null;
        sortShow.to(search.isOpen() && !inside ? 1 : 0);
        double drop = sortShow.get();
        if (!inside) {
            search.draw(x + width, y + 6, mouseX, mouseY);
            if (drop > 0) {
                Fade.set(before * drop);
                sort.draw(x, y + 29 - (int) Math.round(8 * (1 - drop)), width, mouseX, mouseY);
                Fade.set(before);
            }
        }

        int top = y + 29 + (inside ? 0 : (int) Math.round(21 * drop));
        int tall = y + panelHeight - 6 - top;
        if (inside) {
            SettingList settings = inOptions ? optionList : detail.settings;
            Fade.set(before * s);
            page.begin(x, top, width, tall, (int) Math.round(settings.boxedHeight()));
            settings.drawBoxed(x, top + 8 * (1 - s), width, mouseX, page.mouse(mouseX, mouseY));
            page.end();
            Fade.set(before);
        } else {
            drawMods(x, top, width, tall, mouseX, mouseY);
        }
    }

    private void sortMods() {
        List<ModEntry> next = new ArrayList<ModEntry>();
        for (ModEntry entry : entries) {
            boolean fits = search.isEmpty() ? tabs.get() == 0 || tabs.name().equals(entry.module.category)
                    : search.matches(entry.module.name);
            if (fits) {
                next.add(entry);
            } else {
                entry.leave();
            }
        }

        // starred ones 1st then the rest
        final String how = sort.name();
        Collections.sort(next, new Comparator<ModEntry>() {
            public int compare(ModEntry a, ModEntry b) {
                if (a.module.starred != b.module.starred) {
                    return a.module.starred ? -1 : 1;
                }
                if (how.equals("On first") && a.module.enabled != b.module.enabled) {
                    return a.module.enabled ? -1 : 1;
                }
                return how.equals("Alphabetical") ? a.module.name.compareToIgnoreCase(b.module.name) : 0;
            }
        });
        shown = next;
    }

    private int placeMods(int width) {
        if (grid()) {
            int columns = Math.max(3, Math.round(width / 66.0F));
            size = (width - (columns - 1) * GAP) / columns;
            for (int i = 0; i < shown.size(); i++) {
                ModEntry entry = shown.get(i);
                entry.pushed = 0;
                entry.place(i % columns * (width - size) / (columns - 1), i / columns * (size + GAP));
            }
            int rows = (shown.size() + columns - 1) / columns;
            return rows * (size + GAP) - GAP;
        }

        double pushed = 0;
        for (int i = 0; i < shown.size(); i++) {
            ModEntry entry = shown.get(i);
            entry.pushed = pushed;
            entry.place(0, i * (ModCard.ROW + 2));
            pushed += entry.extra();
        }
        return shown.size() * (ModCard.ROW + 2) - 2 + (int) Math.round(pushed);
    }

    private void drawMods(int x, int y, int width, int height, int mouseX, int mouseY) {
        sortMods();
        int tall = placeMods(width);
        if (shown.isEmpty()) {
            Words.centered("Nothing called that", x + width / 2.0, y + 40, Fade.color(Palette.QUIET));
        }

        list.begin(x, y, width, height, tall);
        int listY = list.mouse(mouseX, mouseY);
        ModEntry over = pressed && list.moves() && touching() ? null : at(mouseX, listY);
        double before = Fade.get();
        for (int pass = 0; pass < 2; pass++) {
            for (ModEntry entry : entries) {
                if (entry.shown() <= 0 || entry.moving() != (pass == 1)) {
                    continue;
                }
                Fade.set(before * entry.shown());
                drawMod(entry, x, y, width, mouseX, listY, entry == over);
            }
        }
        Fade.set(before);
        list.end();
    }

    private void drawMod(ModEntry entry, int x, int y, int width, int mouseX, int listY, boolean over) {
        Module module = entry.module;
        int part = over ? part(entry, mouseX, listY) : ModCard.NOTHING;
        if (grid()) {
            entry.card.square(x + entry.x(), y + entry.y(), size, module.enabled, module.starred, touching(), part,
                    mainColor.color());
            return;
        }

        double extra = entry.extra();
        double top = Math.round(y + entry.y());
        entry.card.row(x, top, width, extra, module.enabled, module.starred, entry.open, touching(), part,
                mainColor.color());
        if (extra > 0) {
            double before = Fade.get();
            double t = entry.card.unfolded();
            // they fade in while the row gets taller
            Fade.set(before * t * t);
            entry.settings.draw(x + 8, top + ModCard.ROW, width - 16, mouseX, listY);
            Fade.set(before);
        }
    }

    private int listX() {
        return left() + SIDE + 6;
    }

    private int listTop() {
        return top() + 29 + (int) Math.round(21 * sortShow.get());
    }

    private int listWidth() {
        return panelWidth - SIDE - 12;
    }

    private ModEntry at(int mouseX, int listY) {
        int x = mouseX - listX();
        double y = listY - listTop();
        for (ModEntry entry : shown) {
            int wide = grid() ? size : listWidth();
            int tall = grid() ? size : ModCard.ROW;
            double top = entry.toY + entry.pushed;
            if (x >= entry.toX && x < entry.toX + wide && y >= top && y < top + tall) {
                return entry;
            }
        }
        return null;
    }

    private int part(ModEntry entry, int mouseX, int listY) {
        int x = mouseX - listX() - entry.toX;
        if (grid()) {
            return entry.card.squarePart(x, listY - listTop() - entry.toY, size, touching() ? 22 : 18);
        }
        return entry.card.rowPart(listWidth() - x);
    }

    private boolean hand(int mouseX, int mouseY) {
        if (inOptions || detail != null) {
            return page.mouse(mouseX, mouseY) != -9999 || back.has(mouseX, mouseY);
        }
        return at(mouseX, list.mouse(mouseX, mouseY)) != null;
    }

    private SettingList under(int mouseX, int listY) {
        double y = listY - listTop();
        for (ModEntry entry : shown) {
            double top = entry.toY + entry.pushed + ModCard.ROW;
            if (entry.open && y >= top && y < top + entry.extra()) {
                return entry.settings;
            }
        }
        return null;
    }

    private void leaveDetail() {
        detail = null;
        slideIn.set(0);
    }

    private void stopTyping() {
        optionList.stop();
        for (ModEntry entry : entries) {
            entry.settings.stop();
        }
    }

    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0 && button != 12345 || !panel.isOpen()) {
            return;
        }

        pressed = true;
        pressX = mouseX;
        pressY = mouseY;
        if (inOptions || detail != null) {
            SettingList settings = inOptions ? optionList : detail.settings;
            int y = page.mouse(mouseX, mouseY);
            if (y != -9999 && settings.grab(mouseX, y)) {
                grabbed = settings;
            } else {
                page.grab(mouseX, mouseY);
            }
            return;
        }

        int y = list.mouse(mouseX, mouseY);
        SettingList settings = y == -9999 || grid() ? null : under(mouseX, y);
        if (settings != null && settings.grab(mouseX, y)) {
            grabbed = settings;
        } else {
            list.grab(mouseX, mouseY);
        }
    }

    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        if (grabbed == null) {
            list.drag(mouseY);
            page.drag(mouseY);
        }
    }

    protected void mouseReleased(int mouseX, int mouseY, int button) {
        if (button != 0 && button != 12345 || !pressed) {
            return;
        }
        pressed = false;
        boolean moved = list.drop() | page.drop();
        if (grabbed != null) {
            grabbed.release();
            grabbed = null;
        } else if (!moved) {
            click(pressX, pressY);
        }
    }

    private void click(int mouseX, int mouseY) {
        int x = left();
        int y = top();
        if (mouseX < x || mouseX >= x + panelWidth || mouseY < y || mouseY >= y + panelHeight) {
            panel.close();
            return;
        }

        if (editHud.click(mouseX, mouseY)) {
            mc.displayGuiScreen(new HudEditor(moduleManager));
            return;
        }
        if (tabs.click(mouseX, mouseY)) {
            if (inOptions || detail != null) {
                slideIn.set(0);
            }
            inOptions = false;
            detail = null;
            search.close();
            list.top();
            stopTyping();
            return;
        }
        if (options.click(mouseX, mouseY)) {
            inOptions = !inOptions;
            detail = null;
            search.close();
            page.top();
            slideIn.set(0);
            stopTyping();
            return;
        }

        if (inOptions || detail != null) {
            if (detail != null && back.has(mouseX, mouseY)) {
                leaveDetail();
            } else if (detail != null && power.has(mouseX, mouseY)) {
                detail.module.toggle();
            } else {
                int inside = page.mouse(mouseX, mouseY);
                (inOptions ? optionList : detail.settings).click(mouseX, inside);
            }
            return;
        }

        if (search.isOpen() && sort.click(mouseX, mouseY)) {
            list.top();
            return;
        }
        if (search.click(mouseX, mouseY)) {
            list.top();
            return;
        }

        int listY = list.mouse(mouseX, mouseY);
        ModEntry entry = listY == -9999 ? null : at(mouseX, listY);
        if (entry == null) {
            for (ModEntry each : shown) {
                if (each.open) {
                    each.settings.click(mouseX, listY);
                }
            }
            return;
        }
        stopTyping();
        press(entry, part(entry, mouseX, listY));
    }

    private void press(ModEntry entry, int part) {
        if (part == ModCard.STAR) {
            entry.module.starred = !entry.module.starred;
        } else if (part == ModCard.MORE && grid()) {
            detail = entry;
            knob.set(entry.module.enabled);
            page.top();
            slideIn.set(0);
        } else if (part == ModCard.MORE) {
            entry.open = !entry.open;
        } else {
            entry.module.toggle();
        }
    }

    //scroll wheel
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();

        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            (inOptions || detail != null ? page : list).wheel(wheel > 0 ? 1 : -1);
        }
    }

    protected void keyTyped(char letter, int code) {
        if (inOptions && optionList.key(letter, code)) {
            return;
        }
        for (ModEntry entry : entries) {
            if ((entry.open || entry == detail) && entry.settings.key(letter, code)) {
                return;
            }
        }

        if (code == 1) {
            if (inOptions) {
                inOptions = false;
                slideIn.set(0);
            } else if (detail != null) {
                leaveDetail();
            } else if (search.isOpen()) {
                search.close();
            } else {
                panel.close();
            }
            return;
        }

        if (!inOptions && detail == null && search.key(letter, code)) {
            list.top();
        }
    }

    //the color + favorites, Config calls this
    public static void save(StringBuilder out) {
        for (Setting setting : OPTIONS) {
            line(out, setting.name, setting.get());
        }
        line(out, "Sort", sort.name());
    }

    private static void line(StringBuilder out, String key, String value) {
        out.append(CONFIG).append('.').append(key).append('=').append(value).append('\n');
    }

    public static void load(String key, String value) {
        for (Setting setting : OPTIONS) {
            if (setting.name.equals(key)) {
                setting.set(value);
            }
        }
        Font.on = font.isOn();
        if (key.equals("Sort")) {
            sort.set(value);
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
