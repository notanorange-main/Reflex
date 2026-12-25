/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.setting;

import reflex.client.feature.module.Setting;

public class TextSetting extends Setting {
    public String text;

    public TextSetting(String name, String text) {
        super(name);
        this.text = text;
    }

    public String get() {
        return text;
    }

    public void set(String value) {
        text = value;
    }
}
