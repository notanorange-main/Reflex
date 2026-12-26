/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.mainmenu;

import reflex.client.Reflex;
import velour.base.draw.Rects;
import velour.base.draw.Transform;
import velour.base.font.Font;
import velour.base.motion.Animation;
import velour.base.svg.Svg;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;
import velour.v2.ui.SearchBar;
import velour.v2.ui.Spot;

class TopBar {
    static final int HEIGHT = 41;
    static final Font SMALL = new Font("inter", 7, 5.51);

    private static final Svg LOTUS = new Svg("lotus", false);
    private static final String NEWS = "whats new?";

    final SearchBar search;
    final WhatsNew news = new WhatsNew();
    private final Spot spot = new Spot();
    private final Animation show = Style.slide();

    TopBar(String hint) {
        search = new SearchBar(hint);
    }

    void start() {
        MainMenu.intro.tick();
        news.tick();
        MainMenu.world(1 - 0.6 * news.dim(), news.dim());

        show.to(1);
        Fade.set(show.get() * (1 - news.gone()));
        Transform.push();
        Transform.move(0, 12 * (1 - show.get()));
    }

    void stop() {
        Transform.pop();
        Fade.set(1);
    }

    void draw(int width, int mouseX, int mouseY) {
        Rects.rounded(-3, 0, width + 6, HEIGHT, Style.ROUND, Fade.color(Palette.BOX));
        LOTUS.middle(22, 20, 30, Fade.color(Palette.TEXT));
        search.draw(width / 2 - 89, 10, 180, mouseX, mouseY);

        int right = width - 8;
        small(Reflex.fullName(), right, 6, Palette.QUIET);
        small("eaglercraft 1.8.8", right, 17, Palette.QUIET);
        spot.set(right - SMALL.width(NEWS) - 4, 26, SMALL.width(NEWS) + 8, 12);
        if (!news.showing()) {
            small(NEWS, right, 28, overNews(mouseX, mouseY) ? Palette.TEXT : Palette.QUIET);
        }
    }

    static void small(String text, int right, int y, int color) {
        SMALL.draw(text, right - SMALL.width(text), y, Fade.color(color));
    }

    boolean overNews(int mouseX, int mouseY) {
        return spot.has(mouseX, mouseY);
    }

    void openNews() {
        news.from(spot.left(), spot.top());
        news.show(true);
    }
}
