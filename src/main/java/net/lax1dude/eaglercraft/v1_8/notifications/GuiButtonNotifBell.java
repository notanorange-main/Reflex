/*
 * Copyright (c) 2024 lax1dude. All Rights Reserved.
 * 
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED.
 * IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT,
 * INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT
 * NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
 * WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 * 
 */

package net.lax1dude.eaglercraft.v1_8.notifications;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import reflex.client.feature.gui.Restyle;
import velour.base.draw.Rects;
import velour.base.svg.Svg;

public class GuiButtonNotifBell extends GuiButton {

	private static final Svg BELL = new Svg("bell", false);

	private int unread = 0;

	public GuiButtonNotifBell(int buttonID, int xPos, int yPos) {
		super(buttonID, xPos, yPos, 20, 20, "");
	}

	public void setUnread(int num) {
		unread = num;
	}

	public void drawButton(Minecraft minecraft, int i, int j) {
		if (this.visible) {
			this.drawBox(minecraft, i, j);
			Restyle.icon(BELL, this.xPosition, this.yPosition, this.width, this.height, this.enabled);
			if (unread > 0) {
				String count = unread > 99 ? "99" : Integer.toString(unread);
				int wide = Restyle.width(count) + 4;
				Rects.rounded(this.xPosition + this.width - wide + 3, this.yPosition - 3, wide, 10, 5, 0xFFD8404F);
				Restyle.centered(count, this.xPosition + this.width - wide / 2.0 + 3, this.yPosition - 2, 0xFFFFFF);
			}
		}
	}
}
