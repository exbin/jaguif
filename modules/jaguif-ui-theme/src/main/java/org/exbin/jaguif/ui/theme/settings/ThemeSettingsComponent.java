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
package org.exbin.jaguif.ui.theme.settings;

import java.awt.Dialog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import org.jspecify.annotations.NullMarked;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.UIManager;
import org.exbin.jaguif.App;
import org.exbin.jaguif.frame.api.FrameModuleApi;
import org.exbin.jaguif.language.api.IconSetProvider;
import org.exbin.jaguif.language.api.LanguageModuleApi;
import org.exbin.jaguif.ui.theme.GuiFontAntialiasing;
import org.exbin.jaguif.ui.theme.GuiMacOsAppearance;
import org.exbin.jaguif.ui.theme.GuiRenderingMethod;
import org.exbin.jaguif.ui.theme.GuiScaling;
import org.exbin.jaguif.ui.theme.api.ConfigurableLafProvider;
import org.exbin.jaguif.ui.theme.api.LafProvider;
import org.exbin.jaguif.ui.theme.api.UiThemeModuleApi;
import org.exbin.jaguif.ui.theme.settings.gui.ThemeSettingsPanel;
import org.exbin.jaguif.utils.DesktopUtils;
import org.exbin.jaguif.window.api.WindowHandler;
import org.exbin.jaguif.window.api.WindowModuleApi;
import org.exbin.jaguif.window.api.gui.DefaultControlPanel;
import org.exbin.jaguif.options.settings.api.SettingsComponent;
import org.exbin.jaguif.options.settings.api.SettingsComponentProvider;
import org.exbin.jaguif.options.settings.api.SettingsOptionsProvider;
import org.exbin.jaguif.ui.theme.UiThemeModule;
import org.exbin.jaguif.ui.theme.settings.gui.MetalLafOptionsPanel;
import org.exbin.jaguif.ui.theme.settings.gui.NimbusLafOptionsPanel;
import org.jspecify.annotations.Nullable;

/**
 * UI theme settings component.
 */
@NullMarked
public class ThemeSettingsComponent implements SettingsComponentProvider {

    public static final String COMPONENT_ID = "theme";
    public static final String METAL_LAF_ID = "javax.swing.plaf.metal.MetalLookAndFeel";
    public static final String MOTIF_LAF_ID = "com.sun.java.swing.plaf.motif.MotifLookAndFeel";
    public static final String NIMBUS_LAF_ID = "javax.swing.plaf.nimbus.NimbusLookAndFeel";

    protected boolean valuesInitialized = false;
    protected @Nullable List<String> themes;
    protected @Nullable List<String> themeNames;
    protected @Nullable List<String> iconSets;
    protected @Nullable List<String> iconSetNames;
    protected @Nullable List<String> renderingMethodKeys;
    protected @Nullable List<String> renderingMethodNames;
    protected @Nullable List<String> fontAntialiasingKeys;
    protected @Nullable List<String> fontAntialiasingNames;
    protected @Nullable List<String> guiScalingKeys;
    protected @Nullable List<String> guiScalingNames;
    protected @Nullable List<String> guiMacOsAppearanceKeys;
    protected @Nullable List<String> guiMacOsAppearanceNames;

