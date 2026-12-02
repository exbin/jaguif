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
package org.exbin.jaguif.addon.catalog.page;

import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import org.jspecify.annotations.NullMarked;
import javax.swing.JComponent;
import org.exbin.jaguif.App;
import org.exbin.jaguif.addon.catalog.AddonCatalogModule;
import org.exbin.jaguif.addon.catalog.api.AddonCatalogModuleApi;
import org.exbin.jaguif.addon.catalog.operation.CatalogSearchOperation;
import org.exbin.jaguif.addon.catalog.api.AddonCatalogService;
import org.exbin.jaguif.addon.catalog.operation.CatalogModuleDetailOperation;
import org.exbin.jaguif.addon.manager.api.AddonManagerModuleApi;
import org.exbin.jaguif.addon.manager.api.RepositoryAddonRecord;
import org.exbin.jaguif.addon.manager.api.AddonManagerPage;
import org.exbin.jaguif.addon.manager.api.AddonPageRefreshFilter;
import org.exbin.jaguif.addon.manager.api.AddonRecord;
import org.exbin.jaguif.addon.manager.api.operation.AddonCartOperation;
import org.exbin.jaguif.addon.manager.api.operation.AddonCartOperationType;
import org.exbin.jaguif.addon.manager.api.AddonsListComponent;
import org.exbin.jaguif.addon.manager.api.AddonsListComponentController;
import org.exbin.jaguif.addon.manager.api.AddonsManagementCartController;
import org.exbin.jaguif.addon.manager.api.AddonsManagementContext;
import org.exbin.jaguif.addon.manager.api.AddonsManagementLocalState;
import org.exbin.jaguif.addon.manager.api.UpdateAvailabilityContext;
import org.exbin.jaguif.context.api.ContextChange;
import org.exbin.jaguif.context.api.ContextChangeRegistration;
import org.exbin.jaguif.language.api.LanguageModuleApi;
import org.exbin.jaguif.tabpages.api.AbstractTabPagesComponent;
import org.exbin.jaguif.tabpages.api.ComponentTabPagesContribution;
import org.exbin.jaguif.tabpages.api.TabPagesComponent;
import org.exbin.jaguif.addon.manager.api.UpdateAvailabilityManagement;
import org.jspecify.annotations.Nullable;

/**
 * Addons manager page for remote catalog.
 */
@NullMarked
public class AddonsCatalogPage extends AbstractTabPagesComponent implements AddonManagerPage {

    protected final ResourceBundle resourceBundle = App.getModule(LanguageModuleApi.class).getBundle(AddonsCatalogPage.class);
    protected AddonsListComponent listComponent;
    protected final List<ItemChangedListener> itemChangedListeners = new ArrayList<>();
    protected @Nullable AddonCatalogService addonCatalogService;

    protected AddonPageRefreshFilter filter = new AddonPageRefreshFilter();
    protected @Nullable AddonsManagementContext managementContext;
    protected @Nullable UpdateAvailabilityManagement availableModuleUpdates;
    protected @Nullable List<RepositoryAddonRecord> addonItems;

    public AddonsCatalogPage() {
        init();
    }

    private void init() {
        AddonManagerModuleApi addonManagerModule = App.getModule(AddonManagerModuleApi.class);
        listComponent = addonManagerModule.createAddonsListComponent();
        listComponent.setController(new AddonsListComponentController() {

            @Override
            public int getItemsCount() {
                return AddonsCatalogPage.this.getItemsCount();
            }

            @Override
            public AddonRecord getItem(int index) {
                return AddonsCatalogPage.this.getItem(index);
            }

            @Override
            public void addToCart(AddonRecord addonRecord, AddonCartOperationType variant) {
                ((AddonsManagementCartController) managementContext).addCartOperation(new AddonCartOperation(variant, addonRecord));
            }

            @Override
            public boolean isInCart(String moduleId, AddonCartOperationType variant) {
                return ((AddonsManagementCartController) managementContext).isInCart(moduleId, variant);
            }

            @Override
            public void requestModuleDetail(AddonRecord addonRecord, Consumer<String> detailOutput) {
                managementContext.runOperation(new CatalogModuleDetailOperation(addonCatalogService, addonRecord, (details) -> {
                    detailOutput.accept(details);
                }));
            }
        });
        itemChangedListeners.add((ItemChangedListener) listComponent::notifyItemChanged);
        putValue(KEY_NAME, resourceBundle.getString("page.name"));
        putValue(KEY_CONTEXT_CHANGE, new ContextChange() {
            @Override
            public void register(ContextChangeRegistration registrar) {
                registrar.registerChangeListener(AddonsManagementContext.class, (instance) -> {
                    setContext(instance);
                });
                registrar.registerChangeListener(UpdateAvailabilityContext.class, (instance) -> {
                    setAvailableModuleUpdates((UpdateAvailabilityManagement) instance);
                });
            }
        });
    }

