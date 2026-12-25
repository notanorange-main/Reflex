/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.bossbar;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.util.ResourceLocation;
import reflex.client.feature.gui.hudeditor.HudEditor;
import reflex.client.feature.hud.Background;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.Setting;
import reflex.client.feature.module.setting.ColorSetting;
import reflex.client.feature.module.setting.SwitchSetting;
import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.motion.Follow;
import velour.v2.theme.Style;

public class BossBarModule extends Module {
    private static final ResourceLocation ICONS = new ResourceLocation("textures/gui/icons.png");
    private static final int WIDE = 182;
    private static final int PINK = 0xFFEC00B8;
    private static final int DARK_PINK = 0xFF570044;
    private static final double[] BAR = { 0.31, 1, 0.78, 0.59, 0.31 };
    private static final double[] EMPTY = { 0.44, 0.84, 0.66, 0.84, 0.44 };

    private static BossBarModule instance;

    private final Setting style = new Setting("Style", "Reflex", "Vanilla");
    private final ColorSetting textColor = new ColorSetting("Text color", 0xFFFFFFFF);
    private final ColorSetting barColor = new ColorSetting("Bar color", 0xFFFFFFFF);
    private final ColorSetting vanillaColor = new ColorSetting("Vanilla bar color", PINK);
    private final ColorSetting vanillaBack = new ColorSetting("Vanilla background", DARK_PINK);
    private final Background back;
    private final SwitchSetting name = new SwitchSetting("Name", true);
    private final SwitchSetting percent = new SwitchSetting("Percent", false);
    private final SwitchSetting shadow = new SwitchSetting("Shadow", true);
    private final Follow health = Style.chase();

    public BossBarModule() {
        super("Boss Bar");
        addSetting(style);
        addSetting(textColor);
        addSetting(barColor);
        addSetting(vanillaColor);
        addSetting(vanillaBack);
        back = new Background(this, 0xFFFFFFFF, 22);
        barColor.onlyWhen(style, 0);
        back.onlyWhen(style, 0);
        vanillaColor.onlyWhen(style, 1);
        vanillaBack.onlyWhen(style, 1);
        addSetting(name);
        addSetting(percent);
        addSetting(shadow);
        anchor = 1;
        y = 2;
        instance = this;
    }

    public static boolean on() {
        return instance != null && instance.enabled;
    }

    private static boolean boss() {
        return BossStatus.bossName != null && BossStatus.statusBarTime > 0;
    }

    private String title(double part) {
        if (mini) {
            return "Boss";
        }
        String text = name.isOn() ? boss() ? BossStatus.bossName : "Ender Dragon" : "";
        if (percent.isOn()) {
            text += (text.isEmpty() ? "" : " ") + (int) Math.ceil(part * 100) + "%";
        }
        return text;
    }

    public void draw() {
        Minecraft mc = Minecraft.getMinecraft();
        if (!boss() && !mini && !(mc.currentScreen instanceof HudEditor)) {
            return;
        }

        double part = boss() ? Math.max(0, Math.min(1, BossStatus.healthScale)) : 0.8;
        health.to(part);
        int wide = getWidth();
        int top = y + getHeight() - 5;

        String title = title(part);
        if (!title.isEmpty()) {
            FontRenderer font = mc.fontRendererObj;
            font.drawString(title, (float) (x + (wide - font.getStringWidth(title)) / 2), (float) y, textColor.color(),
                    shadow.isOn());
        }

        if (style.index == 1 && !mini) {
            vanilla(top, 74, wide, vanillaBack.color(), DARK_PINK, EMPTY);
            vanilla(top, 79, (int) (health.get() * wide), vanillaColor.color(), PINK, BAR);
            return;
        }

        Rects.rounded(x, top, wide, 5, 2.5, back.get());
        if (health.get() > 0.005) {
            Rects.rounded(x, top, Math.max(5, wide * health.get()), 5, 2.5, barColor.color());
        }
    }

    private void vanilla(int top, int row, int wide, int color, int normal, double[] shades) {
        if (wide <= 0) {
            return;
        }
        if (color == normal) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableBlend();
            Minecraft.getMinecraft().getTextureManager().bindTexture(ICONS);
            Gui.drawModalRectWithCustomSizedTexture(x, top, 0, row, wide, 5, 256, 256);
            GlStateManager.disableBlend();
            return;
        }

        int edge = Colors.mix(0xFF000000, color, shades[0]);
        int right = Math.min(wide, WIDE - 1);
        Rects.fill(x, top + 1, wide, 3, edge);
        for (int i = 0; i < 5; i++) {
            Rects.fill(x + 1, top + i, right - 1, 1, Colors.mix(0xFF000000, color, shades[i]));
        }
    }

    public int getWidth() {
        return mini ? 60 : WIDE;
    }

    public int getHeight() {
        return name.isOn() || percent.isOn() || mini ? 16 : 5;
    }
}
