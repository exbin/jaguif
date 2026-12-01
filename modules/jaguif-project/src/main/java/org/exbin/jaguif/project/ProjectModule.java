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
package org.exbin.jaguif.project;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.ResourceBundle;
import org.jspecify.annotations.Nullable;
import org.jspecify.annotations.NullMarked;
import org.exbin.jaguif.App;
import org.exbin.jaguif.context.api.ContextChange;
import org.exbin.jaguif.context.api.ContextChangeRegistration;
import org.exbin.jaguif.contribution.api.GroupSequenceContributionRule;
import org.exbin.jaguif.contribution.api.PositionSequenceContributionRule;
import org.exbin.jaguif.contribution.api.SequenceContribution;
import org.exbin.jaguif.document.api.ContextDocument;
import org.exbin.jaguif.project.action.NewProjectAction;
import org.exbin.jaguif.project.action.OpenProjectAction;
import org.exbin.jaguif.project.action.SaveProjectAction;
import org.exbin.jaguif.project.api.ProjectCategory;
import org.exbin.jaguif.project.api.ProjectModuleApi;
import org.exbin.jaguif.project.api.ProjectType;
import org.exbin.jaguif.language.api.LanguageModuleApi;
import org.exbin.jaguif.menu.api.MenuModuleApi;
import org.exbin.jaguif.menu.api.MenuDefinitionManagement;
import org.exbin.jaguif.project.contribution.NewProjectContribution;
import org.exbin.jaguif.project.contribution.OpenProjectContribution;
import org.exbin.jaguif.project.contribution.SaveProjectContribution;
import org.exbin.jaguif.sidebar.api.ComponentSideBarContribution;
import org.exbin.jaguif.sidebar.api.SideBarComponent;
import org.exbin.jaguif.sidebar.api.SideBarDefinitionManagement;
import org.exbin.jaguif.sidebar.api.SideBarModuleApi;

/**
 * Implementation of framework project module.
 */
@NullMarked
public class ProjectModule implements ProjectModuleApi {

    public static final String SIDEBAR_COMPONENT_ID = "project";
    private java.util.ResourceBundle resourceBundle = null;

    private ProjectSideBarComponent sideBarComponent;
    private static final List<ProjectCategory> projectCategories = new ArrayList<>();
    private static final List<ProjectType> projectTypes = new ArrayList<>();

    public ProjectModule() {
    }

    public ResourceBundle getResourceBundle() {
        if (resourceBundle == null) {
            resourceBundle = App.getModule(LanguageModuleApi.class).getBundle(ProjectModule.class);
        }

        return resourceBundle;
    }

    @Override
    public void registerProjectCategory(ProjectCategory projectCategory) {
        String parentId = getParentId(projectCategory.getId());
        if (parentId != null) {
            if (!projectCategories.stream().anyMatch(category -> parentId.equals(category.getId()))) {
                throw new IllegalStateException("Missing parent category");
            }
        }
        if (!projectCategories.stream().anyMatch(category -> projectCategory.getId().equals(category.getId()))) {
            throw new IllegalStateException("Project category already registered");
        }

        projectCategories.add(projectCategory);
    }

    @Override
    public void registerProjectType(ProjectType projectType) {
        projectTypes.add(projectType);
    }

    @Override
    public Collection<ProjectCategory> getProjectCategories() {
        return projectCategories;
    }

    @Override
    public Collection<ProjectType> getProjectTypes() {
        return projectTypes;
    }

    @Override
    public void registerMenuFileMenuActions() {
        MenuModuleApi menuModule = App.getModule(MenuModuleApi.class);
        MenuDefinitionManagement mgmt = menuModule.getMainMenuDefinition(PROJECT_SUBMENU_ID, MODULE_ID);
        SequenceContribution contribution = mgmt.registerMenuGroup(PROJECT_MENU_GROUP_ID);
        mgmt.registerMenuRule(contribution, new PositionSequenceContributionRule(PositionSequenceContributionRule.PositionMode.TOP));
        contribution = new NewProjectContribution();
        mgmt.registerMenuContribution(contribution);
        mgmt.registerMenuRule(contribution, new GroupSequenceContributionRule(PROJECT_MENU_GROUP_ID));
        contribution = new OpenProjectContribution();
        mgmt.registerMenuContribution(contribution);
        mgmt.registerMenuRule(contribution, new GroupSequenceContributionRule(PROJECT_MENU_GROUP_ID));
        contribution = new SaveProjectContribution();
        mgmt.registerMenuContribution(contribution);
        mgmt.registerMenuRule(contribution, new GroupSequenceContributionRule(PROJECT_MENU_GROUP_ID));
    }

    @Override
    public NewProjectAction createNewProjectAction() {
        NewProjectAction newProjectAction = new NewProjectAction();
        newProjectAction.init(getResourceBundle());
        return newProjectAction;
    }

    @Override
    public OpenProjectAction createOpenProjectAction() {
        OpenProjectAction openProjectAction = new OpenProjectAction();
        openProjectAction.init(getResourceBundle());
        return openProjectAction;
    }

    @Override
    public SaveProjectAction createSaveProjectAction() {
        SaveProjectAction saveProjectAction = new SaveProjectAction();
        saveProjectAction.init(getResourceBundle());
        return saveProjectAction;
    }

    @Nullable
    public static String getParentId(String id) {
        int lastIndex = id.lastIndexOf("/");
        if (lastIndex > 0) {
            return id.substring(lastIndex + 1);
        }

        return null;
    }

    public void registerSideBar() {
        getResourceBundle();
        SideBarModuleApi sideBarModule = App.getModule(SideBarModuleApi.class);
        SideBarDefinitionManagement sideBarManager = sideBarModule.getMainSideBarDefinition(SideBarModuleApi.MODULE_ID);
        sideBarManager.registerSideBarContribution(new ComponentSideBarContribution() {
            @Override
            public String getContributionId() {
                return SIDEBAR_COMPONENT_ID;
            }
            
            @Override
            public SideBarComponent createComponent() {
                sideBarComponent = new ProjectSideBarComponent();
                sideBarComponent.putValue(SideBarComponent.KEY_ID, SIDEBAR_COMPONENT_ID);
                //sideBarComponent.putValue(SideBarComponent.KEY_NAME, "KT");
                sideBarComponent.putValue(SideBarComponent.KEY_ICON, new javax.swing.ImageIcon(getClass().getResource(resourceBundle.getString("projectSideBarComponent.icon"))));
                sideBarComponent.putValue(SideBarComponent.KEY_TOOLTIP, resourceBundle.getString("projectSideBarComponent.toolTip"));
                sideBarComponent.putValue(SideBarComponent.KEY_CONTEXT_CHANGE, new ContextChange() {
                    @Override
                    public void register(ContextChangeRegistration registrar) {
                        registrar.registerChangeListener(ContextDocument.class, (instance) -> {
                            /* if (instance instanceof ProjectDocument) {
                                sideBarComponent.setActiveDocument((ProjectDocument) instance);
                            } */
                        });
                    }
                });
                return sideBarComponent;
            }
        });
    }
}
