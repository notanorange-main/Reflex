/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module;

import java.util.ArrayList;
import java.util.List;

import velour.base.draw.Transform;
import velour.base.svg.Svg;

/**
 * One thing in Reflex that can be turned on or off,
 * like an FPS counter
 */
public class Module {
    // What the module is called
    public final String name;

    // If the module is enabled
    public boolean enabled;

    // which tab its in + its icon
    public String category = "HUD";
    public Svg icon;

    //starred ones go to the top
    public boolean starred;

    // Where it sits on screen, from the top left corner
    public int x;
    public int y;

    public int anchor;
    public int awayX;
    public int awayY;
    public double size = 1;
    public boolean custom;
    protected boolean mini;
    private int homeAnchor;
    private int homeX;
    private int homeY;

    // stuffs you can change about it
    public final List<Setting> settings = new ArrayList<Setting>();

    // Give it a name when you make it, ex. new Module("Monk")
    public Module(String name) {
        this.name = name;
    }

    // mdos call this to add their settings
    protected Setting addSetting(Setting setting) {
        settings.add(setting);
        return setting;
    }

    // Flips it on or off
    public void toggle() {
        enabled = !enabled;
    }

    public void setHome() {
        homeX = x;
        homeY = y;
        homeAnchor = anchor;
        goHome();
    }

    public void goHome() {
        x=homeX;
        y=homeY;
        awayX= homeX;
        awayY =  homeY;
        anchor = homeAnchor;
        size = 1;
    }

    public void stick(int anchor, int width, int height) {
        this.anchor = anchor;
        awayX = x - (width - wide()) * (anchor % 3) / 2;
        awayY = y - (height - tall()) * (anchor / 3) / 2;
    }

    public void place(int width, int height) {
        int roomX = width - wide();
        int roomY = height - tall();
        x = Math.max(0,Math.min(awayX + roomX * (anchor % 3) / 2, roomX));
        y = Math.max(0, Math.min(awayY + roomY * (anchor / 3) / 2, roomY));
    }

    public int wide() {
        return (int) Math.round(getWidth() * size);
    }

    public int tall() {
        return (int) Math.round(getHeight() * size);
    }

    public void render() {
        Transform.push();
        Transform.scale(x, y, size);
        draw();
        Transform.pop();
    }

    public void preview(double left, double top, double width, double height) {
        int beforeX = x;
        int beforeY = y;
        x = 0;
        y = 0;
        mini = true;
        double big = Math.min(width / Math.max(1, getWidth()), height / Math.max(1, getHeight()));
        Transform.push();
        Transform.move(left + (width - getWidth() * big) / 2, top + (height - getHeight() * big) / 2);
        Transform.scale(0, 0, big);
        draw();
        Transform.pop();
        mini = false;
        x = beforeX;
        y = beforeY;
    }

    public void draw() {
    }

    // How big it is on screen, 0 means theres nothing to drag
    public int getWidth() {
        return 0;
    }

    public int getHeight() {
        return 0;
    }
}