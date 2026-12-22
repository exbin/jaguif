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
package org.exbin.jaguif.document.recent.settings;

import java.util.Optional;
import org.jspecify.annotations.NullMarked;
import org.exbin.jaguif.options.api.OptionsStorage;
import org.exbin.jaguif.options.settings.api.SettingsOptions;
import org.jspecify.annotations.Nullable;

/**
 * Options for recently opened documents.
 */
@NullMarked
public class RecentFilesOptions implements SettingsOptions {

    public static final String KEY_RECENT_FILE_PATH_PREFIX = "recentFile.path.";
    public static final String KEY_RECENT_FILE_MODULE_PREFIX = "recentFile.module.";
    public static final String KEY_RECENT_FILE_MODE_PREFIX = "recentFile.mode.";

    protected final OptionsStorage storage;

    public RecentFilesOptions(OptionsStorage storage) {
        this.storage = storage;
    }

    public Optional<String> getFilePath(int index) {
        return storage.get(KEY_RECENT_FILE_PATH_PREFIX + index);
    }

    public Optional<String> getModuleName(int index) {
        return storage.get(KEY_RECENT_FILE_MODULE_PREFIX + index);
    }

    public Optional<String> getFileMode(int index) {
        return storage.get(KEY_RECENT_FILE_MODE_PREFIX + index);
    }

    public void setFilePath(String value, int index) {
        storage.put(KEY_RECENT_FILE_PATH_PREFIX + index, value);
    }

    public void setModuleName(@Nullable String value, int index) {
        if (value == null) {
            storage.remove(KEY_RECENT_FILE_MODULE_PREFIX + index);
            return;
        }

        storage.put(KEY_RECENT_FILE_MODULE_PREFIX + index, value);
    }

    public void setFileMode(@Nullable String value, int index) {
        if (value == null) {
            storage.remove(KEY_RECENT_FILE_MODE_PREFIX + index);
            return;
        }

        storage.put(KEY_RECENT_FILE_MODE_PREFIX + index, value);
    }

    public void remove(int index) {
        storage.remove(KEY_RECENT_FILE_PATH_PREFIX + index);
        storage.remove(KEY_RECENT_FILE_MODULE_PREFIX + index);
        storage.remove(KEY_RECENT_FILE_MODE_PREFIX + index);
    }

    @Override
    public void copyTo(SettingsOptions options) {
        RecentFilesOptions with = (RecentFilesOptions) options;
        int index = 0;
        do {
            Optional<String> filePath = getFilePath(index);
            if (!filePath.isPresent()) {
                break;
            }
            with.setFilePath(filePath.get(), index);
            with.setFileMode(getFileMode(index).orElse(null), index);
            with.setModuleName(getModuleName(index).orElse(null), index);

            index++;
        } while (index < 15);
    }
}
