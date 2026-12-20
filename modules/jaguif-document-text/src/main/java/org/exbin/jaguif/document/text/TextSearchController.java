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
package org.exbin.jaguif.document.text;

import org.exbin.jaguif.App;
import org.exbin.jaguif.action.api.DialogParentComponent;
import org.exbin.jaguif.document.text.gui.FindTextPanel;
import org.exbin.jaguif.document.text.gui.TextPanel;
import org.exbin.jaguif.document.text.service.TextSearchService;
import org.exbin.jaguif.search.api.FindSearchController;
import org.exbin.jaguif.search.api.ReplaceSearchController;
import org.exbin.jaguif.window.api.WindowHandler;
import org.exbin.jaguif.window.api.WindowModuleApi;
import org.exbin.jaguif.window.api.controller.DefaultControlController;
import org.exbin.jaguif.window.api.gui.DefaultControlPanel;
import org.jspecify.annotations.NullMarked;

/**
 * Text document search controller.
 */
@NullMarked
public class TextSearchController implements FindSearchController, ReplaceSearchController {

    protected final TextPanel textComponent;

    public TextSearchController(TextPanel textComponent) {
        this.textComponent = textComponent;
    }

    @Override
    public void performFind() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void performFindNext() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void performFindPrevious() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isFindNextAvailable() {
        return true;
    }

    @Override
    public boolean isFindPreviousAvailable() {
        return true;
    }

    @Override
    public void performReplace() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void showFindDialog(DialogParentComponent dialogParentComponent, TextPanel textPanel, FindDialogMode findDialogMode) {
        final WindowModuleApi windowModule = App.getModule(WindowModuleApi.class);
        final FindTextPanel findPanel = new FindTextPanel();
        findPanel.setShallReplace(findDialogMode == FindDialogMode.REPLACE);
        findPanel.setSelected();
        DefaultControlPanel controlPanel = new DefaultControlPanel(findPanel.getResourceBundle());
        final WindowHandler dialog = windowModule.createDialog(findPanel, controlPanel);
        controlPanel.setController((DefaultControlController.ControlActionType actionType) -> {
            if (actionType == DefaultControlController.ControlActionType.OK) {
                TextSearchService.FindTextParameters findTextParameters = new TextSearchService.FindTextParameters();
                findTextParameters.setFindText(findPanel.getFindText());
                findTextParameters.setSearchFromStart(findPanel.isSearchFromStart());
                findTextParameters.setShallReplace(findPanel.isShallReplace());
                findTextParameters.setReplaceText(findPanel.getReplaceText());

                textPanel.findText(findTextParameters);
            }

            dialog.close();
            dialog.dispose();
        });
        windowModule.addHeaderPanel(dialog.getWindow(), findPanel.getClass(), findPanel.getResourceBundle());
        windowModule.setWindowTitle(dialog, findPanel.getResourceBundle());
        dialog.showCentered(dialogParentComponent.getComponent());
    }

    public enum FindDialogMode {
        FIND,
        REPLACE
    }
}