    public void initValues() {
        UiThemeModule themeModule = (UiThemeModule) App.getModule(UiThemeModuleApi.class);
        ResourceBundle resourceBundle = themeModule.getResourceBundle();

        themes = new ArrayList<>();
        themes.add("");
        boolean extraCrossPlatformLAF = !METAL_LAF_ID.equals(UIManager.getCrossPlatformLookAndFeelClassName());
        if (extraCrossPlatformLAF) {
            themes.add(UIManager.getCrossPlatformLookAndFeelClassName());
        }
        themes.add(METAL_LAF_ID);
        themes.add(MOTIF_LAF_ID);
        themeNames = new ArrayList<>();
        themeNames.add(resourceBundle.getString("theme.defaultTheme"));
        if (extraCrossPlatformLAF) {
            themeNames.add(resourceBundle.getString("theme.crossPlatformTheme"));
        }
        themeNames.add("Metal");
        themeNames.add("Motif");
        UIManager.LookAndFeelInfo[] infos = UIManager.getInstalledLookAndFeels();
        for (UIManager.LookAndFeelInfo lookAndFeelInfo : infos) {
            if (!themes.contains(lookAndFeelInfo.getClassName())) {
                themes.add(lookAndFeelInfo.getClassName());
                themeNames.add(lookAndFeelInfo.getName());
            }
        }

        iconSets = new ArrayList<>();
        iconSets.add("");
        iconSetNames = new ArrayList<>();
        iconSetNames.add(resourceBundle.getString("iconset.defaultTheme"));
        List<IconSetProvider> providers = App.getModule(LanguageModuleApi.class).getIconSets();
        for (IconSetProvider provider : providers) {
            iconSets.add(provider.getId());
            iconSetNames.add(provider.getName());
        }

        renderingMethodKeys = new ArrayList<>();
        renderingMethodNames = new ArrayList<>();
        DesktopUtils.OsType desktopOs = DesktopUtils.detectBasicOs();
        for (GuiRenderingMethod renderingMethod : GuiRenderingMethod.getAvailableMethods()) {
            renderingMethodKeys.add(renderingMethod.getPropertyValue());
            if (renderingMethod == GuiRenderingMethod.DEFAULT) {
                renderingMethodNames.add(resourceBundle.getString("renderingMethod.default"));
            } else {
                if (renderingMethod == GuiRenderingMethod.SOFTWARE && desktopOs == DesktopUtils.OsType.WINDOWS) {
                    renderingMethodNames.add(resourceBundle.getString("renderingMethod.software.windows"));
                } else {
                    String propertyValue = renderingMethod.getPropertyValue();
                    renderingMethodNames.add(resourceBundle.getString("renderingMethod." + propertyValue));
                }
            }
        }

        fontAntialiasingKeys = new ArrayList<>();
        fontAntialiasingNames = new ArrayList<>();
        for (GuiFontAntialiasing fontAntialiasing : GuiFontAntialiasing.getAvailable()) {
            fontAntialiasingKeys.add(fontAntialiasing.getPropertyValue());
            if (fontAntialiasing == GuiFontAntialiasing.DEFAULT) {
                fontAntialiasingNames.add(resourceBundle.getString("fontAntialiasing.default"));
            } else {
                String propertyValue = fontAntialiasing.getPropertyValue();
                fontAntialiasingNames.add(resourceBundle.getString("fontAntialiasing." + propertyValue));
            }
        }

        guiScalingKeys = new ArrayList<>();
        guiScalingNames = new ArrayList<>();
        for (GuiScaling guiScaling : GuiScaling.getAvailable()) {
            guiScalingKeys.add(guiScaling.getPropertyValue());
            if (guiScaling == GuiScaling.DEFAULT) {
                guiScalingNames.add(resourceBundle.getString("guiScaling.default"));
            } else {
                String propertyValue = guiScaling.getPropertyValue();
                guiScalingNames.add(resourceBundle.getString("guiScaling." + propertyValue));
            }
        }

        if (DesktopUtils.detectBasicOs() == DesktopUtils.OsType.MACOSX) {
            List<GuiMacOsAppearance> guiMacOsAppearances = GuiMacOsAppearance.getAvailable();
            guiMacOsAppearanceKeys = new ArrayList<>();
            guiMacOsAppearanceNames = new ArrayList<>();
            for (GuiMacOsAppearance macOsAppearance : guiMacOsAppearances) {
                guiMacOsAppearanceKeys.add(macOsAppearance.getPropertyValue());
                if (macOsAppearance == GuiMacOsAppearance.DEFAULT) {
                    guiMacOsAppearanceNames.add(resourceBundle.getString("macOsAppearances.default"));
                } else {
                    String propertyValue = macOsAppearance.getPropertyValue();
                    guiMacOsAppearanceNames.add(resourceBundle.getString("macOsAppearances." + propertyValue));
                }
            }
        }
    }

