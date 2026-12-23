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
package org.exbin.jaguif.document.recent.action;

import java.awt.event.ActionEvent;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.jspecify.annotations.Nullable;
import org.jspecify.annotations.NullMarked;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.filechooser.FileSystemView;
import org.exbin.jaguif.App;
import org.exbin.jaguif.document.recent.settings.RecentFilesOptions;
import org.exbin.jaguif.file.api.FileType;
import org.exbin.jaguif.frame.api.FrameModuleApi;
import org.exbin.jaguif.menu.api.MenuBuilder;
import org.exbin.jaguif.menu.api.MenuModuleApi;
import org.exbin.jaguif.options.api.OptionsStorage;

/**
 * Recent files actions.
 */
@NullMarked
public class RecentFilesActions {

    protected @Nullable ResourceBundle resourceBundle;
    protected @Nullable FilesController filesController;
    protected @Nullable OptionsStorage optionsStorage;

    protected final List<RecentItem> recentDocuments = new ArrayList<>();
    protected final List<JMenu> openRecentMenus = new ArrayList<>();

    public RecentFilesActions() {
    }

    public void init(ResourceBundle resourceBundle, FilesController filesController) {
        this.filesController = filesController;
        this.resourceBundle = resourceBundle;

        FrameModuleApi frameModule = App.getModule(FrameModuleApi.class);
        frameModule.addClosingListener(() -> {
            saveState();
            return true;
        });
    }

    public JMenu createOpenRecentMenu() {
        Action fileOpenRecentAction = new AbstractAction(resourceBundle.getString("openRecentMenu.text")) {
            @Override
            public void actionPerformed(ActionEvent e) {
            }
        };
        fileOpenRecentAction.putValue(Action.SHORT_DESCRIPTION, resourceBundle.getString("openRecentMenu.shortDescription"));
        MenuModuleApi menuModule = App.getModule(MenuModuleApi.class);
        MenuBuilder menuBuilder = menuModule.getMenuBuilder();
        JMenu fileOpenRecentMenu = menuBuilder.createMenu();
        fileOpenRecentMenu.setAction(fileOpenRecentAction);
        recentDocuments.clear();
        if (optionsStorage != null) {
            loadState(fileOpenRecentMenu);
        }
        return fileOpenRecentMenu;
    }

    private void loadState(JMenu fileOpenRecentMenu) {
        RecentFilesOptions recentFilesOptions = new RecentFilesOptions(optionsStorage);
        recentDocuments.clear();
        int recent = 1;
        while (recent < 14) {
            String filePath = recentFilesOptions.getFilePath(recent).orElse(null);
            String moduleName = recentFilesOptions.getModuleName(recent).orElse(null);
            String fileMode = recentFilesOptions.getFileMode(recent).orElse(null);
            if (filePath == null) {
                break;
            }
            recentDocuments.add(new RecentItem(filePath, moduleName, fileMode));
            recent++;
        }
        rebuildRecentFilesMenu(fileOpenRecentMenu);
        openRecentMenus.add(fileOpenRecentMenu);
    }

    private void saveState() {
        RecentFilesOptions recentFilesParameters = new RecentFilesOptions(optionsStorage);
        for (int i = 0; i < recentDocuments.size(); i++) {
            recentFilesParameters.setFilePath(recentDocuments.get(i).getFileName(), i + 1);
            recentFilesParameters.setModuleName(recentDocuments.get(i).getModuleName(), i + 1);
            recentFilesParameters.setFileMode(recentDocuments.get(i).getFileMode(), i + 1);
        }
        recentFilesParameters.remove(recentDocuments.size() + 1);
        optionsStorage.flush();
    }

