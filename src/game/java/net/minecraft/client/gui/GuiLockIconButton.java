package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import reflex.client.feature.gui.Restyle;
import velour.base.svg.Svg;

/**+
 * This portion of EaglercraftX contains deobfuscated Minecraft 1.8 source code.
 * 
 * Minecraft 1.8.8 bytecode is (c) 2015 Mojang AB. "Do not distribute!"
 * Mod Coder Pack v9.18 deobfuscation configs are (c) Copyright by the MCP Team
 * 
 * EaglercraftX 1.8 patch files (c) 2022-2025 lax1dude, ayunami2000. All Rights Reserved.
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
public class GuiLockIconButton extends GuiButton {
	private static final Svg LOCKED = new Svg("lock", false);
	private static final Svg OPEN = new Svg("lock-open", false);
	private boolean field_175231_o = false;

	public GuiLockIconButton(int parInt1, int parInt2, int parInt3) {
		super(parInt1, parInt2, parInt3, 20, 20, "");
	}

	public boolean func_175230_c() {
		return this.field_175231_o;
	}

	public void func_175229_b(boolean parFlag) {
		this.field_175231_o = parFlag;
	}

	/**+
	 * Draws this button to the screen.
	 */
	public void drawButton(Minecraft minecraft, int i, int j) {
		if (this.visible) {
			this.drawBox(minecraft, i, j);
			Restyle.icon(this.field_175231_o ? LOCKED : OPEN, this.xPosition, this.yPosition, this.width, this.height,
					this.enabled);
		}
	}
}
