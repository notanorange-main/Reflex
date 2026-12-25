/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */
package reflex.client.feature.gui.mainmenu;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.Display;
import net.lax1dude.eaglercraft.v1_8.EagUtils;
import net.lax1dude.eaglercraft.v1_8.Keyboard;
import net.lax1dude.eaglercraft.v1_8.Mouse;
import net.lax1dude.eaglercraft.v1_8.Touch;
import net.lax1dude.eaglercraft.v1_8.internal.EnumTouchEvent;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformRuntime;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;
import velour.base.motion.Clock;

public class Loading {
    private static final double TOTAL = 88000;

    private static final double PAGE = 0.3;

    private static boolean on;
    private static boolean page;
    private static double rested;
    private static int steps;
    private static double last;

    public static void start() {
        Intro intro = MainMenu.intro;
        MenuMusic.load();
        page = PlatformRuntime.hasPageIntro();
        if (page) {
            intro.onPage();
            PlatformRuntime.pageProgress(PAGE);
            on = true;
            return;
        }
        Display.setVSync(Display.isVSyncSupported());
        frame();
        PlatformRuntime.hideLaunchScreen();

        while (!intro.atBar()) {
            if (Display.isCloseRequested()) {
                Minecraft.getMinecraft().shutdown();
                return;
            }
            if (pressed()) {
                intro.press();
            }
            frame();
        }
        Display.setVSync(false);
        on = true;
    }

    public static void step(int worth) {
        if (!on) {
            return;
        }
        steps += worth;
        if (page) {
            tellPage();
        } else if (Clock.now() - last >= 16) {
            MainMenu.intro.fill(Math.min(0.97, steps / TOTAL));
            frame();
        }
    }

    private static void tellPage() {
        double now = Clock.now();
        if (now - last >= 30) {
            last = now;
            PlatformRuntime.pageProgress(PAGE + (0.97 - PAGE) * Math.min(1, steps / TOTAL));
        }
        if (now - rested >= 300) {
            EagUtils.sleep(1);
            rested = Clock.now();
        }
    }

    public static void done() {
        on = false;
        if (page) {
            PlatformRuntime.pageProgress(1);
        }
        MainMenu.intro.loaded();
    }

    private static boolean pressed() {
        boolean yes = false;
        while (Keyboard.next()) {
            yes |= Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent();
        }
        while (Mouse.next()) {
            yes |= Mouse.getEventButtonState();
        }
        while (Touch.next()) {
            yes |= Touch.getEventType() == EnumTouchEvent.TOUCHEND;
        }
        return yes;
    }

    private static void frame() {
        Minecraft mc = Minecraft.getMinecraft();
        Display.checkContextLost();
        mc.updateDisplayMode();
        int width = mc.scaledResolution.getScaledWidth();
        int height = mc.scaledResolution.getScaledHeight();

        GlStateManager.viewport(0, 0, mc.displayWidth, mc.displayHeight);
        GlStateManager.matrixMode(GL_PROJECTION);
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0D, mc.scaledResolution.getScaledWidth_double(),
                mc.scaledResolution.getScaledHeight_double(), 0.0D, 1000.0D, 3000.0D);
        GlStateManager.matrixMode(GL_MODELVIEW);
        GlStateManager.loadIdentity();
        GlStateManager.translate(0.0F, 0.0F, -2000.0F);
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(GL_GREATER, 0.1F);
        GlStateManager.clearDepth(1.0f);
        GlStateManager.depthFunc(GL_LEQUAL);
        GlStateManager.clear(GL_DEPTH_BUFFER_BIT);

        MainMenu.intro.tick();
        MainMenu.world(0, 0);
        MainMenu.intro.draw(width, height, 1);
        Display.update();
        last = Clock.now();
    }
}