    private void rebuildRecentFilesMenu(JMenu fileOpenRecentMenu) {
        MenuModuleApi menuModule = App.getModule(MenuModuleApi.class);
        MenuBuilder menuBuilder = menuModule.getMenuBuilder();
        fileOpenRecentMenu.removeAll();
        for (int recentFileIndex = 0; recentFileIndex < recentDocuments.size(); recentFileIndex++) {
            String filename = recentDocuments.get(recentFileIndex).getFileName();
            File file = new File(filename);
            JMenuItem menuItem = menuBuilder.createMenuItem();
            menuItem.setText(file.getName());
            menuItem.setToolTipText(filename);
            {
                URI fileUri;
                try {
                    fileUri = new URI(filename);
                    try {
                        menuItem.setIcon(FileSystemView.getFileSystemView().getSystemIcon(new File(fileUri)));
                    } catch (Exception ex) {
                        menuItem.setIcon(null);
                    }
                } catch (URISyntaxException ex) {
                    Logger.getLogger(RecentFilesActions.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            menuItem.addActionListener((ActionEvent e) -> {
                if (e.getSource() instanceof JMenuItem) {
                    JMenuItem sourceMenuItem = (JMenuItem) e.getSource();
                    for (int itemIndex = 0; itemIndex < fileOpenRecentMenu.getItemCount(); itemIndex++) {
                        if (sourceMenuItem.equals(fileOpenRecentMenu.getItem(itemIndex))) {
                            RecentItem recentItem = recentDocuments.get(itemIndex);
                            FileType fileType = null;
                            List<FileType> registeredFileTypes = filesController.getRegisteredFileTypes();
                            for (FileType regFileType : registeredFileTypes) {
                                if (regFileType.getFileTypeId().equals(recentItem.getFileMode())) {
                                    fileType = regFileType;
                                    break;
                                }
                            }

                            URI fileUri;
                            try {
                                fileUri = new URI(recentItem.getFileName());
                                filesController.openRecentFile(fileUri, fileType);

                                if (itemIndex > 0) {
                                    // Move recent item on top
                                    recentDocuments.remove(itemIndex);
                                    recentDocuments.add(0, recentItem);
                                    rebuildRecentFilesMenu(fileOpenRecentMenu);
                                }
                            } catch (URISyntaxException ex) {
                                Logger.getLogger(RecentFilesActions.class.getName()).log(Level.SEVERE, null, ex);
                            }
                        }
                    }
                }
            });

            fileOpenRecentMenu.add(menuItem);
        }
        fileOpenRecentMenu.setEnabled(!recentDocuments.isEmpty());
    }

    @Nullable
    public OptionsStorage getOptionsStorage() {
        return optionsStorage;
    }

    public void setOptionsStorage(OptionsStorage optionsStorage) {
        this.optionsStorage = optionsStorage;
    }

    public void updateRecentFilesList(URI fileUri, @Nullable FileType fileType) {
        int i = 0;
        while (i < recentDocuments.size()) {
            RecentItem recentItem = recentDocuments.get(i);
            if (fileUri.toString().equals(recentItem.getFileName())) {
                recentDocuments.remove(i);
            }
            i++;
        }

        recentDocuments.add(0, new RecentItem(fileUri.toString(), "", fileType != null ? fileType.getFileTypeId() : null));
        if (recentDocuments.size() > 15) {
            recentDocuments.remove(15);
        }

        // TODO Replace with state change
        for (JMenu fileOpenRecentMenu : openRecentMenus) {
            rebuildRecentFilesMenu(fileOpenRecentMenu);
        }
    }

    /**
     * Class for representation of recently opened or saved files.
     */
    public static class RecentItem {

        private @Nullable String fileName;
        private @Nullable String moduleName;
        private @Nullable String fileMode;

        public RecentItem(@Nullable String fileName, @Nullable String moduleName, @Nullable String fileMode) {
            this.fileName = fileName;
            this.moduleName = moduleName;
            this.fileMode = fileMode;
        }

        @Nullable
        public String getFileName() {
            return fileName;
        }

        public void setFileName(@Nullable String path) {
            this.fileName = path;
        }

        @Nullable
        public String getFileMode() {
            return fileMode;
        }

        public void setFileMode(@Nullable String fileMode) {
            this.fileMode = fileMode;
        }

        @Nullable
        public String getModuleName() {
            return moduleName;
        }

        public void setModuleName(@Nullable String moduleName) {
            this.moduleName = moduleName;
        }
    }

    @NullMarked
    public interface FilesController {

        /**
         * Opens recent file.
         *
         * @param documentUri document URI
         * @param fileType file type
         */
        void openRecentFile(URI documentUri, @Nullable FileType fileType);

        /**
         * Returns registered file types.
         *
         * @return registered file types
         */
        List<FileType> getRegisteredFileTypes();
    }
}
