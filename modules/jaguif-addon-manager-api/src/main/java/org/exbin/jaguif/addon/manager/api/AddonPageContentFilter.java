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
package org.exbin.jaguif.addon.manager.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Addon manager page content content filter.
 */
@NullMarked
public class AddonPageContentFilter {

    protected String searchCondition = "";
    protected List<AddonPageFilter> filters = new ArrayList<>();

    public String getSearchCondition() {
        return searchCondition;
    }

    public void setSearchCondition(String searchCondition) {
        this.searchCondition = searchCondition;
    }

    public List<AddonPageFilter> getFilters() {
        return filters;
    }

    public void setFilters(List<AddonPageFilter> filters) {
        this.filters = filters;
    }

    public void setContentFilter(AddonPageContentFilter filter) {
        searchCondition = filter.searchCondition;
        filters.clear();
        for (AddonPageFilter pageFilter : filters) {
            filters.add(pageFilter.createCopy());
        }
    }

    @Override
    public int hashCode() {
        int hash = 5;
        hash = 83 * hash + Objects.hashCode(this.searchCondition);
        hash = 83 * hash + Objects.hashCode(this.filters);
        return hash;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final AddonPageContentFilter other = (AddonPageContentFilter) obj;
        if (!Objects.equals(this.searchCondition, other.searchCondition)) {
            return false;
        }
        return Objects.equals(this.filters, other.filters);
    }
}
