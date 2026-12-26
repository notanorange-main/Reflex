/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.mainmenu;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.Keyboard;
import net.lax1dude.eaglercraft.v1_8.Mouse;
import net.lax1dude.eaglercraft.v1_8.cookie.ServerCookieDataStore;
import net.lax1dude.eaglercraft.v1_8.internal.EnumCursorType;
import net.lax1dude.eaglercraft.v1_8.internal.KeyboardConstants;
import net.lax1dude.eaglercraft.v1_8.sp.gui.GuiScreenLANConnect;
import net.lax1dude.eaglercraft.v1_8.sp.gui.GuiScreenLANConnecting;
import net.lax1dude.eaglercraft.v1_8.sp.gui.GuiScreenLANInfo;
import net.lax1dude.eaglercraft.v1_8.sp.gui.GuiScreenLANNotSupported;
import net.lax1dude.eaglercraft.v1_8.sp.lan.LANServerController;
import net.lax1dude.eaglercraft.v1_8.sp.lan.LANServerList;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenAddServer;
import net.minecraft.client.gui.GuiScreenServerList;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import velour.base.color.Colors;
import velour.base.draw.Images;
import velour.base.draw.Rects;
import velour.base.motion.Clock;
import velour.base.svg.Svg;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;
import velour.v2.ui.Button;
import velour.v2.ui.Scroll;

public class Servers extends GuiScreen implements GuiYesNoCallback {
    private static final int TOP = TopBar.HEIGHT;
    private static final int BOTTOM = 66;
    private static final int WIDE = 311;
    private static final int ROW = 36;
    private static final int STEP = ROW + 4;
    private static final int ICON = 26;
    private static final int RED = 0xFFFF8A8A;
    private static final int PROTOCOL = 47;

    private static final Svg UP = new Svg("chevron-up", false);
    private static final Svg DOWN = new Svg("chevron-down", false);
    private static final Svg SERVER = new Svg("server", false);
    private static final Svg SHARED = new Svg("wifi", false);

    private enum Doing {
        NOTHING, ADDING, EDITING, DELETING, DIRECT
    }

    private static LANServerList shared;

    private final GuiScreen parent;
    private ServerList servers;
    private Object picked;
    private ServerData typed;
    private Doing doing = Doing.NOTHING;
    private double lastClick = -1000;
    private boolean pressed;
    private double lastRefresh = -1000;
    private String players;

    private final TopBar bar = new TopBar("Search for a server...");
    private final Scroll list = new Scroll();

    private final Button join = new Button("Join Server", false);
    private final Button direct = new Button("Direct Connect", false);
    private final Button add = new Button("Add Server", false);
    private final Button world = new Button("Shared World", false);
    private final Button edit = new Button("Edit", false);
    private final Button delete = new Button("Delete", false);
    private final Button refresh = new Button("Refresh", false);
    private final Button cancel = new Button("Cancel", false);