    @Override
    public JComponent getComponent() {
        return listComponent.getComponent();
    }

    @Override
    public void setContext(AddonsManagementContext context) {
        this.managementContext = context;
        listComponent.setContext(context);
        notifyItemsChanged();
    }

    public void setAddonCatalogService(AddonCatalogService addonCatalogService) {
        this.addonCatalogService = addonCatalogService;
        listComponent.notifyItemsChanged();
    }

    @Override
    public AddonPageRefreshFilter getFilter() {
        return filter;
    }

    @Override
    public void setFilter(AddonPageRefreshFilter filter) {
        this.filter = filter;
    }

    @Override
    public void refreshContent() {
        if (managementContext == null) {
            return;
        }

        /* AddonManagerModuleApi addonManagerModule = App.getModule(AddonManagerModuleApi.class);
        setAddonCatalogService(addonManagerModule.addonCatalogService);

        runOperation(new CatalogCheckStatusOperation(this, addonCatalogService, (status) -> {
            if (status > 0) {
                runOperation(new CatalogAvailableUpdatesOperation(addonCatalogService, this, status, this::updateLatestVersions));
                runOperation(new CatalogSearchOperation(addonCatalogService, this, "", ((AddonsCatalogPage) managerPage)::setAddonItems));
            } else if (status == 0) {
                statusListener.setManualOnlyMode();
                ((AddonsCatalogPage) managerPage).setAddonItems(new ArrayList<>());
            } else {
                statusListener.setCatalogNotAvailable();
                ((AddonsCatalogPage) managerPage).setAddonItems(new ArrayList<>());
            }
        })); */

        String search = filter.getSearchCondition();
        managementContext.runOperation(new CatalogSearchOperation(addonCatalogService, managementContext instanceof AddonsManagementLocalState ? (AddonsManagementLocalState) managementContext : null, availableModuleUpdates, search, this::setAddonItems));
//        addonsPanel.notifyItemsChanged();
//        ResourceBundle resourceBundle = addonManager.getResourceBundle();
//        JOptionPane.showMessageDialog(addonsPanel, resourceBundle.getString("addonServiceApiError.message"), resourceBundle.getString("addonServiceApiError.title"), JOptionPane.ERROR_MESSAGE);
    }

    public void setAddonItems(List<RepositoryAddonRecord> addonItems) {
        this.addonItems = addonItems;
        notifyItemsChanged();
    }

    private int getItemsCount() {
        if (addonItems == null) {
            return 0;
        }

        return addonItems.size();
    }

    private AddonRecord getItem(int index) {
        return addonItems.get(index);
    }

    public void setAvailableModuleUpdates(UpdateAvailabilityManagement availableModuleUpdates) {
        this.availableModuleUpdates = availableModuleUpdates;
        int itemsCount = getItemsCount();
        for (int i = 0; i < itemsCount; i++) {
            availableModuleUpdates.applyTo(getItem(i));
        }
        notifyItemsChanged();
    }

    private void notifyItemsChanged() {
        for (ItemChangedListener itemChangedListener : itemChangedListeners) {
            itemChangedListener.itemChanged();
        }
        listComponent.notifyItemsChanged();
    }

    public interface ItemChangedListener {

        void itemChanged();
    }

    @NullMarked
    public static class Contribution implements ComponentTabPagesContribution {

        @Override
        public TabPagesComponent createComponent() {
            AddonsCatalogPage addonsCatalogPage = new AddonsCatalogPage();
            AddonCatalogModule addonCatalogModule = (AddonCatalogModule) App.getModule(AddonCatalogModuleApi.class);
            addonsCatalogPage.setAddonCatalogService(addonCatalogModule.getCatalogService());
            return addonsCatalogPage;
        }

        @Override
        public String getContributionId() {
            return AddonCatalogModuleApi.ADDONS_CATALOG_PAGE_ID;
        }
    };
}
