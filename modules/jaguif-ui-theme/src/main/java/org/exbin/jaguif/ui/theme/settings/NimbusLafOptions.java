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
 * Nimbus LaF theme options.
 */
@NullMarked
public class NimbusLafOptions implements SettingsOptions {

    public static final String KEY_NIMBUS_THEME = "nimbusLaf.theme";

    protected final OptionsStorage storage;

    public NimbusLafOptions(OptionsStorage storage) {
        this.storage = storage;
    }

    public String getNimbusTheme() {
        return storage.get(KEY_NIMBUS_THEME, "");
    }

    public void setNimbusTheme(String nimbusTheme) {
        storage.put(KEY_NIMBUS_THEME, nimbusTheme);
    }

    @Override
    public void copyTo(SettingsOptions options) {
        NimbusLafOptions with = (NimbusLafOptions) options;
        with.setNimbusTheme(getNimbusTheme());
    }
}
