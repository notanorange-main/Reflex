/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.armor;

import java.util.ArrayList;
import java.util.List;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import reflex.client.feature.gui.hudeditor.HudEditor;
import reflex.client.feature.hud.Background;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.Setting;
import reflex.client.feature.module.setting.ColorSetting;
import reflex.client.feature.module.setting.SwitchSetting;
import velour.base.color.Colors;
import velour.base.draw.Rects;

public class ArmorModule extends Module {
    private final Setting layout = new Setting("Layout", "Down", "Across");
    private final Setting shows = new Setting("Shows", "Number", "%", "Off");
    private final SwitchSetting bar = new SwitchSetting("Bar", true);
    private final SwitchSetting held = new SwitchSetting("Held item", true);
    private final SwitchSetting damage = new SwitchSetting("Color by damage", true);
    private final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF);
    private final SwitchSetting shadow = new SwitchSetting("Shadow", true);
    private final SwitchSetting background = new SwitchSetting("Background", false);
    private final Background back;
    private List<ItemStack> sample;

    public ArmorModule() {
        super("Armor");
        addSetting(layout);
        addSetting(shows);
        addSetting(bar);
        addSetting(held);
        addSetting(damage);
        addSetting(color);
        addSetting(shadow);
        addSetting(background);
        back = new Background(this, 0xFF000000, 45);
        back.onlyWhen(background, 1);
        anchor = 5;
        x = -2;
    }

    private List<ItemStack> items() {
        if (mini) {
            return sample().subList(0, 4);
        }

        Minecraft mc = Minecraft.getMinecraft();
        List<ItemStack> items = new ArrayList<ItemStack>();
        EntityPlayerSP player = mc.thePlayer;
        if (player != null) {
            for (int i = 3; i >= 0; i--) {
                if (player.inventory.armorInventory[i] != null) {
                    items.add(player.inventory.armorInventory[i]);
                }
            }
            if (held.isOn() && player.getHeldItem() != null) {
                items.add(player.getHeldItem());
            }
        }
        if (items.isEmpty() && mc.currentScreen instanceof HudEditor) {
            return sample().subList(0, held.isOn() ? 5 : 4);
        }
        return items;
    }

    private List<ItemStack> sample() {
        if (sample == null) {
            sample = new ArrayList<ItemStack>();
            sample.add(new ItemStack(Items.diamond_helmet, 1, 29));
            sample.add(new ItemStack(Items.diamond_chestplate, 1, 206));
            sample.add(new ItemStack(Items.diamond_leggings, 1, 327));
            sample.add(new ItemStack(Items.diamond_boots, 1, 378));
            sample.add(new ItemStack(Items.diamond_sword, 1, 391));
        }
        return sample;
    }

    private static double left(ItemStack item) {
        return 1 - item.getItemDamage() / (double) item.getMaxDamage();
    }

    private String label(ItemStack item) {
        if (mini || shows.index == 2) {
            return "";
        }
        if (!item.isItemStackDamageable()) {
            return item.stackSize > 1 ? String.valueOf(item.stackSize) : "";
        }
        return shows.index == 0 ? String.valueOf(item.getMaxDamage() - item.getItemDamage())
                : Math.round(left(item) * 100) + "%";
    }

    private int each(ItemStack item) {
        String label = label(item);
        return label.isEmpty() ? 16 : 19 + Minecraft.getMinecraft().fontRendererObj.getStringWidth(label);
    }

    public void draw() {
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer font = mc.fontRendererObj;
        List<ItemStack> items = items();
        if (background.isOn() && !mini && !items.isEmpty()) {
            Rects.rounded(x - 2, y - 2, getWidth() + 4, getHeight() + 4, 3, back.get());
        }

        int left = x;
        int top = y;
        for (int i = 0; i < items.size(); i++) {
            ItemStack item = items.get(i);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableDepth();
            RenderHelper.enableGUIStandardItemLighting();
            mc.getRenderItem().renderItemAndEffectIntoGUI(item, left, top);
            if (bar.isOn() && !mini && item.isItemDamaged()) {
                mc.getRenderItem().renderItemOverlayIntoGUI(font, item, left, top, "");
            }
            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableRescaleNormal();
            GlStateManager.disableDepth();

            String label = label(item);
            if (!label.isEmpty()) {
                boolean worn = damage.isOn() && item.isItemStackDamageable();
                int shade = worn ? Colors.hsv(left(item) / 3, 0.65, 1) : color.color();
                font.drawString(label, (float) (left + 19), (float) (top + 4), shade, shadow.isOn());
            }

            if (mini) {
                left = x + (i + 1) / 2 * 17;
                top = y + (i + 1) % 2 * 17;
            } else if (layout.index == 1) {
                left += each(item) + 4;
            } else {
                top += 17;
            }
        }
        GlStateManager.enableDepth();
    }

    public int getWidth() {
        if (mini) {
            return 33;
        }
        int total = 0;
        int widest = 0;
        for (ItemStack item : items()) {
            total += each(item) + 4;
            widest = Math.max(widest, each(item));
        }
        return layout.index == 1 ? Math.max(0, total - 4) : widest;
    }

    public int getHeight() {
        if (mini) {
            return 33;
        }
        return layout.index == 1 ? 16 : Math.max(0, items().size() * 17 - 1);
    }
}
