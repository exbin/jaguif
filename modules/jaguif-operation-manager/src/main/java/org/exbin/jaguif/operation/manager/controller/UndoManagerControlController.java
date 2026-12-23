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
package org.exbin.jaguif.operation.manager.controller;

import org.jspecify.annotations.NullMarked;
import org.exbin.jaguif.utils.OkCancelControlComponent;

/**
 * Controller for undo manager control panel.
 */
@NullMarked
public interface UndoManagerControlController {

    /**
     * Invokes control action.
     *
     * @param actionType control action type
     */
    void controlActionPerformed(ControlActionType actionType);

    @NullMarked
    public interface UndoManagerControlComponent extends OkCancelControlComponent {

        /**
         * Performs button click.
         *
         * @param actionType control action type
         */
        void performClick(ControlActionType actionType);
    }

    public static enum ControlActionType {
        REVERT_TO, CANCEL
    }
}
