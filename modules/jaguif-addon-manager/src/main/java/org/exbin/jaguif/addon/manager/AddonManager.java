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
package org.exbin.jaguif.addon.manager;

import org.exbin.jaguif.addon.manager.filter.CategoryFilter;
import org.exbin.jaguif.addon.manager.api.operation.AddonCartOperation;
import org.exbin.jaguif.addon.manager.api.operation.AddonCartOperationType;
import org.exbin.jaguif.addon.manager.page.InstalledAddonsPage;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.JDialog;
import org.jspecify.annotations.NullMarked;
import javax.swing.JOptionPane;
import org.exbin.jaguif.App;
import org.exbin.jaguif.language.api.LanguageModuleApi;
import org.exbin.jaguif.addon.manager.api.AddonManagerModuleApi;
import org.exbin.jaguif.addon.manager.gui.AddonsCartPanel;
import org.exbin.jaguif.addon.manager.gui.AddonsManagerPanel;
import org.exbin.jaguif.addon.manager.api.AddonManagerPage;
import org.exbin.jaguif.addon.manager.api.AddonPageFilter;
import org.exbin.jaguif.addon.manager.api.AddonPageContentFilter;
import org.exbin.jaguif.addon.manager.api.AddonRecord;
import org.exbin.jaguif.addon.manager.api.AddonsManagementCartController;
import org.exbin.jaguif.addon.manager.api.AddonsManagementContext;
import org.exbin.jaguif.addon.manager.api.AddonsManagementLocalState;
import org.exbin.jaguif.addon.manager.api.operation.CartOperation;
import org.exbin.jaguif.addon.manager.operation.AddonModificationStep;
import org.exbin.jaguif.addon.manager.operation.AddonModificationsOperation;
import org.exbin.jaguif.addon.manager.operation.DownloadOperation;
import org.exbin.jaguif.addon.manager.operation.gui.AddonOperationDownloadPanel;
import org.exbin.jaguif.addon.manager.operation.gui.AddonOperationLicensePanel;
import org.exbin.jaguif.addon.manager.operation.gui.AddonOperationOverviewPanel;
import org.exbin.jaguif.addon.manager.operation.gui.AddonOperationPanel;
import org.exbin.jaguif.addon.manager.operation.service.AddonOperationService;
import org.exbin.jaguif.context.api.ContextModuleApi;
import org.exbin.jaguif.operation.api.ProgressOperation;
import org.exbin.jaguif.operation.api.TitledOperation;
import org.exbin.jaguif.tabpages.api.ComponentTabPagesContribution;
import org.exbin.jaguif.tabpages.api.TabPages;
import org.exbin.jaguif.tabpages.api.TabPagesDefinitionManagement;
import org.exbin.jaguif.tabpages.api.TabPagesModuleApi;
import org.exbin.jaguif.window.api.WindowHandler;
import org.exbin.jaguif.window.api.WindowModuleApi;
import org.exbin.jaguif.window.api.controller.MultiStepControlController;
import org.exbin.jaguif.window.api.gui.MultiStepControlPanel;
import org.exbin.jaguif.context.api.ContextStateManagement;
import org.exbin.jaguif.context.api.ContextMonitoringManagement;
import org.exbin.jaguif.context.api.ContextMonitoringRegistration;
import org.jspecify.annotations.Nullable;
import org.exbin.jaguif.addon.manager.api.AddonsManagementCatalogState;
import org.exbin.jaguif.addon.manager.api.UpdateAvailabilityContext;
import org.exbin.jaguif.addon.manager.gui.AddonsFilterPanel;
import org.exbin.jaguif.addon.manager.filter.gui.CategoryFilterPanel;
import org.exbin.jaguif.addon.update.api.AddonUpdateChangesManagement;
import org.exbin.jaguif.window.api.controller.DefaultControlController;
import org.exbin.jaguif.window.api.gui.DefaultControlPanel;
import org.exbin.jaguif.addon.manager.api.operation.CartOperationType;
import org.exbin.jaguif.addon.manager.api.AddonResolutionManagement;
import org.exbin.jaguif.addon.manager.api.filter.CategoryPageFilter;
import org.exbin.jaguif.addon.manager.gui.CategoryRecord;

