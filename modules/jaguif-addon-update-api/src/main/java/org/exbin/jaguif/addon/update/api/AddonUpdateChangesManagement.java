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
package org.exbin.jaguif.addon.update.api;

import java.util.List;
import org.jspecify.annotations.NullMarked;

/**
 * Addon update changes management.
 */
@NullMarked
public interface AddonUpdateChangesManagement {

    List<String> getToInstallAddons();

    List<String> getToRemoveAddons();

    List<String> getToUpdateFiles();

    List<String> getToRemoveFiles();

    void addToInstallAddon(String addonId);

    void removeToInstallAddon(String addonId);

    boolean hasToInstallAddon(String addonId);

    void addToRemoveAddon(String addonId);

    void removeToRemoveAddon(String addonId);

    boolean hasToRemoveAddon(String addonId);

    void addToUpdateFile(String fileName);

    void removeToUpdateFile(String fileName);

    boolean hasToUpdateFile(String fileName);

    void addToRemoveFile(String fileName);

    void removeToRemoveFile(String fileName);

    boolean hasToRemoveFile(String fileName);

    void readConfig();

    void writeConfig();
}
