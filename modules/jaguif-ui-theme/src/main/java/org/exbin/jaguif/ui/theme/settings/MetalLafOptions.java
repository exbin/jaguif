/*
 * Copyright (C) ExBin Project, https://exbin.org
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.exbin.jaguif.ui.theme.settings;

import org.jspecify.annotations.NullMarked;
import org.exbin.jaguif.options.api.OptionsStorage;
import org.exbin.jaguif.options.settings.api.SettingsOptions;

/**
 * Metal LaF theme options.
 */
@NullMarked
public class MetalLafOptions implements SettingsOptions {

    public static final String KEY_METAL_THEME = "metalLaf.theme";
    public static final String KEY_FONT_MODE = "metalLaf.fontMode";

    protected final OptionsStorage storage;

    public MetalLafOptions(OptionsStorage storage) {
        this.storage = storage;
    }

    public String getMetalTheme() {
        return storage.get(KEY_METAL_THEME, "");
    }

    public void setMetalTheme(String metalTheme) {
        storage.put(KEY_METAL_THEME, metalTheme);
    }

    public String getFontMode() {
        return storage.get(KEY_FONT_MODE, "");
    }

    public void setFontMode(String fontMode) {
        storage.put(KEY_FONT_MODE, fontMode);
    }

    @Override
    public void copyTo(SettingsOptions options) {
        MetalLafOptions with = (MetalLafOptions) options;
        with.setMetalTheme(getMetalTheme());
        with.setFontMode(getFontMode());
    }
}
