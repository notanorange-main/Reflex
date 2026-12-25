/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.hudeditor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import net.lax1dude.eaglercraft.v1_8.Mouse;
import net.lax1dude.eaglercraft.v1_8.PointerInputAbstraction;
import net.lax1dude.eaglercraft.v1_8.internal.EnumCursorType;
import net.minecraft.client.gui.GuiScreen;
import reflex.client.config.Config;
import reflex.client.feature.gui.clickgui.ClickGui;
import reflex.client.feature.gui.mainmenu.MainMenu;
import reflex.client.feature.hud.impl.custom.Customs;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;
import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.effect.MenuBlur;
import velour.base.motion.Animation;
import velour.base.motion.Clock;
import velour.base.svg.Svg;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;

/**
 * The screen for dragging HUD stuff around
 */
public class HudEditor extends GuiScreen {
    private static final Svg BACK = new Svg("chevron-left", false);

    private final ModuleManager moduleManager;
    private final List<HudBox> boxes = new ArrayList<HudBox>();
    private final Library library;
    private final Sidebar sidebar = new Sidebar();

    // The module being dragged, null when nothing is
    private HudBox dragging;

    // Where you grabbed it, so it doesnt jump to your mouse
    private int grabX;
    private int grabY;

    private HudBox hovered;
    private HudBox held;
    private HudBox last;
    private HudBox waiting;
    private boolean pressed;
    private int pressX;
    private int pressY;

    private HudBox sizing;
    private double sizeBefore;
    private double sizeX;
    private double sizeY;

    private Module pulled;
    private boolean pulledNew;
    private boolean pulledOn;
    private int pulledAnchor;
    private int pulledX;
    private int pulledY;

    private Module gone;
    private double goneAt = -9999;
    private Module tapped;
    private double tappedAt = -9999;

    private final Snap across = new Snap();
    private final Snap down = new Snap();
    private final Anchors anchors = new Anchors();

    private final Animation hint = Style.slide();
    private final Animation undo = Style.slide();
    private final Animation back = Style.slide();
    private final Animation backGlow = Style.slide();
    private final Animation show = Style.slide();
    private boolean open = true;

    public HudEditor(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
        library = new Library(moduleManager);
        match();
        for (HudBox box : boxes) {
            box.show.set(box.here() ? 1 : 0);
        }
    }

    public void initGui() {
        library.resize(width, height);
    }

    private static boolean touching() {
        return PointerInputAbstraction.isTouchMode();
    }

    private static int slop() {
        return touching() ? 7 : 1;
    }

    private void match() {
        for (int i = boxes.size() - 1; i >= 0; i--) {
            HudBox box = boxes.get(i);
            if (moduleManager.modules.contains(box.module)) {
                continue;
            }
            boxes.remove(i);
            if (sidebar.module() == box.module) {
                sidebar.close();
            }
            hovered = hovered == box ? null : hovered;
            held = held == box ? null : held;
            gone = gone == box.module ? null : gone;
        }
        for (Module module : moduleManager.modules) {
            if (module.category.equals("HUD") && box(module) == null) {
                boxes.add(new HudBox(module));
            }
        }
    }

    private HudBox box(Module module) {
        for (HudBox box : boxes) {
            if (box.module == module) {
                return box;
            }
        }
        return null;
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        show.to(open ? 1 : 0);
        if (!open && show.get() <= 0) {
            mc.displayGuiScreen(new ClickGui(moduleManager));
            return;
        }

        match();
        drawBehind();
        for (HudBox box : boxes) {
            if (box != dragging && box != sizing && box.here()) {
                box.module.place(width, height);
            }
        }
        if (dragging != null) {
            // follow the mouse but stay on the screen
            drag(mouseX - grabX, mouseY - grabY);
        }
        if (sizing != null) {
            resize(mouseX, mouseY);
        }
        if (sidebar.isOpen()) {
            last = box(sidebar.module());
        }

        Fade.set(show.get());
        drawLines();
        hovered = look(mouseX, mouseY);
        for (HudBox box : boxes) {
            if (box != dragging) {
                drawBox(box);
            }
        }
        for (HudBox box : boxes) {
            boolean on = box == hovered && dragging == null && sizing == null && !sidebar.isOpen() && box.here();
            box.drawButtons(on, box.button(mouseX, mouseY, slop()));
        }
        library.draw(mouseX, mouseY, dragging != null && library.has(mouseX, mouseY));
        if (dragging != null) {
            drawBox(dragging);
        }
        anchors.draw(dragging == null || library.has(mouseX, mouseY) ? null : dragging.module, HudBox.PAD, width,
                height);
        library.drawTab(mouseX, mouseY, dragging == null && !sidebar.isOpen(), height);
        sidebar.draw(width, height, mouseX, mouseY);
        drawBack(mouseX, mouseY);
        drawHint();
        Fade.set(1);

        if (open && hand(mouseX, mouseY)) {
            Mouse.showCursor(EnumCursorType.HAND);
        }
    }

