/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.mainmenu;

import java.io.IOException;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.Keyboard;
import net.lax1dude.eaglercraft.v1_8.Mouse;
import net.lax1dude.eaglercraft.v1_8.internal.EnumCursorType;
import net.lax1dude.eaglercraft.v1_8.internal.KeyboardConstants;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformRuntime;
import net.lax1dude.eaglercraft.v1_8.profanity_filter.GuiScreenContentWarning;
import net.lax1dude.eaglercraft.v1_8.profile.EaglerProfile;
import net.lax1dude.eaglercraft.v1_8.profile.GuiScreenEditProfile;
import net.lax1dude.eaglercraft.v1_8.sp.gui.GuiScreenIntegratedServerStartup;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import reflex.client.Reflex;
import velour.base.color.Colors;
import velour.base.draw.Images;
import velour.base.draw.Rects;
import velour.base.effect.Panorama;
import velour.base.font.Font;
import velour.base.motion.Animation;
import velour.base.motion.Clock;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;

public class MainMenu extends GuiMainMenu {
    private static final Font FONT = new Font("inter", 8, 2.91);

    private static final String[] NAMES = { "Singleplayer", "Multiplayer", "Open Mods", "Settings" };
    private static final int WIDE = 130;
    private static final int TALL = 18;
    private static final int GAP = 2;
    private static final int PROFILE = NAMES.length;
    private static final int NEWS = PROFILE + 1;

    static final Intro intro = new Intro();
    private static boolean started;
    private static GuiScreen after;

    private final WhatsNew news = new WhatsNew();
    private final Animation[] light = new Animation[NEWS + 1];
    private final double[] clicked = new double[NEWS + 1];

    public MainMenu() {
        for (int i = 0; i < light.length; i++) {
            light[i] = Style.slide();
        }
    }

    public static MainMenu start(GuiScreen next) {
        started = true;
        after = next instanceof GuiMainMenu ? null : next;
        return new MainMenu();
    }

    public static boolean waiting() {
        return started && intro.waiting();
    }

    public void initGui() {
        mc.func_181537_a(false);
        PlatformRuntime.saveSongVolume(mc.gameSettings.getSoundLevel(SoundCategory.MASTER)
                * mc.gameSettings.getSoundLevel(SoundCategory.MUSIC));
    }

    public static void drawWorld() {
        intro.tick();
        world(1, 0);
    }

    static void world(double clear, double dim) {
        Panorama.draw(intro.turn(), 1.35 - 0.73 * clear, 0.38 + 0.08 * clear + 0.2 * dim);
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        intro.tick();
        news.tick();

        world(intro.clear() - 0.6 * news.dim(), news.dim());
        double see = 1 - news.gone();
        menu(intro.menu() * see, mouseX, mouseY);
        intro.draw(width, height, see);
        news.draw(width, height, mouseX, mouseY);

        if (news.isOpen() ? news.overClose(mouseX, mouseY) : hovered(mouseX, mouseY) >= 0) {
            Mouse.showCursor(EnumCursorType.HAND);
        }
        if (intro.done() && after != null) {
            GuiScreen next = after;
            after = null;
            mc.displayGuiScreen(next);
        }
    }

    private void menu(double see, int mouseX, int mouseY) {
        int on = hovered(mouseX, mouseY);
        for (int i = 0; i < light.length; i++) {
            light[i].to(i == on ? 1 : 0);
        }
        if (see <= 0) {
            return;
        }

        int text = Colors.fade(Palette.TEXT, see);
        for (int i = 0; i < PROFILE; i++) {
            box(i, see);
            double x = boxX(i) + (boxWidth(i) - FONT.width(NAMES[i])) / 2.0;
            FONT.draw(NAMES[i], x, boxY(i) + TALL / 2.0 + push(i), text);
        }

        box(PROFILE, see);
        double y = boxY(PROFILE) + push(PROFILE);
        head(boxX(PROFILE) + 5, y + 4, see);
        FONT.draw(EaglerProfile.getName(), boxX(PROFILE) + 17, y + 8, text);

        if (!news.showing()) {
            WhatsNew.drawButton(see * (1 - 0.3 * light[NEWS].get()));
        }

        int quiet = Colors.fade(text, 0.6);
        FONT.draw(Reflex.fullName(), 8, height - 10.8, quiet);
        FONT.draw("Eaglercraft 1.8.8", width - 8 - FONT.width("Eaglercraft 1.8.8"), height - 10.8, quiet);
    }