/**
 * Addon manager.
 */
@NullMarked
public class AddonManager implements AddonsManagementCartController, AddonsManagementLocalState, AddonsManagementCatalogState {

    protected java.util.ResourceBundle resourceBundle = App.getModule(LanguageModuleApi.class).getBundle(AddonManager.class);

    protected @Nullable AddonsManagerPanel managerPanel;
    protected final List<CartOperation> cartOperations = new ArrayList<>();

    protected @Nullable AddonResolutionManagement resolutionManagement;
    protected String catalogWebsiteUrl = "";
    protected final AddonsState addonsState = new AddonsState();
    protected @Nullable AddonManagerStatusListener statusListener;

    protected final ExecutorService operationsExecutor = Executors.newFixedThreadPool(1);
    protected @Nullable TabPagesDefinitionManagement pagesDefinitions;

    public AddonManager() {
    }

    @Override
    public void runOperation(Runnable operation) {
        operationsExecutor.submit(() -> {
            if (operation instanceof TitledOperation) {
                String title = ((TitledOperation) operation).getTitle();
                if (operation instanceof ProgressOperation) {
                    statusListener.setProgressStatus(title);
                } else {
                    statusListener.setStatusLabel(title);
                }
            }

            operation.run();
            statusListener.clearStatus();
        });
    }

    public void notifyChanged() {
        AddonManagerPage managerTab = managerPanel.getActiveTab();
        managerTab.pageShown();
        managerPanel.setCartItemsCount(cartOperations.size());
    }

    public void addManagerPage(ComponentTabPagesContribution pageContribution) {
        pagesDefinitions.registerTabPagesContribution(pageContribution);
    }

    public ResourceBundle getResourceBundle() {
        return resourceBundle;
    }

    @Override
    public String getCatalogBaseUrl() {
        return catalogWebsiteUrl;
    }