    public Servers(GuiScreen parent) {
        this.parent = parent;
    }

    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        pressed = false;
        if (servers == null) {
            load();
        }
    }

    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    private void load() {
        servers = ServerList.getServerList();
        servers.loadServerList();
        if (shared == null) {
            shared = new LANServerList();
        }
        shared.forceRefresh();
        picked = null;
    }

    public void updateScreen() {
        servers.updateServerPing();
        if (shared.update() && !(picked instanceof ServerData)) {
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

        players = null;
        bar.start();
        rows(mouseX, mouseY);
        bar.draw(width, mouseX, mouseY);
        footer(mouseX, mouseY);
        if (players != null) {
            tooltip(mouseX, mouseY);
        }
        bar.stop();

        bar.news.draw(width, height, realX, realY);
        if (bar.news.isOpen() ? bar.news.overClose(realX, realY)
                : bar.overNews(mouseX, mouseY) || rowAt(mouseX, mouseY) >= 0) {
            Mouse.showCursor(EnumCursorType.HAND);
        }
    }

    private void footer(int mouseX, int mouseY) {
        int x = left();
        int y = height - 55;
        Rects.rounded(-3, height - BOTTOM, width + 6, BOTTOM, Style.ROUND, Fade.color(Palette.BOX));

        direct.draw(x + 79, y, 75, mouseX, mouseY);
        add.draw(x + 158, y, 75, mouseX, mouseY);
        world.draw(x + 237, y, 74, mouseX, mouseY);
        refresh.draw(x + 158, y + 25, 75, mouseX, mouseY);
        cancel.draw(x + 237, y + 25, 74, mouseX, mouseY);

        double see = Fade.get();
        Fade.set(picked != null ? see : see * 0.45);
        join.draw(x, y, 75, picked != null ? mouseX : -999, mouseY);

        boolean mine = picked instanceof ServerData;
        Fade.set(mine ? see : see * 0.45);
        edit.draw(x, y + 25, 75, mine ? mouseX : -999, mouseY);
        delete.draw(x + 79, y + 25, 75, mine ? mouseX : -999, mouseY);
        Fade.set(see);
    }

    private void rows(int mouseX, int mouseY) {
        int x = left();
        int y = TOP + 6;
        int tall = height - BOTTOM - 6 - y;

        List<Object> shown = shown();
        if (shown.isEmpty()) {
            boolean none = servers.countServers() + shared.countServers() == 0;
            Words.centered(none ? "No servers yet" : "No servers called that", width / 2, y + tall / 2 - 4,
                    Fade.color(Palette.QUIET));
        }

        list.begin(x, y, WIDE, tall, shown.size() * STEP - 4);
        int over = rowAt(mouseX, mouseY);
        int inside = list.mouse(mouseX, mouseY);
        for (int i = 0; i < shown.size(); i++) {
            Object row = shown.get(i);
            int top = y + i * STEP;
            int color = row == picked ? Palette.PICKED : i == over ? Palette.BOX_HOVER : Palette.BOX;
            Rects.rounded(x, top, WIDE, ROW, Style.ROUND, Fade.color(color));
            if (row instanceof ServerData) {
                server((ServerData) row, x, top, i == over, mouseX, inside);
            } else {
                shared((LANServerList.LanServer) row, x, top);
            }
        }
        list.end();
    }

    private void server(ServerData server, int x, int y, boolean over, int mouseX, int mouseY) {
        if (!server.field_78841_f) {
            server.field_78841_f = true;
            server.pingToServer = -2L;
            server.serverMOTD = "";
            server.populationInfo = "";
        }

        icon(server, x + 5, y + 5);
        if (over && mouseX < x + 5 + ICON && moves()) {
            arrows(server, x + 5, y + 5, mouseY < y + ROW / 2);
        }

        boolean wrong = server.version != PROTOCOL;
        boolean pinging = server.pingToServer == -2L;
        int right = x + WIDE - 8;
        bars(wrong ? -1 : server.pingToServer, right - 10, y + 5);

        String count = wrong ? server.gameVersion : server.populationInfo;
        int countWide = TopBar.SMALL.width(count);
        TopBar.small(count, right - 15, y + 6, wrong ? RED : Palette.QUIET);
        String ping = wrong ? (server.version > PROTOCOL ? "Client is too old" : "Server is too old")
                : pinging ? "Pinging..." : server.pingToServer < 0 ? "No connection" : server.pingToServer + "ms";
        TopBar.small(ping, right, y + 17, Palette.QUIET);
        if (over && server.playerList != null && mouseX >= right - 15 - countWide && mouseY < y + 15) {
            players = server.playerList;
        }

        int textX = x + ICON + 13;
        ColorText.draw(Words.FONT, server.serverName, textX, y + 5, right - 24 - countWide - textX, Palette.TEXT);

        String[] about = server.serverMOTD.split("\n");
        int room = right - 8 - TopBar.SMALL.width(ping) - textX;
        ColorText.draw(TopBar.SMALL, about[0], textX, y + 16, room, Palette.QUIET);
        String second = about.length > 1 ? about[1]
                : server.hideAddress ? I18n.format("selectServer.hiddenAddress") : server.serverIP;
        int color = about.length > 1 ? Palette.QUIET : Colors.fade(Palette.QUIET, 0.7);
        ColorText.draw(TopBar.SMALL, second, textX, y + 25, right - textX, color);
    }

    private void shared(LANServerList.LanServer server, int x, int y) {
        Rects.rounded(x + 5, y + 5, ICON, ICON, Style.ROUND, Fade.color(Palette.BOX));
        SHARED.middle(x + 5 + ICON / 2, y + 5 + ICON / 2, 14, Fade.color(Palette.TEXT));

        int textX = x + ICON + 13;
        int room = x + WIDE - 8 - textX;
        ColorText.draw(Words.FONT, server.getLanServerMotd(), textX, y + 5, room, Palette.TEXT);
        TopBar.SMALL.draw("Shared world", textX, y + 16, Fade.color(Palette.QUIET));
        ColorText.draw(TopBar.SMALL, server.getLanServerRelay().comment, textX, y + 25, room,
                Colors.fade(Palette.QUIET, 0.7));
    }

    private void icon(ServerData server, int x, int y) {
        if (server.iconTextureObject != null) {
            mc.getTextureManager().bindTexture(server.iconResourceLocation);
            Images.rounded(x, y, ICON, ICON, Style.ROUND, 0, 0, 1, 1, Fade.get());
            return;
        }
        Rects.rounded(x, y, ICON, ICON, Style.ROUND, Fade.color(Palette.BOX));
        SERVER.middle(x + ICON / 2, y + ICON / 2, 14, Fade.color(Palette.TEXT));
    }

    private void arrows(ServerData server, int x, int y, boolean upper) {
        int at = indexOf(server);
        Rects.rounded(x, y, ICON, ICON, Style.ROUND, Fade.color(0xB0000000));
        if (at > 0) {
            UP.middle(x + ICON / 2, y + 7, 12, Fade.color(upper ? Palette.TEXT : Colors.fade(Palette.TEXT, 0.5)));
        }
        if (at < servers.countServers() - 1) {
            DOWN.middle(x + ICON / 2, y + 19, 12, Fade.color(upper ? Colors.fade(Palette.TEXT, 0.5) : Palette.TEXT));
        }
    }

    private void bars(long ping, int x, int y) {
        int full = ping < 0 ? 0 : ping < 150 ? 4 : ping < 300 ? 3 : ping < 600 ? 2 : 1;
        int moving = ping == -2L ? (int) (Clock.now() / 150 % 4) : -1;
        for (int i = 0; i < 4; i++) {
            double see = i < full || i == moving ? 1 : 0.25;
            int tall = 2 + i * 2;
            Rects.rounded(x + i * 3, y + 8 - tall, 2, tall, 0.5, Fade.color(Colors.fade(Palette.TEXT, see)));
        }
    }

    private void tooltip(int mouseX, int mouseY) {
        String[] names = players.split("\n");
        int wide = 0;
        for (String name : names) {
            wide = Math.max(wide, TopBar.SMALL.width(name.replaceAll("\u00A7.", "")));
        }
        int tall = names.length * 10 + 8;
        int x = Math.max(4, Math.min(mouseX - wide - 20, width - wide - 16));
        int y = Math.max(4, Math.min(mouseY, height - tall - 4));
        Rects.rounded(x, y, wide + 12, tall, Style.ROUND, Fade.color(0xF5181B22));
        for (int i = 0; i < names.length; i++) {
            ColorText.draw(TopBar.SMALL, names[i], x + 6, y + 5 + i * 10, wide + 2, Palette.TEXT);
        }
    }

    private int left() {
        return width / 2 - 155;
    }

    private boolean moves() {
        return bar.search.isEmpty();
    }

    private int indexOf(Object server) {
        for (int i = 0; i < servers.countServers(); i++) {
            if (servers.getServerData(i) == server) {
                return i;
            }
        }
        return -1;
    }

    private List<Object> shown() {
        List<Object> found = new ArrayList<Object>();
        for (int i = 0; i < servers.countServers(); i++) {
            ServerData server = servers.getServerData(i);
            if (bar.search.matches(server.serverName)
                    || !server.hideAddress && bar.search.matches(server.serverIP)) {
                found.add(server);
            }
        }
        for (int i = 0; i < shared.countServers(); i++) {
            if (bar.search.matches(shared.getServer(i).getLanServerMotd())) {
                found.add(shared.getServer(i));
            }
        }
        return found;
    }

    private int rowAt(int mouseX, int mouseY) {
        int at = list.mouse(mouseX, mouseY) - TOP - 6;
        if (at < 0 || at % STEP >= ROW || at / STEP >= shown().size() || mouseX < left() || mouseX >= left() + WIDE) {
            return -1;
        }
        return at / STEP;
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
        } else if (direct.click(mouseX, mouseY)) {
            open(Doing.DIRECT, "", "");
        } else if (add.click(mouseX, mouseY)) {
            open(Doing.ADDING, I18n.format("selectServer.defaultName"), "");
        } else if (world.click(mouseX, mouseY)) {
            sound();
            mc.displayGuiScreen(LANServerController.supported()
                    ? GuiScreenLANInfo.showLANInfoScreen(new GuiScreenLANConnect(this))
                    : new GuiScreenLANNotSupported(this));
        } else if (refresh.click(mouseX, mouseY)) {
            sound();
            refresh();
        } else if (cancel.click(mouseX, mouseY)) {
            sound();
            mc.displayGuiScreen(parent);
        } else if (picked != null && join.click(mouseX, mouseY)) {
            sound();
            join();
        } else if (picked instanceof ServerData && edit.click(mouseX, mouseY)) {
            ServerData server = (ServerData) picked;
            open(Doing.EDITING, server.serverName, server.serverIP);
        } else if (picked instanceof ServerData && delete.click(mouseX, mouseY)) {
            sound();
            doing = Doing.DELETING;
            String text = "'" + ((ServerData) picked).serverName + "' " + I18n.format("selectServer.deleteWarning");
            mc.displayGuiScreen(new GuiYesNo(this, I18n.format("selectServer.deleteQuestion"), text,
                    I18n.format("selectServer.deleteButton"), I18n.format("gui.cancel"), 0));
        }
    }

    private void open(Doing next, String name, String address) {
        sound();
        doing = next;
        typed = new ServerData(name, address, false);
        if (next == Doing.EDITING) {
            typed.copyFrom((ServerData) picked);
        }
        mc.displayGuiScreen(
                next == Doing.DIRECT ? new GuiScreenServerList(this, typed) : new GuiScreenAddServer(this, typed));
    }

    public void confirmClicked(boolean yes, int id) {
        Doing was = doing;
        doing = Doing.NOTHING;
        if (yes && was == Doing.DIRECT) {
            mc.displayGuiScreen(new GuiConnecting(this, mc, typed));
            return;
        }

        if (yes && was != Doing.NOTHING) {
            if (was == Doing.DELETING) {
                servers.removeServerData(indexOf(picked));
            } else {
                if (!typed.enableCookies) {
                    ServerCookieDataStore.clearCookie(typed.serverIP);
                }
                if (was == Doing.ADDING) {
                    servers.addServerData(typed);
                } else {
                    ((ServerData) picked).copyFrom(typed);
                }
            }
            servers.saveServerList();
            load();
        }
        mc.displayGuiScreen(this);
    }

    private void refresh() {
        if (Clock.now() - lastRefresh > 700) {
            lastRefresh = Clock.now();
            load();
        }
    }

    private void join() {
        if (picked instanceof ServerData) {
            mc.displayGuiScreen(new GuiConnecting(this, mc, (ServerData) picked));
        } else {
            LANServerList.LanServer server = (LANServerList.LanServer) picked;
            mc.loadingScreen.resetProgressAndMessage("Connecting to '" + server.getLanServerMotd() + "'...");
            mc.displayGuiScreen(
                    new GuiScreenLANConnecting(this, server.getLanServerCode(), server.getLanServerRelay()));
        }
    }

    private void sound() {
        mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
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
        int at = rowAt(mouseX, mouseY);
        if (at < 0) {
            return;
        }

        Object row = shown().get(at);
        if (row instanceof ServerData && moves() && mouseX < left() + 5 + ICON) {
            int inside = (list.mouse(mouseX, mouseY) - TOP - 6) % STEP;
            swap(at, inside < ROW / 2 ? at - 1 : at + 1);
            return;
        }
        boolean twice = row == picked && Clock.now() - lastClick < 400;
        lastClick = Clock.now();
        picked = row;
        if (twice) {
            join();
        }
    }

    private boolean swap(int from, int to) {
        if (from < 0 || to < 0 || from >= servers.countServers() || to >= servers.countServers()) {
            return false;
        }
        servers.swapServers(from, to);
        return true;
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
        } else if (code == KeyboardConstants.KEY_F5) {
            refresh();
        } else if (code == KeyboardConstants.KEY_RETURN) {
            if (picked != null) {
                join();
            }
        } else if (code == KeyboardConstants.KEY_UP || code == KeyboardConstants.KEY_DOWN) {
            arrow(code == KeyboardConstants.KEY_UP ? -1 : 1);
        } else if (bar.search.key(letter, code)) {
            list.top();
            picked = null;
        }
    }

    private void arrow(int by) {
        List<Object> shown = shown();
        int at = shown.indexOf(picked);
        if (isShiftKeyDown()) {
            if (moves() && picked instanceof ServerData && swap(at, at + by)) {
                list.show((at + by) * STEP, ROW);
            }
            return;
        }
        int next = at < 0 ? 0 : at + by;
        if (next >= 0 && next < shown.size()) {
            picked = shown.get(next);
            list.show(next * STEP, ROW);
        }
    }
}
