/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.look;

import net.lax1dude.eaglercraft.v1_8.internal.KeyboardConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;

public class FreelookModule extends LookModule {
    private static FreelookModule instance;

    private float yaw;
    private float pitch;

    private Entity turned;
    private float oldYaw;
    private float oldPitch;
    private float oldPrevYaw;
    private float oldPrevPitch;

    public FreelookModule() {
        super("Freelook", KeyboardConstants.KEY_V);
        instance = this;
    }

    protected int view() {
        return 1;
    }

    protected void start() {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        yaw = player.rotationYaw;
        pitch = player.rotationPitch;
    }

    public static void tick() {
        if (instance != null) {
            instance.update();
        }
    }

    public static boolean turn(float x, float y) {
        if (instance == null || !instance.looking()) {
            return false;
        }
        instance.yaw += x * 0.15f;
        instance.pitch = Math.max(-90, Math.min(90, instance.pitch - y * 0.15f));
        return true;
    }

    public static void startCamera(Entity entity) {
        if (instance != null && instance.looking() && entity == Minecraft.getMinecraft().thePlayer) {
            instance.turnCamera(entity);
        }
    }

    private void turnCamera(Entity entity) {
        turned = entity;
        oldYaw = entity.rotationYaw;
        oldPitch = entity.rotationPitch;
        oldPrevYaw = entity.prevRotationYaw;
        oldPrevPitch = entity.prevRotationPitch;
        entity.rotationYaw = entity.prevRotationYaw = yaw;
        entity.rotationPitch = entity.prevRotationPitch = pitch;
    }

    public static void stopCamera() {
        if (instance != null && instance.turned != null) {
            Entity entity = instance.turned;
            entity.rotationYaw = instance.oldYaw;
            entity.rotationPitch = instance.oldPitch;
            entity.prevRotationYaw = instance.oldPrevYaw;
            entity.prevRotationPitch = instance.oldPrevPitch;
            instance.turned = null;
        }
    }

    public static float headPitch(Entity entity, float partialTicks, float pitch) {
        if (instance == null || instance.turned != entity) {
            return pitch;
        }
        return instance.oldPrevPitch + (instance.oldPitch - instance.oldPrevPitch) * partialTicks;
    }
}