    public AddonsManagerPanel getManagerPanel() {
        if (managerPanel != null) {
            return managerPanel;
        }

        addonsState.init();

        managerPanel = new AddonsManagerPanel();
        AddonsCartPanel cartPanel = new AddonsCartPanel();
        managerPanel.setPreferredSize(new Dimension(800, 500));
        managerPanel.setCartComponent(cartPanel);
        managerPanel.setController(new AddonsManagerPanel.Controller() {
            @Override
            public void notifyTabSwitched() {
                if (managerPanel.isCartOpened()) {
                    cartPanel.setCartItems(getCartOperations());
                    return;
                }

                notifyChanged();
            }

            @Override
            public void changeFilter() {
                AddonManagerPage activePage = managerPanel.getActiveTab();
                AddonManagerModule managerModule = (AddonManagerModule) App.getModule(AddonManagerModuleApi.class);
                CategoryFilter categoryFilter = managerModule.createCategoryFilter();
                AddonPageContentFilter pageFilter = activePage.getFilter();
                for (AddonPageFilter filter : pageFilter.getFilters()) {
                    if ((filter instanceof CategoryFilter) && !((CategoryFilter) filter).isEmpty()) {
                        categoryFilter.setMode(((CategoryFilter) filter).getMode());
                        for (CategoryRecord record : ((CategoryFilter) filter).getAddonCategories()) {
                            categoryFilter.setSelected(record.getId(), true);
                        }
                    }
                }
                
                AddonsFilterPanel filtersPanel = new AddonsFilterPanel();
                CategoryFilterPanel categoryFilterPanel = new CategoryFilterPanel();
                categoryFilterPanel.setCategoryFilter(categoryFilter);
                filtersPanel.addFilter("Category", categoryFilterPanel);
                WindowModuleApi windowModule = App.getModule(WindowModuleApi.class);
                DefaultControlPanel controlPanel = new DefaultControlPanel();
                final WindowHandler dialog = windowModule.createDialog(filtersPanel, controlPanel);
                // windowModule.addHeaderPanel(dialog.getWindow(), operationPanel.getClass(), operationPanel.getResourceBundle());
                ((JDialog) dialog.getWindow()).setTitle("Filter");
                controlPanel.setController((actionType) -> {
                    if (actionType == DefaultControlController.ControlActionType.OK) {
                        CategoryFilter resultCategoryFilter = categoryFilterPanel.getCategoryFilter();
                        List<AddonPageFilter> pageFilters = new ArrayList<>();
                        StringBuilder builder = new StringBuilder();
                        if (!resultCategoryFilter.isEmpty()) {
                            pageFilters.add(resultCategoryFilter);
                            if (resultCategoryFilter.getMode() == CategoryPageFilter.Mode.EXCLUDE) {
                                builder.append("-");
                            }
                            builder.append("category:");
                            List<CategoryRecord> addonCategories = resultCategoryFilter.getAddonCategories();
                            if (addonCategories.size() > 1) {
                                builder.append("{");
                                boolean first = true;
                                for (CategoryRecord record : resultCategoryFilter.getAddonCategories()) {
                                    if (first) {
                                        first = false;
                                    } else {
                                        builder.append(",");
                                    }
                                    builder.append(record.getId());
                                }
                                builder.append("}");
                            } else {
                                builder.append(addonCategories.get(0).getId());
                            }
                        }
                        managerPanel.setFilter(builder.toString());
                        pageFilter.setFilters(pageFilters);
                        activePage.setFilter(pageFilter);
                        activePage.pageShown();
                    }

                    dialog.close();
                    dialog.dispose();
                });
                dialog.showCentered(managerPanel);
            }

            @Override
            public void performSearch(String search) {
                List<AddonManagerPage> managerPages = managerPanel.getManagerTabs();
                for (AddonManagerPage managerPage : managerPages) {
                    AddonPageContentFilter filter = managerPage.getFilter();
                    filter.setSearchCondition(search);
                    managerPage.setFilter(filter);
                    managerPage.pageShown();
                }
            }
        });

        cartPanel.setController(new AddonsCartPanel.Controller() {
            @Override
            public void runOperations() {
                runCartModifications();
            }

            @Override
            public void performRemove(int[] indices) {
                cartPanel.removeIndices(indices);
                removeIndices(indices);
            }
        });

        ContextModuleApi contextModule = App.getModule(ContextModuleApi.class);
        TabPagesModuleApi tabPagesModule = App.getModule(TabPagesModuleApi.class);
        TabPages tabPages = managerPanel.createTabPagesWrapper();
        ContextStateManagement contextManagement = contextModule.createStateManager();
        contextManagement.changeActiveState(AddonsManagementContext.class, this);
        contextManagement.changeActiveState(UpdateAvailabilityContext.class, getAvailableModuleUpdates());
        ContextMonitoringManagement monitoringManagement = contextModule.createMonitoringManager(contextManagement);
        ContextMonitoringRegistration contextRegistrator = contextModule.createMonitoringRegistrator(monitoringManagement, contextManagement);
        tabPagesModule.buildTabPages(tabPages, AddonManagerModuleApi.ADDON_MANAGER_TABPAGES_ID, contextRegistrator);

        return managerPanel;
    }

    public void registerBasicAddonManager() {
        TabPagesModuleApi tabPagesModule = App.getModule(TabPagesModuleApi.class);
        tabPagesModule.getMainTabPagesManager().registerTabPages(AddonManagerModuleApi.ADDON_MANAGER_TABPAGES_ID, AddonManagerModuleApi.MODULE_ID);
        pagesDefinitions = tabPagesModule.getMainTabPagesDefinition(AddonManagerModuleApi.ADDON_MANAGER_TABPAGES_ID, AddonManagerModuleApi.MODULE_ID);
        pagesDefinitions.registerTabPagesContribution(new InstalledAddonsPage.Contribution());
    }