    @Override
    public SettingsComponent createComponent() {
        if (!valuesInitialized) {
            valuesInitialized = true;
            initValues();
        }

        Map<String, ConfigurableLafProvider> configLafProviders = new HashMap<>();
        List<LafProvider> lafProviders = App.getModule(UiThemeModuleApi.class).getLafProviders();
        configLafProviders.put(METAL_LAF_ID, new ConfigurableLafProvider() {
            @Override
            public SettingsComponentProvider getSettingsComponentProvider() {
                return () -> new MetalLafOptionsPanel();
            }

            @Override
            public String getLafId() {
                return METAL_LAF_ID;
            }

            @Override
            public String getLafName() {
                return "Metal";
            }

            @Override
            public void installLaf() {
                // Empty
            }

            @Override
            public void applyLaf() {
                // Empty
            }
        });
        configLafProviders.put(NIMBUS_LAF_ID, new ConfigurableLafProvider() {
            @Override
            public SettingsComponentProvider getSettingsComponentProvider() {
                return () -> new NimbusLafOptionsPanel();
            }

            @Override
            public String getLafId() {
                return NIMBUS_LAF_ID;
            }

            @Override
            public String getLafName() {
                return "Nimbus";
            }

            @Override
            public void installLaf() {
                // Empty
            }

            @Override
            public void applyLaf() {
                // Empty
            }
        });

        for (LafProvider lafProvider : lafProviders) {
            if (lafProvider instanceof ConfigurableLafProvider) {
                configLafProviders.put(lafProvider.getLafId(), (ConfigurableLafProvider) lafProvider);
            }
        }

        ThemeSettingsPanel themeOptionsPanel = new ThemeSettingsPanel();
        themeOptionsPanel.setThemes(themes, themeNames, configLafProviders);
        themeOptionsPanel.setIconSets(iconSets, iconSetNames);
        themeOptionsPanel.setRenderingModes(renderingMethodKeys, renderingMethodNames);
        themeOptionsPanel.setFontAntialiasings(fontAntialiasingKeys, fontAntialiasingNames);
        themeOptionsPanel.setGuiScalings(guiScalingKeys, guiScalingNames);
        if (DesktopUtils.detectBasicOs() == DesktopUtils.OsType.MACOSX) {
            themeOptionsPanel.setMacOsAppearances(guiMacOsAppearanceKeys, guiMacOsAppearanceNames);
        }
        themeOptionsPanel.setController(new ThemeSettingsPanel.Controller() {

            Map<String, SettingsComponent> themeOptionsComponents = new HashMap<>();

            @Override
            public void configureTheme(ConfigurableLafProvider lafProvider, SettingsOptionsProvider settingsOptionsProvider) {
                SettingsComponent settingsComponent = themeOptionsComponents.get(lafProvider.getLafId());
                if (settingsComponent == null) {
                    SettingsComponentProvider settingsComponentProvider = lafProvider.getSettingsComponentProvider();
                    settingsComponent = settingsComponentProvider.createComponent();
                    settingsComponent.loadFromOptions(settingsOptionsProvider);
                }
                final SettingsComponent finalSettingsComponent = settingsComponent;

                DefaultControlPanel controlPanel = new DefaultControlPanel();
                WindowModuleApi windowModule = App.getModule(WindowModuleApi.class);
                FrameModuleApi frameModule = App.getModule(FrameModuleApi.class);

                final WindowHandler dialog = windowModule.createDialog(frameModule.getFrame(), Dialog.ModalityType.APPLICATION_MODAL, (JComponent) settingsComponent, controlPanel);
                UiThemeModule themeModule = (UiThemeModule) App.getModule(UiThemeModuleApi.class);
                ResourceBundle resourceBundle = themeModule.getResourceBundle();
                ((JDialog) dialog.getWindow()).setTitle(resourceBundle.getString("theme.optionsWindow.title"));
                controlPanel.setController((actionType) -> {
                    switch (actionType) {
                        case OK: {
                            themeOptionsComponents.put(lafProvider.getLafId(), finalSettingsComponent);
                            break;
                        }
                        case CANCEL: {
                            // ignore
                            break;
                        }
                    }
                    dialog.close();
                });

                dialog.showCentered(frameModule.getFrame());
            }

            @Override
            public void saveModifiedThemes(SettingsOptionsProvider settingsOptionsProvider) {
                for (SettingsComponent component : themeOptionsComponents.values()) {
                    component.saveToOptions(settingsOptionsProvider);
                }
            }
        });
        return themeOptionsPanel;
    }
}