    private void drawBehind() {
        if (mc.theWorld == null) {
            MainMenu.drawWorld();
        }
        if (sidebar.isOpen() && open) {
            MenuBlur.draw(1);
        } else {
            MenuBlur.fadeOut(1);
        }
        Rects.fill(0, 0, width, height, Colors.fade(0x40000000, library.shown()));
    }

    private double alpha(HudBox box) {
        if (box == dragging) {
            return 1;
        }
        double hidden = box == last ? 0 : sidebar.shown();
        if (box.module.x - HudBox.PAD < library.right() + 10) {
            hidden = Math.max(hidden, library.shown());
        }
        return 1 - hidden;
    }

    private void drawBox(HudBox box) {
        box.show.to(box.here() ? 1 : 0);
        double alpha = box.show.get() * alpha(box);
        if (alpha <= 0) {
            return;
        }

        double focus = box == last ? sidebar.shown() : 0;
        box.look(focus, width - Sidebar.WIDTH - 4, height);
        box.findButtons();
        box.draw(alpha, box == hovered);
        box.drawGrip(alpha, width, height);

        String name = box == sizing ? (int) Math.round(box.module.size * 100) + "%" : box.module.name;
        if (focus < 1) {
            box.drawName(name, alpha * (1 - focus), box == dragging, width);
        }
        if (focus > 0 && box == sizing) {
            Words.centered(name, box.middleX(), box.top() - 11, Fade.color(Colors.fade(Palette.TEXT, focus)));
        }
    }

    private void drawBack(int mouseX, int mouseY) {
        back.to(dragging == null && !sidebar.isOpen() && !library.isOpen() ? 1 : 0);
        backGlow.to(onBack(mouseX, mouseY) ? 1 : 0);
        double s = back.get();
        Rects.rounded(6, height - 24, 18, 18, Style.ROUND,
                Colors.fade(Fade.color(Colors.mix(Palette.PANEL, 0x3DFFFFFF, backGlow.get())), s));
        BACK.middle(15 - 1.5 * backGlow.get(), height - 15, 11, Colors.fade(Fade.color(Palette.TEXT), s));
    }

    private boolean onBack(int mouseX, int mouseY) {
        int slop = slop();
        return dragging == null && !sidebar.isOpen() && !library.isOpen() && mouseX >= 6 - slop && mouseX < 24 + slop
                && mouseY >= height - 24 - slop && mouseY < height - 6 + slop;
    }

    private int hintY() {
        return height - (mc.theWorld == null ? 18 : 34);
    }

    private void drawHint() {
        hint.to(dragging == null && !sidebar.isOpen() && !library.isOpen() ? 1 : 0);
        undo.to(undoing() ? 1 : 0);
        double s = hint.get();
        double u = undo.get();
        double middle = width / 2.0;
        int color = Fade.color(Palette.TEXT);
        Words.centered("Drag to move, right click to reset", middle, hintY(),
                Colors.fade(color, s * Math.max(0, 1 - u * 2)));
        if (gone != null && u > 0.5) {
            Words.centered(gone.name + " is off, click here to undo", middle, hintY(),
                    Colors.fade(color, s * (u * 2 - 1)));
        }
    }

    private boolean undoing() {
        return gone != null && !gone.enabled && Clock.now() - goneAt < 2000;
    }

    private boolean onUndo(int mouseX, int mouseY) {
        return undoing() && !sidebar.isOpen() && !library.isOpen() && Math.abs(mouseX - width / 2) < 90
                && Math.abs(mouseY - hintY() - 3) < 10;
    }

    private void drag(int x, int y) {
        Module module = dragging.module;
        across.start(x, module.wide(), width);
        down.start(y, module.tall(), height);
        for (HudBox box : boxes) {
            if (box != dragging && box.here()) {
                across.add(box.module.x, box.module.wide());
                down.add(box.module.y, box.module.tall());
            }
        }
        module.x = across.get();
        module.y = down.get();
        module.stick(Math.max(0, Anchors.near(module, width, height)), width, height);
    }

    private void drawLines() {
        double x = across.show(dragging != null);
        double y = down.show(dragging != null);
        Rects.fill(across.line() - 0.25, 0, 0.5, height, Colors.fade(Fade.color(Palette.TEXT), 0.6 * x));
        Rects.fill(0, down.line() - 0.25, width, 0.5, Colors.fade(Fade.color(Palette.TEXT), 0.6 * y));
    }

