/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.chat;

import reflex.client.feature.module.Module;

/**
 * The mod for smooth chat
 */
public class SmoothChatModule extends Module {
    private static SmoothChatModule instance;

    public SmoothChatModule() {
        super("Smooth Chat");
        instance = this;
    }

    public static boolean on() {
        return instance != null && instance.enabled;
    }
}