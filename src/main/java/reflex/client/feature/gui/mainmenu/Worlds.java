/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.mainmenu;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import net.lax1dude.eaglercraft.v1_8.Keyboard;
import net.lax1dude.eaglercraft.v1_8.Mouse;
import net.lax1dude.eaglercraft.v1_8.internal.EnumCursorType;
import net.lax1dude.eaglercraft.v1_8.internal.KeyboardConstants;
import net.lax1dude.eaglercraft.v1_8.sp.SingleplayerServerController;
import net.lax1dude.eaglercraft.v1_8.sp.gui.GuiScreenBackupWorldSelection;
import net.lax1dude.eaglercraft.v1_8.sp.gui.GuiScreenCreateWorldSelection;
import net.lax1dude.eaglercraft.v1_8.sp.gui.GuiScreenIntegratedServerBusy;
import net.lax1dude.eaglercraft.v1_8.sp.gui.GuiScreenLANConnect;
import net.lax1dude.eaglercraft.v1_8.sp.gui.GuiScreenLANInfo;
import net.lax1dude.eaglercraft.v1_8.sp.gui.GuiScreenLANNotSupported;
import net.lax1dude.eaglercraft.v1_8.sp.ipc.IPCPacket1CIssueDetected;
import net.lax1dude.eaglercraft.v1_8.sp.lan.LANServerController;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiRenameWorld;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.SaveFormatComparator;
import velour.base.draw.Rects;
import velour.base.motion.Clock;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;
import velour.v2.ui.Button;
import velour.v2.ui.Scroll;

public class Worlds extends GuiScreen implements GuiYesNoCallback {
    private static final int TOP = TopBar.HEIGHT;
    private static final int BOTTOM = 66;
    private static final int WIDE = 311;
    private static final int ROW = 30;
    private static final int STEP = ROW + 4;

    private final GuiScreen parent;
    private final DateFormat dates = new SimpleDateFormat();
    private List<SaveFormatComparator> worlds = new ArrayList<SaveFormatComparator>();
    private SaveFormatComparator picked;
    private SaveFormatComparator deleting;

    private boolean asked;
    private boolean waiting;
    private boolean started;
    private double lastClick = -1000;
    private boolean pressed;

    private final TopBar bar = new TopBar("Search for a world...");
    private final Scroll list = new Scroll();

    private final Button play = new Button("Play Selected World", false);
    private final Button create = new Button("Create New World", false);
    private final Button join = new Button("Join Shared World", false);
    private final Button edit = new Button("Edit", false);
    private final Button delete = new Button("Delete", false);
    private final Button recreate = new Button("Re-Create", false);
    private final Button cancel = new Button("Cancel", false);

