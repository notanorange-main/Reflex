/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.hudeditor;

import java.util.ArrayList;
import java.util.List;

import reflex.client.feature.hud.impl.custom.Customs;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;
import velour.base.color.Colors;
import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.motion.Animation;
import velour.base.svg.Svg;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.theme.Words;
import velour.v2.ui.Scroll;
import velour.v2.ui.Spot;

public class Library {
    private static final int GAP = 4;
    private static final Svg PLUS = new Svg("plus", false);
    private static final Svg BACK = new Svg("chevron-left", false);

    private final ModuleManager moduleManager;
    private final Module[] kinds = new Module[Customs.KINDS.length];
    private final Scroll list = new Scroll();
    private final Spot back = new Spot();
    private final Animation show = Style.slide();
    private final Animation tab = Style.slide();
    private final Animation tabGlow = Style.slide();
    private final Animation lifted = Style.slide();

    private boolean open;
    private boolean making;
    private int width;
    private int height;
    private int columns;
    private int side;

    public Library(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
        for (int i = 0; i < kinds.length; i++) {
            kinds[i] = Customs.make(Customs.KINDS[i], Customs.KINDS[i]);
        }
    }

    public void resize(int screenWidth, int screenHeight) {
        boolean three = screenHeight < 240 && screenWidth > 300;
        width = three ? 170 : 128;
        columns = three ? 3 : 2;
        side = three ? 50 : 58;
        height = screenHeight - 8;
    }

    public List<Module> cards() {
        List<Module> cards = new ArrayList<Module>();
        if (making) {
            for (Module kind : kinds) {
                cards.add(kind);
            }
            return cards;
        }
        for (Module module : moduleManager.modules) {
            if (module.category.equals("HUD") && !module.custom) {
                cards.add(module);
            }
        }
        cards.add(null);
        for (Module module : moduleManager.modules) {
            if (module.custom) {
                cards.add(module);
            }
        }
        return cards;
    }

    private int cardX(int index) {
        return 4 + (width - side * columns - GAP * (columns - 1)) / 2 + index % columns * (side + GAP);
    }

    private int cardY(int index) {
        return 32 + index / columns * (side + GAP);
    }

    public void draw(int mouseX, int mouseY, boolean lifting) {
        show.to(open ? 1 : 0);
        lifted.to(lifting ? 1 : 0);
        double s = show.get();
        if (s <= 0) {
            return;
        }

        Transform.push();
        Transform.move(-(width + 8) * (1 - s), 0);
        Rects.rounded(4, 4, width, height, Style.PANEL_ROUND, Fade.color(Palette.PANEL));
        if (making) {
            back.set(9, 8, 16, 16);
            Rects.rounded(9, 8, 16, 16, Style.ROUND, Fade.color(back.has(mouseX, mouseY) ? 0x3DFFFFFF : Palette.PANEL));
            BACK.middle(17, 16, 10, Fade.color(Palette.TEXT));
        }
        Words.big(making ? "Custom" : "HUD", making ? 30 : 11, 10.6, Fade.color(Palette.TEXT));

        double before = Fade.get();
        Fade.set(before * (1 - 0.7 * lifted.get()));
        if (!making) {
            Words.right("Drag one out", width - 3, 12.7, Fade.color(Colors.fade(Palette.TEXT, 0.6)));
        }

        List<Module> cards = cards();
        int rows = (cards.size() + columns - 1) / columns;
        list.begin(5, 32, width - 6, height - 34, rows * (side + GAP) - GAP);
        int listY = list.mouse(mouseX, mouseY);
        int over = lifting ? -1 : index(mouseX, listY, cards.size());
        for (int i = 0; i < cards.size(); i++) {
            drawCard(cards.get(i), cardX(i), cardY(i), i == over);
        }
        list.end();
        Fade.set(before);
        Transform.pop();
    }

    private void drawCard(Module module, int x, int y, boolean over) {
        Rects.rounded(x, y, side, side, Style.ROUND, Fade.color(over ? 0x3DFFFFFF : Palette.PANEL));
        double middle = x + side / 2.0;
        if (module == null) {
            PLUS.middle(middle, y + side / 2.0 - 5, 18, Fade.color(Palette.TEXT));
            Words.centered("Custom", middle, y + side - 11.3, Fade.color(Palette.TEXT));
            return;
        }
        if (Fade.get() > 0.4) {
            module.preview(x + 7, y + 8, side - 14, side - 24);
        }
        Words.fit(module.name, middle, y + side - 11.3, side - 6,
                Fade.color(module.enabled ? Palette.TEXT : Palette.QUIET));
        if (module.enabled) {
            Rects.rounded(x + side - 6.5, y + 3.5, 3, 3, 1.5, Fade.color(Palette.TEXT));
        }
    }

    public void drawTab(int mouseX, int mouseY, boolean on, int screenHeight) {
        tab.to(on ? 1 : 0);
        tabGlow.to(onTab(mouseX, mouseY, screenHeight, 1) ? 1 : 0);
        double seen = tab.get();
        if (seen <= 0) {
            return;
        }
        double x = (width + 4) * show.get();
        double wide = 7 + 2 * tabGlow.get();
        double y = screenHeight / 2.0 - 20;
        velour.base.draw.Clip.start(x, 0, wide + 4, screenHeight);
        Rects.rounded(x - 6, y, wide + 6, 40, 4,
                Colors.fade(Fade.color(Colors.mix(Palette.PANEL, 0x3DFFFFFF, tabGlow.get())), seen));
        velour.base.draw.Clip.stop();
        Rects.rounded(x + wide / 2 - 0.75, y + 11, 1.5, 18, 0.75, Colors.fade(Fade.color(Palette.TEXT), seen));
    }

    public boolean onTab(int mouseX, int mouseY, int screenHeight, int slop) {
        double x = (width + 4) * show.get();
        return mouseX >= x - 4 && mouseX < x + 9 + slop && Math.abs(mouseY - screenHeight / 2) < 20 + slop;
    }

    private int index(int mouseX, int listY, int count) {
        for (int i = 0; i < count; i++) {
            if (mouseX >= cardX(i) && mouseX < cardX(i) + side && listY >= cardY(i) && listY < cardY(i) + side) {
                return i;
            }
        }
        return -1;
    }

    public int cardAt(int mouseX, int mouseY) {
        int listY = list.mouse(mouseX, mouseY);
        return open && listY != -9999 ? index(mouseX, listY, cards().size()) : -1;
    }

    public boolean has(int mouseX, int mouseY) {
        return open && mouseX >= 4 && mouseX < width + 4 && mouseY >= 4 && mouseY < height + 4;
    }

    public boolean clickBack(int mouseX, int mouseY) {
        if (!making || !back.has(mouseX, mouseY)) {
            return false;
        }
        make(false);
        return true;
    }

    public void make(boolean on) {
        making = on;
        list.top();
    }

    public boolean isMaking() {
        return making;
    }

    public void setOpen(boolean on) {
        if (on && !open) {
            make(false);
        }
        open = on;
    }

    public boolean isOpen() {
        return open;
    }

    public double shown() {
        return show.get();
    }

    public int right() {
        return width + 4;
    }

    public Scroll scroll() {
        return list;
    }
}
