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
package org.exbin.jaguif.addon.manager.gui;

import org.jspecify.annotations.NullMarked;
import javax.swing.AbstractListModel;
import org.exbin.jaguif.addon.manager.api.AddonRecord;

/**
 * Addons list model.
 */
@NullMarked
public class AddonsListModel extends AbstractListModel<AddonRecord> {

    protected RecordsProvider provider;
    protected int size = 0;

    public void setProvider(RecordsProvider provider) {
        this.provider = provider;
    }

    public void notifyItemsChanged() {
        if (size > 0) {
            fireIntervalRemoved(this, 0, size - 1);
        }
        size = provider.getItemsCount();
        if (size > 0) {
            fireIntervalAdded(this, 0, size - 1);
        }
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public AddonRecord getElementAt(int index) {
        try {
            return provider.getItem(index);
        } catch (IndexOutOfBoundsException ex) {
            return new AddonRecord();
        }
    }

    @NullMarked
    public interface RecordsProvider {

        /**
         * Returns items count.
         *
         * @return items count
         */
        int getItemsCount();

        /**
         * Returns item record.
         *
         * @param index item record index
         * @return item record
         */
        AddonRecord getItem(int index);
    }
}