    public Worlds(GuiScreen parent) {
        this.parent = parent;
    }

    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        pressed = false;
    }

    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    public void updateScreen() {
        if (!asked && SingleplayerServerController.isReady()) {
            asked = true;
            waiting = true;
            mc.getSaveLoader().flushCache();
        } else if (waiting && (SingleplayerServerController.didLastCallFail()
                || !SingleplayerServerController.isIntegratedServerWorkerAlive())) {
            waiting = false;
            mc.displayGuiScreen(GuiScreenIntegratedServerBusy.createException(parent,
                    "singleplayer.failed.listingworlds", SingleplayerServerController.worldStatusErrors()));
        } else if (waiting && SingleplayerServerController.isReady()) {
            waiting = false;
            worlds = mc.getSaveLoader().getSaveList();
            Collections.sort(worlds);
            picked = null;
        }
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int realX = mouseX;
        int realY = mouseY;
        if (bar.news.isOpen()) {
            mouseX = -999;
            mouseY = -999;
        }

        bar.start();
        rows(mouseX, mouseY);
        bar.draw(width, mouseX, mouseY);
        footer(mouseX, mouseY);
        bar.stop();

        bar.news.draw(width, height, realX, realY);
        if (bar.news.isOpen() ? bar.news.overClose(realX, realY) : pointing(mouseX, mouseY)) {
            Mouse.showCursor(EnumCursorType.HAND);
        }
    }

    private boolean pointing(int mouseX, int mouseY) {
        return bar.overNews(mouseX, mouseY) || rowAt(mouseX, mouseY) != null;
    }

    private void footer(int mouseX, int mouseY) {
        int x = width / 2 - 155;
        int y = height - 55;
        Rects.rounded(-3, height - BOTTOM, width + 6, BOTTOM, Style.ROUND, Fade.color(Palette.BOX));

        create.draw(x + 105, y, 101, mouseX, mouseY);
        join.draw(x + 210, y, 101, mouseX, mouseY);
        cancel.draw(x + 237, y + 25, 74, mouseX, mouseY);

        double see = Fade.get();
        if (picked == null) {
            Fade.set(see * 0.45);
            mouseX = -999;
        }
        play.draw(x, y, 101, mouseX, mouseY);
        edit.draw(x, y + 25, 75, mouseX, mouseY);
        delete.draw(x + 79, y + 25, 75, mouseX, mouseY);
        recreate.draw(x + 158, y + 25, 75, mouseX, mouseY);
        Fade.set(see);
    }

    private void rows(int mouseX, int mouseY) {
        int x = width / 2 - 155;
        int y = TOP + 6;
        int tall = height - BOTTOM - 6 - y;
        if (SingleplayerServerController.isIssueDetected(IPCPacket1CIssueDetected.ISSUE_RAMDISK_MODE)) {
            tall -= 12;
            String warning = I18n.format("selectWorld.ramdiskWarning");
            TopBar.SMALL.draw(warning, width / 2 - TopBar.SMALL.width(warning) / 2, y + tall + 5, Fade.color(Palette.QUIET));
        }

        List<SaveFormatComparator> shown = shown();
        if (shown.isEmpty() && !waiting && asked) {
            String text = worlds.isEmpty() ? "No worlds yet" : "No worlds called that";
            Words.centered(text, width / 2, y + tall / 2 - 4, Fade.color(Palette.QUIET));
        }

        list.begin(x, y, WIDE, tall, shown.size() * STEP - 4);
        SaveFormatComparator over = rowAt(mouseX, mouseY);
        for (int i = 0; i < shown.size(); i++) {
            row(shown.get(i), x, y + i * STEP, over);
        }
        list.end();
    }

    private void row(SaveFormatComparator world, int x, int y, SaveFormatComparator over) {
        int color = world == picked ? Palette.PICKED : world == over ? Palette.BOX_HOVER : Palette.BOX;
        Rects.rounded(x, y, WIDE, ROW, Style.ROUND, Fade.color(color));

        String date = dates.format(new Date(world.getLastTimePlayed())).replace('\u202F', ' ');
        int dateX = x + WIDE - 8 - TopBar.SMALL.width(date);
        TopBar.SMALL.draw(date, dateX, y + 12, Fade.color(Palette.QUIET));

        Words.draw(cut(name(world), dateX - x - 18), x + 8, y + 6, Fade.color(Palette.TEXT));
        TopBar.SMALL.draw(info(world), x + 8, y + 18, Fade.color(Palette.QUIET));
    }

    private static String cut(String text, int room) {
        if (Words.width(text) <= room) {
            return text;
        }
        while (text.length() > 1 && Words.width(text + "...") > room) {
            text = text.substring(0, text.length() - 1);
        }
        return text + "...";
    }

    private static String name(SaveFormatComparator world) {
        String name = world.getDisplayName();
        return name == null || name.length() == 0 ? world.getFileName() : name;
    }

    private static String info(SaveFormatComparator world) {
        if (world.requiresConversion()) {
            return I18n.format("selectWorld.conversion");
        }
        String mode = world.isHardcoreModeEnabled() ? "hardcore" : world.getEnumGameType().getName();
        String text = I18n.format("gameMode." + mode);
        return world.getCheatsEnabled() ? text + ", " + I18n.format("selectWorld.cheats") : text;
    }

    private List<SaveFormatComparator> shown() {
        List<SaveFormatComparator> found = new ArrayList<SaveFormatComparator>();
        for (SaveFormatComparator world : worlds) {
            if (bar.search.matches(name(world))) {
                found.add(world);
            }
        }
        return found;
    }

    private SaveFormatComparator rowAt(int mouseX, int mouseY) {
        int x = width / 2 - 155;
        int at = list.mouse(mouseX, mouseY) - TOP - 6;
        List<SaveFormatComparator> shown = shown();
        if (at < 0 || at % STEP >= ROW || at / STEP >= shown.size() || mouseX < x || mouseX >= x + WIDE) {
            return null;
        }
        return shown.get(at / STEP);
    }

    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (bar.news.isOpen()) {
            bar.news.click(mouseX, mouseY, button);
            return;
        }
        if (button != 0) {
            return;
        }

        pressed = true;
        list.grab(mouseX, mouseY);
        if (bar.search.click(mouseX, mouseY)) {
            list.top();
        } else if (bar.overNews(mouseX, mouseY)) {
            sound();
            bar.openNews();
        } else if (join.click(mouseX, mouseY)) {
            sound();
            mc.displayGuiScreen(LANServerController.supported()
                    ? GuiScreenLANInfo.showLANInfoScreen(new GuiScreenLANConnect(this))
                    : new GuiScreenLANNotSupported(this));
        } else if (create.click(mouseX, mouseY)) {
            leave(new GuiScreenCreateWorldSelection(this));
        } else if (cancel.click(mouseX, mouseY)) {
            sound();
            mc.displayGuiScreen(parent);
        } else if (picked != null) {
            clickPicked(mouseX, mouseY);
        }
    }

    private void clickPicked(int mouseX, int mouseY) {
        if (play.click(mouseX, mouseY)) {
            sound();
            play();
        } else if (edit.click(mouseX, mouseY)) {
            leave(new GuiRenameWorld(this, picked.getFileName()));
        } else if (delete.click(mouseX, mouseY)) {
            sound();
            deleting = picked;
            mc.displayGuiScreen(GuiSelectWorld.func_152129_a(this, name(picked), 0));
        } else if (recreate.click(mouseX, mouseY)) {
            leave(new GuiScreenBackupWorldSelection(this, picked.getFileName(), picked.levelDat));
        }
    }

    private void leave(GuiScreen screen) {
        sound();
        asked = false;
        mc.displayGuiScreen(screen);
    }

    private void sound() {
        mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
    }

    private void play() {
        if (started) {
            return;
        }
        started = true;
        SaveFormatComparator world = picked;
        mc.displayGuiScreen(null);
        if (mc.getSaveLoader().canLoadWorld(world.getFileName())) {
            mc.launchIntegratedServer(world.getFileName(), name(world), null);
        }
    }

    public void confirmClicked(boolean yes, int id) {
        if (!yes || deleting == null) {
            deleting = null;
            mc.displayGuiScreen(this);
            return;
        }
        asked = false;
        mc.getSaveLoader().deleteWorldDirectory(deleting.getFileName());
        deleting = null;
        mc.displayGuiScreen(new GuiScreenIntegratedServerBusy(this, "singleplayer.busy.deleting",
                "singleplayer.failed.deleting", SingleplayerServerController::isReady));
    }

    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        bar.news.drag(mouseY);
        list.drag(mouseY);
    }

    protected void mouseReleased(int mouseX, int mouseY, int button) {
        boolean dragged = list.drop();
        boolean mine = pressed;
        pressed = false;
        if (button != 0 || !mine || dragged || bar.news.isOpen()) {
            return;
        }
        SaveFormatComparator world = rowAt(mouseX, mouseY);
        if (world == null) {
            return;
        }
        boolean twice = world == picked && Clock.now() - lastClick < 400;
        lastClick = Clock.now();
        picked = world;
        if (twice) {
            play();
        }
    }

    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && bar.news.isOpen()) {
            bar.news.move(wheel > 0 ? -30 : 30);
        } else if (wheel != 0) {
            list.wheel(wheel > 0 ? 1 : -1);
        }
    }

    protected void keyTyped(char letter, int code) {
        if (bar.news.isOpen()) {
            if (code == KeyboardConstants.KEY_ESCAPE) {
                bar.news.show(false);
            }
        } else if (code == KeyboardConstants.KEY_ESCAPE) {
            if (!bar.search.clear()) {
                mc.displayGuiScreen(parent);
            }
        } else if (code == KeyboardConstants.KEY_RETURN) {
            if (picked != null) {
                play();
            }
        } else if (bar.search.key(letter, code)) {
            list.top();
            picked = null;
        }
    }
}
