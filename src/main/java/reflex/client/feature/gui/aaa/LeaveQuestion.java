/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.aaa;

import net.minecraft.client.gui.GuiScreen;
import velour.v1.ui.Button;
import velour.v1.ui.Panel;

/**
 * the are you sure you want to leave this server? menu
 * open it w/ mc.displayGuiScreen(new LeaveQuestion())
 */
public class LeaveQuestion extends GuiScreen {
    private static final int WIDTH = 210;
    private static final int HEIGHT = 56;

    private final Panel panel = new Panel("Are you sure you want to leave this server?", WIDTH, HEIGHT);
    //true = the red one
    private final Button cancel = new Button("Cancel", false);
    private final Button leave = new Button("Leave", true);

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // its done sliding so go back to the game
        if (panel.gone()) {
            mc.displayGuiScreen(null);
            return;
        }

        //middle of the screen
        int x = (width - WIDTH) / 2;
        int y = (height - HEIGHT) / 2;

        // everything b4 end() slides + fades w/ the panel
        panel.begin(x, y);
        cancel.draw(x + 10, y + 26, 91, mouseX, mouseY);
        leave.draw(x + 107, y + 26, 93, mouseX, mouseY);
        panel.end();
    }

    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (cancel.click(mouseX, mouseY)) {
            //put what cancel does here
        }
        if (leave.click(mouseX, mouseY)) {
            //put what leave does here
        }
    }

    protected void keyTyped(char letter, int code) {
        //esc makes it slide away instead of jst disappearing
        if (code == 1) {
            panel.close();
        }
    }

    //game doesnt pause cuz of this
    public boolean doesGuiPauseGame() {
        return false;
    }
}
