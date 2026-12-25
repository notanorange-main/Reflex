/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.hud;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import velour.base.draw.Transform;

/**
 *draws iitems
 */
public class HudItem {
    private final ItemStack stack;

    public HudItem(ItemStack stack) {
        this.stack = stack;
    }

    public HudItem(Item item, int meta) {
        this(new ItemStack(item, 1, meta));
    }

    public void draw(double x, double y, double size) {
        Transform.push();
        Transform.move(x, y);
        Transform.scale(0, 0, size / 16);

        GlStateManager.enableRescaleNormal();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ZERO);
        RenderHelper.enableGUIStandardItemLighting();
        Minecraft.getMinecraft().getRenderItem().renderItemAndEffectIntoGUI(stack, 0, 0);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();

        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
        Transform.pop();
    }
}
