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
package org.exbin.jaguif.addon.update;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.jspecify.annotations.NullMarked;
import org.exbin.jaguif.App;
import org.exbin.jaguif.addon.AddonApplication;
import org.exbin.jaguif.addon.update.api.AddonUpdateChangesManagement;

/**
 * Addon update changes manager.
 */
@NullMarked
public class LocalAddonUpdateChangesManager implements AddonUpdateChangesManagement {

    protected final List<String> toInstallAddons = new ArrayList<>();
    protected final List<String> toRemoveAddons = new ArrayList<>();
    protected final List<String> toUpdateFiles = new ArrayList<>();
    protected final List<String> toRemoveFiles = new ArrayList<>();

    @Override
    public List<String> getToInstallAddons() {
        return toInstallAddons;
    }

    @Override
    public List<String> getToRemoveAddons() {
        return toRemoveAddons;
    }

    @Override
    public List<String> getToUpdateFiles() {
        return toUpdateFiles;
    }

    @Override
    public List<String> getToRemoveFiles() {
        return toRemoveFiles;
    }

    @Override
    public void addToInstallAddon(String addonId) {
        toInstallAddons.add(addonId);
    }

    @Override
    public void removeToInstallAddon(String addonId) {
        toInstallAddons.remove(addonId);
    }

    @Override
    public boolean hasToInstallAddon(String addonId) {
        return toInstallAddons.contains(addonId);
    }

    @Override
    public void addToRemoveAddon(String addonId) {
        toRemoveAddons.add(addonId);
    }

    @Override
    public void removeToRemoveAddon(String addonId) {
        toRemoveAddons.remove(addonId);
    }

    @Override
    public boolean hasToRemoveAddon(String addonId) {
        return toRemoveAddons.contains(addonId);
    }

    @Override
    public void addToUpdateFile(String fileName) {
        toUpdateFiles.add(fileName);
    }

    @Override
    public void removeToUpdateFile(String fileName) {
        toUpdateFiles.remove(fileName);
    }

    @Override
    public boolean hasToUpdateFile(String fileName) {
        return toUpdateFiles.contains(fileName);
    }

    @Override
    public void addToRemoveFile(String fileName) {
        toRemoveFiles.add(fileName);
    }

    @Override
    public void removeToRemoveFile(String fileName) {
        toRemoveFiles.remove(fileName);
    }

    @Override
    public boolean hasToRemoveFile(String fileName) {
        return toRemoveFiles.contains(fileName);
    }

    @Override
    public void readConfig() {
        File targetDirectory = new File(App.getConfigDirectory(), AddonApplication.ADDONS_UPDATE_DIRECTORY);
        File changesConfigFile = new File(targetDirectory, AddonApplication.ADDONS_CHANGES_FILE);
        toInstallAddons.clear();
        toRemoveAddons.clear();
        toUpdateFiles.clear();
        toRemoveFiles.clear();
        if (changesConfigFile.exists()) {
            String line = null;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(changesConfigFile)))) {
                do {
                    line = reader.readLine();
                    if (line != null && !line.isEmpty()) {
                        int prefixEnd = line.indexOf(":");
                        String prefix = line.substring(0, prefixEnd);
                        String value = line.substring(prefixEnd + 1);
                        if (ChangeType.INSTALL_ADDON.name().equals(prefix)) {
                            toInstallAddons.add(value);
                        } else if (ChangeType.REMOVE_ADDON.name().equals(prefix)) {
                            toRemoveAddons.add(value);
                        } else if (ChangeType.UPDATE_FILE.name().equals(prefix)) {
                            toUpdateFiles.add(value);
                        } else if (ChangeType.REMOVE_FILE.name().equals(prefix)) {
                            toRemoveFiles.add(value);
                        }
                    }
                } while (line != null);
            } catch (IOException ex) {
                Logger.getLogger(LocalAddonUpdateChangesManager.class.getName()).log(Level.SEVERE, "Failed to read config file " + line, ex);
            }
        }
    }

    @Override
    public void writeConfig() {
        File targetDirectory = new File(App.getConfigDirectory(), AddonApplication.ADDONS_UPDATE_DIRECTORY);
        File changesConfigFile = new File(targetDirectory, AddonApplication.ADDONS_CHANGES_FILE);
        try (OutputStreamWriter writer = new FileWriter(changesConfigFile)) {
            String prefix = ChangeType.INSTALL_ADDON.name() + ":";
            for (String line : toInstallAddons) {
                writer.write(prefix + line + "\r\n");
            }
            prefix = ChangeType.REMOVE_ADDON.name() + ":";
            for (String line : toRemoveAddons) {
                writer.write(prefix + line + "\r\n");
            }
            prefix = ChangeType.UPDATE_FILE.name() + ":";
            for (String line : toUpdateFiles) {
                writer.write(prefix + line + "\r\n");
            }
            prefix = ChangeType.REMOVE_FILE.name() + ":";
            for (String line : toRemoveFiles) {
                writer.write(prefix + line + "\r\n");
            }
        } catch (IOException ex) {
            Logger.getLogger(LocalAddonUpdateChangesManager.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public enum ChangeType {
        INSTALL_ADDON,
        REMOVE_ADDON,
        UPDATE_FILE,
        REMOVE_FILE
    }
}
