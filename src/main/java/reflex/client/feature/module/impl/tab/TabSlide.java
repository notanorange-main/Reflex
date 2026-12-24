/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.tab;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import net.minecraft.client.Minecraft;

/**
 * Makes the tab list slide down and back up smoothly
 **/

public class TabSlide {

    //How long the slide takes
    private static float TIME = 150;

    private static float progress;
    //When the last frame was
    private static long last;

    //How tall the list i
    private static int playerNameHeight() {
        int players = Minecraft.getMinecraft().thePlayer.sendQueue.getPlayerInfoMap().size();
        int rows = players;
        int columns =1;


        //Only 20 names fit in one column
        while (rows > 20) {
            columns++;
            rows = (players + columns -1) / columns;
        }

        //each is 9px tall, the extra 40 is for extra room <3
        return rows * 9 + 40;
    }

    //Goes b4 the lsit draws, false means no draw
    public static boolean pushIt(boolean held) {
        long now = Minecraft.getSystemTime();

        //How far to mvoe since last frame
        float step = Math.min(0.1f, (now - last) / TIME);
        last = now;

        //Down while tab is held, back up when u let go
        if (held) {
            progress  = Math.min(1f, progress + step);
        } else {
            progress = Math.max(0f, progress - step);
        }

        if (progress <= 0f) {
            return false;
        }

        //Slows it down near the bottomish
        float amountLeft = 1f - progress;
        float ease = 1f - amountLeft * amountLeft * amountLeft;

        GlStateManager.pushMatrix();
        GlStateManager.translate(0f, -playerNameHeight() * (1f - ease), 0f);

        return true;
    }

    public static boolean moving() {
        boolean held = Minecraft.getMinecraft().gameSettings.keyBindPlayerList.isKeyDown();
        return held ? progress < 1f : progress > 0f;
    }

    //Puts it back so nothing else moves
    public static void pop() {
        GlStateManager.popMatrix();
    }
}
