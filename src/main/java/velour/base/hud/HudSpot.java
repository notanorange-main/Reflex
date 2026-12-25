/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.hud;

/**
 * where a hud thing goes
 */
public class HudSpot {
    private int sideX;
    private int sideY;

    private int farX;
    private int farY;

    public HudSpot(int sideX, int sideY, int farX, int farY) {
        this.sideX = sideX;
        this.sideY = sideY;
        this.farX = farX;
        this.farY = farY;
    }

    public int x(int width, int screenWidth) {
        return find(sideX, farX, width, screenWidth);
    }

    public int y(int height, int screenHeight) {
        return find(sideY, farY, height, screenHeight);
    }

    private static int find(int side, int far, int size, int screen) {
        int middle = (screen - size) / 2;
        int at = side == 0 ? far : side == 1 ? middle + far : screen - size - far;
        return Math.max(0, Math.min(screen - size, at));
    }

    public void move(int x, int y, int width, int height, int screenWidth, int screenHeight) {
        sideX = side(x, width, screenWidth);
        sideY = side(y, height, screenHeight);
        farX = far(sideX, x, width, screenWidth);
        farY = far(sideY, y, height, screenHeight);
    }

    private static int side(int at, int size, int screen) {
        int third = (at + size / 2) * 3 / screen;
        return Math.max(0, Math.min(2, third));
    }

    private static int far(int side, int at, int size, int screen) {
        int middle = (screen - size) / 2;
        return side == 0 ? at : side == 1 ? at - middle : screen - size - at;
    }

    //for saving it to a config
    public String save() {
        return sideX + "," + sideY + "," + farX + "," + farY;
    }

    public void load(String text) {
        String[] parts = text.split(",");
        sideX = Integer.parseInt(parts[0]);
        sideY = Integer.parseInt(parts[1]);
        farX = Integer.parseInt(parts[2]);
        farY = Integer.parseInt(parts[3]);
    }
}
