/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.tab;

import reflex.client.feature.module.Module;

/**
 * The Module for the tab slide
 */
public class TabSlideModule extends Module {
    private static TabSlideModule instance;

    public TabSlideModule() {
        super("Tab Slide");
        enabled = true;
        instance = this;
    }

    public static boolean on() {
        return instance != null && instance.enabled;
    }
}