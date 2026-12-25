/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.zoom;

import reflex.client.feature.module.Module;
import velour.base.motion.Animation;
import velour.v1.theme.Style;

/**
 * smooth zoom
 */
public class SmoothZoomModule extends Module {
    private static final Animation zoom = Style.slide();

    private static SmoothZoomModule instance;

    public SmoothZoomModule() {
        super("Smooth Zoom");
        instance = this;
        enabled = true;
    }

    public static float smooth(float fov) {
        if (instance == null || !instance.enabled || zoom.get() == 0) {
            zoom.set(fov);
        } else {
            zoom.to(fov);
        }
        return (float) zoom.get();
    }
}