    public void setResolutionManagement(AddonResolutionManagement resolutionManagement) {
        this.resolutionManagement = resolutionManagement;
    }

    public void setCatalogWebsiteUrl(String catalogWebsiteUrl) {
        this.catalogWebsiteUrl = catalogWebsiteUrl;
    }

    public void setStatusListener(AddonManagerStatusListener statusListener) {
        this.statusListener = statusListener;
    }

    private void removeIndices(int[] indices) {
        if (indices.length == 0) {
            return;
        }

        Arrays.sort(indices);
        for (int i = indices.length - 1; i >= 0; i--) {
            cartOperations.remove(i);
        }
        managerPanel.setCartItemsCount(cartOperations.size());
    }

    public void refreshContent() {
        // TODO Replace with on switch update
        List<AddonManagerPage> managerPages = managerPanel.getManagerTabs();
        for (AddonManagerPage managerPage : managerPages) {
            managerPage.pageShown();
        }
    }

    public void updateAll() {
        List<CartOperation> updateOperations = new ArrayList<>();
        List<AddonRecord> installedAddons = addonsState.getInstalledAddons();
        UpdateAvailabilityManager availableModuleUpdates = addonsState.getAvailableModuleUpdates();
        for (AddonRecord installedAddon : installedAddons) {
            if (availableModuleUpdates.isUpdateAvailable(installedAddon.getId(), installedAddon.getVersion())) {
                updateOperations.add(new AddonCartOperation(AddonCartOperationType.UPDATE, installedAddon));
            }
        }

        AddonOperationService addonOperationService = new AddonOperationService(AddonManager.this);
        addonOperationService.setResolutionManagement(resolutionManagement);
        AddonModificationsOperation modificationsOperations = addonOperationService.performAddonOperations(updateOperations);
        if (performAddonsOperation(modificationsOperations, managerPanel)) {
            notifyChanged();
        }
    }

    public UpdateAvailabilityManager getAvailableModuleUpdates() {
        return addonsState.getAvailableModuleUpdates();
    }

    public AddonUpdateChangesManagement getAddonUpdateChanges() {
        return addonsState.getAddonUpdateChanges();
    }

    public ApplicationModulesUsage getApplicationModulesUsage() {
        return addonsState.getApplicationModulesUsage();
    }

    @Override
    public boolean isModuleInstalled(String moduleId) {
        return addonsState.isModuleInstalled(moduleId);
    }

    @Override
    public boolean isModuleRemoved(String moduleId) {
        return addonsState.isModuleRemoved(moduleId);
    }

    @Override
    public void addCartOperation(CartOperation operation) {
        cartOperations.add(operation);
        managerPanel.setCartItemsCount(cartOperations.size());

        if (cartOperations.size() == 1) {
            int result = JOptionPane.showOptionDialog(managerPanel,
                    resourceBundle.getString("runModificationsQuestion.message"),
                    resourceBundle.getString("runModificationsQuestion.title"),
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new String[]{
                        resourceBundle.getString("runModificationsQuestion.continue"),
                        resourceBundle.getString("runModificationsQuestion.run")
                    },
                    resourceBundle.getString("runModificationsQuestion.run"));
            if (result == 1) {
                runCartModifications();
            }
        }
    }

