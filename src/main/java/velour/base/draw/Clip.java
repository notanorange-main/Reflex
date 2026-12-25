/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.draw;

import static net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL.*;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import velour.base.gl.Matrix;

/**
 * Clipper for clipping
 */
public class Clip {
    public static void start(double x, double y, double w, double h) {
        Matrix.read();

        double x1 = Matrix.screenX(x, y);
        double x2 = Matrix.screenX(x + w, y + h);
        double y1 = Matrix.screenY(x, y);
        double y2 = Matrix.screenY(x + w, y + h);

        int left = (int) Math.round(Math.min(x1, x2));
        int bottom = (int) Math.round(Math.min(y1, y2));
        int wide = (int) Math.round(Math.max(x1, x2)) - left;
        int tall = (int) Math.round(Math.max(y1, y2)) - bottom;

        _wglEnable(GL_SCISSOR_TEST);
        _wglScissor(left, bottom, Math.max(0, wide), Math.max(0, tall));
    }

    public static void stop() {
        _wglDisable(GL_SCISSOR_TEST);
    }
}
