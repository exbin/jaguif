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
package org.exbin.jaguif.addon.catalog.api;

import org.jspecify.annotations.NullMarked;
import org.exbin.jaguif.Module;
import org.exbin.jaguif.ModuleUtils;

/**
 * Interface of the addon manager catalog extension module.
 */
@NullMarked
public interface AddonCatalogModuleApi extends Module {

    public static final String MODULE_ID = ModuleUtils.getModuleIdByApi(AddonCatalogModuleApi.class);
    public static final String ADDONS_CATALOG_PAGE_ID = "addonsCatalog";
    public static final String SETTINGS_PAGE_ID = "addonsCatalog";

    /**
     * Returns addon service URL.
     *
     * @return addon service URL
     */
    String getAddonServiceUrl();

    /**
     * Returns catalog page URL.
     *
     * @return catalog page URL
     */
    String getCatalogPageUrl();

    /**
     * Sets catalog page URL.
     *
     * @param catalogPageUrl catalog page URL
     */
    void setCatalogPageUrl(String catalogPageUrl);

    /**
     * Registers settings pages and components.
     */
    void registerSettings();

    /**
     * Registers addon manager page.
     */
    void registerAddonManagerPages();

    /**
     * Returns catalog service.
     *
     * @return catalog service
     */
    AddonCatalogService getCatalogService();
}
