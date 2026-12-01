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
package org.exbin.jaguif.project.api;

import java.util.Collection;
import org.jspecify.annotations.NullMarked;
import javax.swing.AbstractAction;
import org.exbin.jaguif.Module;
import org.exbin.jaguif.ModuleUtils;
import org.exbin.jaguif.menu.api.MenuModuleApi;

/**
 * Interface for framework project module.
 */
@NullMarked
public interface ProjectModuleApi extends Module {

    public static final String MODULE_ID = ModuleUtils.getModuleIdByApi(ProjectModuleApi.class);
    public static String PROJECT_SUBMENU_ID = MenuModuleApi.MAIN_MENU_ID + "/File";
    public static final String PROJECT_MENU_GROUP_ID = MODULE_ID + ".projectMenuGroup";

    /**
     * Registers project category.
     *
     * @param projectCategory project category
     */
    void registerProjectCategory(ProjectCategory projectCategory);

    /**
     * Registers project type.
     *
     * @param projectType project type
     */
    void registerProjectType(ProjectType projectType);

    /**
     * Returns registered project categories.
     *
     * @return project categories
     */
    Collection<ProjectCategory> getProjectCategories();

    /**
     * Returns registered project types.
     *
     * @return project types
     */
    Collection<ProjectType> getProjectTypes();

    /**
     * Registers file menu actions.
     */
    void registerMenuFileMenuActions();

    /**
     * Creates new project action.
     *
     * @return new project action
     */
    AbstractAction createNewProjectAction();

    /**
     * Creates open project action.
     *
     * @return open project action
     */
    AbstractAction createOpenProjectAction();

    /**
     * Returns save project action.
     *
     * @return save project action
     */
    AbstractAction createSaveProjectAction();
}