    public void runCartModifications() {
        AddonOperationService addonOperationService = new AddonOperationService(AddonManager.this);
        addonOperationService.setResolutionManagement(resolutionManagement);
        try {
            AddonModificationsOperation modificationsOperations = addonOperationService.performAddonOperations(cartOperations);
            if (performAddonsOperation(modificationsOperations, managerPanel)) {
                cartOperations.clear();
                notifyChanged();
            }
        } catch (Throwable tw) {
            JOptionPane.showMessageDialog(managerPanel,
                    String.format(resourceBundle.getString("operationFailedError.message"), tw.getLocalizedMessage()),
                    resourceBundle.getString("operationFailedError.title"),
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public boolean performAddonsOperation(AddonModificationsOperation modificationsOperation, Component parentComponent) {
        boolean[] success = new boolean[]{false};
        MultiStepControlPanel controlPanel = new MultiStepControlPanel();
        AddonOperationPanel operationPanel = new AddonOperationPanel();
        operationPanel.setPreferredSize(new Dimension(600, 300));

        AddonOperationOverviewPanel panel = (AddonOperationOverviewPanel) operationPanel.getActiveComponent().get();
        for (String operation : modificationsOperation.getOperations()) {
            panel.addOperation(operation);
        }

        WindowModuleApi windowModule = App.getModule(WindowModuleApi.class);
        final WindowHandler dialog = windowModule.createDialog(operationPanel, controlPanel);
        windowModule.addHeaderPanel(dialog.getWindow(), operationPanel.getClass(), operationPanel.getResourceBundle());
        windowModule.setWindowTitle(dialog, operationPanel.getResourceBundle());
        controlPanel.setController(new MultiStepControlController() {

            private AddonModificationStep step = AddonModificationStep.OVERVIEW;
            private DownloadOperation downloadOperation = null;

            @Override
            public void controlActionPerformed(MultiStepControlController.ControlActionType actionType) {
                switch (actionType) {
                    case CANCEL:
                        if (downloadOperation != null) {
                            downloadOperation.cancelOperation();
                        }
                        dialog.close();
                        break;
                    case NEXT:
                        switch (step) {
                            case OVERVIEW:
                                List<LicenseItemRecord> licenseRecords = modificationsOperation.getLicenseRecords();
                                if (!licenseRecords.isEmpty()) {
                                    step = AddonModificationStep.LICENSE;
                                    operationPanel.goToStep(step);
                                    AddonOperationLicensePanel panel = (AddonOperationLicensePanel) operationPanel.getActiveComponent().get();
                                    panel.setController(new AddonOperationLicensePanel.Controller() {
                                        @Override
                                        public void approvalStateChanged(int toApprove) {
                                            controlPanel.setActionEnabled(MultiStepControlController.ControlActionType.NEXT, toApprove == 0);
                                        }
                                    });
                                    panel.setLicenseRecords(licenseRecords);
                                    controlPanel.setActionEnabled(MultiStepControlController.ControlActionType.NEXT, false);
                                    break;
                                } // no break
                            case LICENSE:
                                controlPanel.setActionEnabled(MultiStepControlController.ControlActionType.PREVIOUS, true);
                                List<DownloadItemRecord> downloadRecords = modificationsOperation.getDownloadRecords();
                                if (!downloadRecords.isEmpty()) {
                                    goToDownload(downloadRecords);
                                    break;
                                } // no break
                            case DOWNLOAD:
                                step = AddonModificationStep.SUCCESS;
                                operationPanel.goToStep(step);
                                controlPanel.setActionEnabled(MultiStepControlController.ControlActionType.NEXT, false);
                                controlPanel.setActionEnabled(MultiStepControlController.ControlActionType.PREVIOUS, false);
                                controlPanel.setActionEnabled(MultiStepControlController.ControlActionType.CANCEL, false);
                                controlPanel.setActionEnabled(MultiStepControlController.ControlActionType.FINISH, true);
                                break;
                            default:
                                throw new AssertionError();
                        }
                        break;
                    case PREVIOUS:
                        // TODO
                        switch (step) {
                            case LICENSE:
                                step = AddonModificationStep.OVERVIEW;
                                controlPanel.setActionEnabled(MultiStepControlController.ControlActionType.PREVIOUS, false);
                                operationPanel.goToStep(step);
                                break;
                            default:
                                throw new AssertionError();
                        }
                        break;
                    case FINISH:
                        modificationsOperation.finished();
                        success[0] = true;
                        dialog.close();
                        break;
                    default:
                        throw new AssertionError();
                }
            }

            private void goToDownload(List<DownloadItemRecord> downloadRecords) {
                step = AddonModificationStep.DOWNLOAD;
                operationPanel.goToStep(step);
                AddonOperationDownloadPanel panel = (AddonOperationDownloadPanel) operationPanel.getActiveComponent().get();
                panel.setDownloadedItemRecords(downloadRecords);
                downloadOperation = new DownloadOperation(downloadRecords);
                downloadOperation.setItemChangeListener(new DownloadOperation.ItemChangeListener() {
                    @Override
                    public void itemChanged(int itemIndex) {
                        panel.notifyDownloadedItemChanged(itemIndex);
                    }

                    @Override
                    public void progressChanged(int itemIndex) {
                        DownloadItemRecord record = downloadRecords.get(itemIndex);
                        panel.setProgress(record.getFileName(), downloadOperation.getOperationProgress(), false);
                    }

                });
                controlPanel.setActionEnabled(MultiStepControlController.ControlActionType.NEXT, false);
                Thread thread = new Thread(() -> {
                    try {
                        downloadOperation.run();
                        controlPanel.setActionEnabled(MultiStepControlController.ControlActionType.NEXT, true);
                    } catch (Throwable tw) {
                        JOptionPane.showMessageDialog(parentComponent,
                                String.format(resourceBundle.getString("downloadFailedError.message"), tw.getLocalizedMessage()),
                                resourceBundle.getString("downloadFailedError.title"),
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                });
                thread.start();
            }
        });
        controlPanel.setActionEnabled(MultiStepControlController.ControlActionType.NEXT, true);
        controlPanel.setActionEnabled(MultiStepControlController.ControlActionType.FINISH, false);
        dialog.showCentered(parentComponent);
        dialog.dispose();

        return success[0];
    }

    @Override
    public boolean isInCart(String moduleId, CartOperationType variant) {
        for (CartOperation cartOperation : cartOperations) {
            if (cartOperation instanceof AddonCartOperation) {
                if (moduleId.equals(((AddonCartOperation) cartOperation).getRecord().getId()) && variant == cartOperation.getVariant()) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public List<AddonRecord> getInstalledAddons() {
        return addonsState.getInstalledAddons();
    }

    public void addUpdateAvailabilityListener(UpdateAvailabilityManager.AvailableModulesChangeListener listener) {
        addonsState.addUpdateAvailabilityListener(listener);
    }

    @Override
    public List<CartOperation> getCartOperations() {
        return cartOperations;
    }

    private void updateLatestVersions() {
        UpdateAvailabilityManager availableModuleUpdates = getAvailableModuleUpdates();
        List<AddonRecord> installedAddons = addonsState.getInstalledAddons();
        int availableUpdates = 0;
        for (AddonRecord installedAddon : installedAddons) {
            if (availableModuleUpdates.isUpdateAvailable(installedAddon.getId(), installedAddon.getVersion())) {
                availableUpdates++;
            }
        }
        statusListener.setAvailableUpdates(availableUpdates);
    }

    public void setCategoryFilter(String categoryFilter) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @NullMarked
    public interface AddonManagerStatusListener {

        /**
         * Sets progress bar status message.
         *
         * @param status status message
         */
        void setProgressStatus(String status);

        /**
         * Sets control panel status text.
         *
         * @param text status text
         */
        void setStatusLabel(String text);

        /**
         * Clear control panel status.
         */
        void clearStatus();

        /**
         * Sets available updates count.
         *
         * @param updatesCount available updates count
         */
        void setAvailableUpdates(int updatesCount);

        /**
         * Sets mode for manual only updates.
         */
        void setManualOnlyMode();

        /**
         * Sets mode for no remote catalog available.
         */
        void setCatalogNotAvailable();
    }
}
