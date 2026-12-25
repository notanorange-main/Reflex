/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.effect;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;

/**
 * finds how the cam turned from last frame
 */
public class CameraTurn {
    private static final double TOO_FAR = 1.0;

    private final float[] view = new float[16];
    private final float[] last = new float[16];

    public double x;
    public double y;
    public double z;

    public boolean read() {
        System.arraycopy(view, 0, last, 0, 16);
        GlStateManager.getFloat(GL_MODELVIEW_MATRIX, view);

        double turnX = (spin(2, 1) - spin(1, 2)) / 2;
        double turnY = (spin(0, 2) - spin(2, 0)) / 2;
        double turnZ = (spin(1, 0) - spin(0, 1)) / 2;

        double sin = Math.sqrt(turnX * turnX + turnY * turnY + turnZ * turnZ);
        double angle = Math.atan2(sin, (spin(0, 0) + spin(1, 1) + spin(2, 2) - 1) / 2);
        double fix = sin > 0.000001 ? angle / sin : 0;

        x = turnX * fix;
        y = turnY * fix;
        z = turnZ * fix;
        return angle < TOO_FAR;
    }

    private double spin(int row, int col) {
        return (double) last[row] * view[col] + (double) last[4 + row] * view[4 + col]
                + (double) last[8 + row] * view[8 + col];
    }
}
