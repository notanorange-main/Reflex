/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.gl;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;

public class Matrix {
    private static final float[] model = new float[16];
    private static final float[] projection = new float[16];

    static final float[] right = new float[4];
    static final float[] down = new float[4];
    static final float[] start = new float[4];

    public static void read() {
        GlStateManager.getFloat(GL_MODELVIEW_MATRIX, model);
        GlStateManager.getFloat(GL_PROJECTION_MATRIX, projection);
        column(right, 0);
        column(down, 1);
        column(start, 3);
    }

    public static double scale() {
        Minecraft mc = Minecraft.getMinecraft();
        return Math.hypot(right[0] * mc.displayWidth / 2, right[1] * mc.displayHeight / 2);
    }
    public static double screenX(double x, double y) {
        return (start[0] + right[0] * x + down[0] * y + 1) / 2 * Minecraft.getMinecraft().displayWidth;
    }

    public static double screenY(double x, double y) {
        return (start[1] + right[1] * x + down[1] * y + 1) / 2 * Minecraft.getMinecraft().displayHeight;
    }

    private static void column(float[] out, int col) {
        for (int row = 0; row < 4; row++) {
            out[row] = 0.0f;
            for (int i = 0; i < 4; i++) {
                out[row] += projection[i * 4 + row] * model[col * 4 + i];
            }
        }
    }
}