    private void head(double x, double y, double see) {
        mc.getTextureManager().bindTexture(EaglerProfile.getActiveSkinResourceLocation());
        Images.rounded(x, y, 8, 8, 2, 8 / 64.0, 8 / 64.0, 8 / 64.0, 8 / 64.0, see);
        Images.rounded(x, y, 8, 8, 2, 40 / 64.0, 8 / 64.0, 8 / 64.0, 8 / 64.0, see);
    }

    private void box(int index, double see) {
        double bright = 0.14 + 0.1 * light[index].get();
        Rects.rounded(boxX(index), boxY(index) + push(index), boxWidth(index), boxHeight(index), Style.ROUND,
                Colors.fade(0xFFFFFFFF, bright * see));
    }

    private double push(int index) {
        double t = (Clock.now() - clicked[index]) / 200;
        return t < 1 ? Math.sin(t * Math.PI) : 0;
    }

    private int boxX(int index) {
        if (index == PROFILE) {
            return width - boxWidth(PROFILE) - 8;
        }
        if (index == NEWS) {
            return 4;
        }
        return width / 2 - WIDE / 2 + (index == 3 ? WIDE - (WIDE - GAP) / 2 : 0);
    }

    private int boxY(int index) {
        return index < PROFILE ? height / 2 - 10 + (TALL + GAP) * Math.min(index, 2) : 6;
    }

    private int boxWidth(int index) {
        if (index == PROFILE) {
            return FONT.width(EaglerProfile.getName()) + 23;
        }
        if (index == NEWS) {
            return WhatsNew.width();
        }
        return index < 2 ? WIDE : (WIDE - GAP) / 2;
    }

    private int boxHeight(int index) {
        return index < PROFILE ? TALL : 16;
    }

    private int hovered(int mouseX, int mouseY) {
        if (!intro.done() || news.isOpen()) {
            return -1;
        }
        for (int i = 0; i <= NEWS; i++) {
            if (mouseX >= boxX(i) && mouseX < boxX(i) + boxWidth(i) && mouseY >= boxY(i)
                    && mouseY < boxY(i) + boxHeight(i)) {
                return i;
            }
        }
        return -1;
    }

    protected void keyTyped(char letter, int key) {
        if (!intro.done()) {
            if (!Keyboard.isRepeatEvent()) {
                intro.press();
            }
        } else if (key == KeyboardConstants.KEY_ESCAPE) {
            news.show(false);
        }
    }

    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (news.isOpen()) {
            news.click(mouseX, mouseY, button);
            return;
        }
        if (button == 12345) {
            return;
        }
        if (!intro.done()) {
            intro.press();
            return;
        }

        int index = button == 0 ? hovered(mouseX, mouseY) : -1;
        if (index >= 0) {
            clicked[index] = Clock.now();
            mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
            open(index);
        }
    }

    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        news.drag(mouseY);
    }

    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            news.move(wheel > 0 ? -30 : 30);
        }
    }

    private void open(int index) {
        if (index == 0) {
            mc.displayGuiScreen(new GuiScreenIntegratedServerStartup(this));
        } else if (index == 1) {
            GuiScreen servers = new GuiMultiplayer(this);
            boolean warned = mc.gameSettings.hasShownProfanityFilter
                    || EagRuntime.getConfiguration().isForceProfanityFilter();
            mc.displayGuiScreen(warned ? servers : new GuiScreenContentWarning(servers));
        } else if (index == 2) {
            Reflex.INSTANCE.openMods();
        } else if (index == 3) {
            mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));
        } else if (index == PROFILE) {
            mc.displayGuiScreen(new GuiScreenEditProfile(this));
        } else {
            news.show(true);
        }
    }
}