    private void resize(int mouseX, int mouseY) {
        Module module = sizing.module;
        double startX = pressX - sizeX;
        double startY = pressY - sizeY;
        double times = ((mouseX - sizeX) * startX + (mouseY - sizeY) * startY) / (startX * startX + startY * startY);
        double most = sidebar.isOpen()
                ? Math.min(width / (double) module.getWidth(), height / (double) module.getHeight())
                : Math.min((width - module.x) / (double) module.getWidth(),
                        (height - module.y) / (double) module.getHeight());
        double size = Math.max(0.5, Math.min(Math.max(0.5, Math.min(3, most)), sizeBefore * times));
        module.size = Math.round(size * 100) / 100.0;
        module.stick(module.anchor, width, height);
    }

    private HudBox grip(int mouseX, int mouseY) {
        if (dragging != null || library.has(mouseX, mouseY) || sidebar.has(mouseX, mouseY)) {
            return null;
        }
        for (int i = boxes.size() - 1; i >= 0; i--) {
            HudBox box = boxes.get(i);
            if (box.here() && alpha(box) > 0.5 && box.onGrip(mouseX, mouseY, width, height, slop() + 1)) {
                return box;
            }
        }
        return null;
    }

    private HudBox find(int mouseX, int mouseY) {
        for (int i = boxes.size() - 1; i >= 0; i--) {
            HudBox box = boxes.get(i);
            if (box.here() && alpha(box) > 0.5 && box.has(mouseX, mouseY)) {
                return box;
            }
        }
        return null;
    }

    private boolean onTab(int mouseX, int mouseY) {
        return dragging == null && !sidebar.isOpen() && library.onTab(mouseX, mouseY, height, slop());
    }

    private HudBox look(int mouseX, int mouseY) {
        if (dragging != null || sizing != null || sidebar.isOpen()) {
            return dragging != null ? dragging : sizing != null ? sizing : box(sidebar.module());
        }
        if (library.has(mouseX, mouseY) || onTab(mouseX, mouseY)) {
            return null;
        }
        HudBox corner = grip(mouseX, mouseY);
        if (corner != null) {
            return corner;
        }
        if (touching() && held != null) {
            return held;
        }
        if (hovered != null && hovered.here() && hovered.near(mouseX, mouseY, slop())) {
            return hovered;
        }
        return find(mouseX, mouseY);
    }

    private boolean hand(int mouseX, int mouseY) {
        return onBack(mouseX, mouseY) || onTab(mouseX, mouseY) || onUndo(mouseX, mouseY) || hovered != null
                || sidebar.has(mouseX, mouseY) || library.cardAt(mouseX, mouseY) >= 0;
    }

    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (!open || dragging != null || sizing != null) {
            return;
        }

        // 0 is left click i think
        if (button == 1) {
            HudBox box = sidebar.isOpen() ? null : find(mouseX, mouseY);
            if (box != null && !library.has(mouseX, mouseY)) {
                box.module.goHome();
            }
            return;
        }
        if (button != 0 && button != 12345) {
            return;
        }

