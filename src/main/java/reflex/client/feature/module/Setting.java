/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module;

/**
 * One thing you can change on a module
 */
public class Setting {
    public final String name;
    public final String[] options;

    // Which option is picked
    public int index;

    private Setting needs;
    private int needsPicked;

    public Setting(String name, String... options) {
        this.name = name;
        this.options = options;
    }

    // Goes to the next one, wraps back to the start at the end
    public void next() {
        index = (index + 1) % options.length;
    }

    public String get() {
        return options[index];
    }

    public void onlyWhen(Setting other, int picked) {
        needs = other;
        needsPicked = picked;
    }

    public boolean shows() {
        return needs == null || needs.index == needsPicked;
    }

    public boolean saves() {
        return true;
    }

    //Used when loading, does nothing if the option doesnt exist anymore
    public void set(String value) {
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(value)) {
                index = i;
            }
        }
    }
}
