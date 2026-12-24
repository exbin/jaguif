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
package org.exbin.jaguif.action.clipboard;

import java.awt.event.ActionEvent;
import java.util.ResourceBundle;
import org.jspecify.annotations.Nullable;
import org.jspecify.annotations.NullMarked;
import javax.swing.AbstractAction;
import javax.swing.Action;
import org.exbin.jaguif.App;
import org.exbin.jaguif.action.api.ActionConsts;
import org.exbin.jaguif.action.api.ActionContextChange;
import org.exbin.jaguif.action.api.ActionModuleApi;
import org.exbin.jaguif.action.api.DeletionController;
import org.exbin.jaguif.utils.ActionUtils;
import org.exbin.jaguif.context.api.ContextComponent;
import org.exbin.jaguif.context.api.ContextChangeRegistration;
import org.exbin.jaguif.action.api.clipboard.ClipboardOperationController;

/**
 * Cut to clipboard action.
 */
@NullMarked
public class CutAction extends AbstractAction implements ActionContextChange {

    public static final String ACTION_ID = "cut";

    protected @Nullable ClipboardOperationController clipboardSupport;

    public CutAction() {
    }

    public void init(ResourceBundle resourceBundle) {
        ActionModuleApi actionModule = App.getModule(ActionModuleApi.class);
        actionModule.initAction(this, resourceBundle, ACTION_ID);
        putValue(Action.ACCELERATOR_KEY, javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_X, ActionUtils.getMetaMask()));
        putValue(ActionConsts.ACTION_CONTEXT_CHANGE, this);
        setEnabled(false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (clipboardSupport != null) {
            clipboardSupport.performCut();
        }
    }

    @Override
    public void register(ContextChangeRegistration registrar) {
        registrar.registerChangeListener(ContextComponent.class, (instance) -> {
            updateByContext(instance);
        });
        registrar.registerStateUpdateListener(ContextComponent.class, (instance, updateType) -> {
            if (ClipboardOperationController.UpdateType.CONTENT_STATE.equals(updateType)) {
                updateByContext(instance);
            }
        });
    }

    public void setClipboardSupport(@Nullable ClipboardOperationController clipboardSupport) {
        updateByContext(clipboardSupport);
    }

    public void updateByContext(Object context) {
        clipboardSupport = context instanceof ClipboardOperationController && context instanceof DeletionController ? (ClipboardOperationController) context : null;
        setEnabled(clipboardSupport != null && clipboardSupport.hasDataToCopy() && ((DeletionController) clipboardSupport).canDelete());
    }
}