        pressed = true;
        pressX = mouseX;
        pressY = mouseY;
        waiting = null;
        pulled = null;
        if (sidebar.has(mouseX, mouseY)) {
            sidebar.press(mouseX, mouseY);
            return;
        }
        HudBox corner = grip(mouseX, mouseY);
        if (corner != null) {
            startSizing(corner);
            return;
        }
        if (sidebar.isOpen() || onTab(mouseX, mouseY) || onBack(mouseX, mouseY)) {
            return;
        }
        if (library.has(mouseX, mouseY)) {
            int card = library.cardAt(mouseX, mouseY);
            pulled = card < 0 ? null : library.cards().get(card);
            library.scroll().grab(mouseX, mouseY);
            return;
        }
        if (hovered != null && hovered.button(mouseX, mouseY, slop()) != HudBox.NOTHING) {
            return;
        }
        waiting = find(mouseX, mouseY);
        if (waiting != null) {
            grabX = mouseX - waiting.module.x;
            grabY = mouseY - waiting.module.y;
        }
    }

    private void startSizing(HudBox box) {
        sizing = box;
        sizeBefore = box.module.size;
        sizeX = sidebar.isOpen() ? box.middleX() : box.module.x;
        sizeY = sidebar.isOpen() ? box.middleY() : box.module.y;
        held = box;
    }

    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        if (!pressed) {
            return;
        }
        double far = Math.hypot(mouseX - pressX, mouseY - pressY);
        if (sidebar.isOpen()) {
            sidebar.drag(mouseY);
        } else if (waiting != null && dragging == null && far > 2) {
            dragging = waiting;
        } else if (library.isOpen() && dragging == null) {
            boolean sliding = touching() && library.scroll().moves()
                    && Math.abs(mouseY - pressY) > Math.abs(mouseX - pressX);
            if (sliding || pulled == null) {
                library.scroll().drag(mouseY);
                pulled = sliding && far > 4 ? null : pulled;
            } else if (far > 3) {
                pull();
            }
        }
        if (pulledOut() && !library.has(mouseX, mouseY)) {
            library.setOpen(false);
        }
    }

    private boolean pulledOut() {
        return dragging != null && dragging.module == pulled;
    }

    private void pull() {
        pulledNew = library.isMaking();
        if (pulledNew) {
            pulled = Customs.addNew(moduleManager, pulled.name);
            match();
        }
        pulledOn = pulled.enabled;
        pulledAnchor = pulled.anchor;
        pulledX = pulled.awayX;
        pulledY = pulled.awayY;
        pulled.enabled = true;
        dragging = box(pulled);
        grabX = pulled.wide() / 2;
        grabY = pulled.tall() / 2;
    }

    // Letting go drops it
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (state != 0 && state != 12345 || !pressed) {
            return;
        }
        pressed = false;
        boolean slid = library.scroll().drop();
        if (sizing != null) {
            sizing = null;
            return;
        }
        if (dragging != null) {
            drop(mouseX, mouseY);
            return;
        }
        if (!slid) {
            click(pressX, pressY);
        }
        waiting = null;
        pulled = null;
    }

    private void drop(int mouseX, int mouseY) {
        Module module = dragging.module;
        held = dragging;
        if (pulledOut() && library.has(mouseX, mouseY)) {
            if (pulledNew) {
                moduleManager.modules.remove(module);
            }
            module.enabled = pulledOn;
            module.anchor = pulledAnchor;
            module.awayX = pulledX;
            module.awayY = pulledY;
        }
        dragging = null;
        waiting = null;
        pulled = null;
    }

    private void click(int mouseX, int mouseY) {
        if (sidebar.isOpen()) {
            HudBox box = box(sidebar.module());
            if (sidebar.has(mouseX, mouseY)) {
                sidebar.release(mouseX, mouseY);
            } else if (box == null || !box.has(mouseX, mouseY)) {
                sidebar.close();
            }
            return;
        }
        if (onTab(mouseX, mouseY)) {
            library.setOpen(!library.isOpen());
            held = null;
            return;
        }
        if (library.has(mouseX, mouseY)) {
            clickLibrary(mouseX, mouseY);
            return;
        }
        if (onBack(mouseX, mouseY)) {
            open = false;
            return;
        }
        if (hovered != null && clickButton(hovered, mouseX, mouseY)) {
            return;
        }
        if (onUndo(mouseX, mouseY)) {
            gone.enabled = true;
            return;
        }

        library.setOpen(false);
        held = waiting;
        if (touching() && waiting != null) {
            if (tapped == waiting.module && Clock.now() - tappedAt < 350) {
                waiting.module.goHome();
            }
            tapped = waiting.module;
            tappedAt = Clock.now();
        }
    }

    private boolean clickButton(HudBox box, int mouseX, int mouseY) {
        int button = box.button(mouseX, mouseY, slop());
        if (button == HudBox.GEAR) {
            library.setOpen(false);
            sidebar.open(box.module);
        } else if (button == HudBox.CLOSE) {
            box.module.toggle();
            gone = box.module;
            goneAt = Clock.now();
            hovered = null;
            held = null;
        }
        return button != HudBox.NOTHING;
    }

    private void clickLibrary(int mouseX, int mouseY) {
        if (library.clickBack(mouseX, mouseY)) {
            return;
        }
        int card = library.cardAt(mouseX, mouseY);
        if (card < 0) {
            return;
        }
        Module module = library.cards().get(card);
        if (module == null) {
            library.make(true);
        } else if (library.isMaking()) {
            Module made = Customs.addNew(moduleManager, module.name);
            match();
            library.setOpen(false);
            made.place(width, height);
            sidebar.open(made);
        } else if (!module.enabled) {
            module.toggle();
        }
    }

    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) {
            return;
        }
        if (sidebar.isOpen()) {
            sidebar.wheel(wheel > 0 ? 1 : -1);
        } else if (library.isOpen()) {
            library.scroll().wheel(wheel > 0 ? 1 : -1);
        }
    }

    protected void keyTyped(char letter, int code) {
        if (sidebar.key(letter, code) || code != 1 || dragging != null) {
            return;
        }
        if (sidebar.isOpen()) {
            sidebar.close();
        } else if (library.isOpen()) {
            library.setOpen(false);
        } else {
            open = false;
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
}
