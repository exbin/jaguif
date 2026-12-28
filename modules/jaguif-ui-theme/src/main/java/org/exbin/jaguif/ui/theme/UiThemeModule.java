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
package org.exbin.jaguif.ui.theme;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.jspecify.annotations.NullMarked;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.metal.MetalTheme;
import javax.swing.plaf.metal.OceanTheme;
import org.exbin.jaguif.App;
import org.exbin.jaguif.frame.api.FrameModuleApi;
import org.exbin.jaguif.language.api.LanguageModuleApi;
import org.exbin.jaguif.ui.api.UiModuleApi;
import org.exbin.jaguif.ui.theme.api.LafProvider;
import org.exbin.jaguif.ui.theme.settings.ThemeOptions;
import org.exbin.jaguif.utils.DesktopUtils;
import org.exbin.jaguif.ui.theme.api.UiThemeModuleApi;
import org.exbin.jaguif.ui.theme.settings.ThemeSettingsComponent;
import org.exbin.jaguif.options.settings.api.OptionsSettingsModuleApi;
import org.exbin.jaguif.options.api.OptionsModuleApi;
import org.exbin.jaguif.options.settings.api.ApplySettingsContribution;
import org.exbin.jaguif.options.settings.api.OptionsSettingsManagement;
import org.exbin.jaguif.options.settings.api.SettingsComponentContribution;
import org.exbin.jaguif.options.settings.api.SettingsPageContributionRule;
import org.exbin.jaguif.ui.theme.settings.MetalLafOptions;
import org.exbin.jaguif.ui.theme.settings.NimbusLafOptions;
import org.exbin.jaguif.ui.theme.settings.ThemeSettingsApplier;
import org.jspecify.annotations.Nullable;

/**
 * Module user interface handling.
 */
@NullMarked
public class UiThemeModule implements UiThemeModuleApi {

    public static final String SETTINGS_PAGE_ID = "theme";

    private @Nullable
    ResourceBundle resourceBundle;
    private final List<LafProvider> lafProviders = new ArrayList<>();

    public UiThemeModule() {
    }

    public ResourceBundle getResourceBundle() {
        if (resourceBundle == null) {
            resourceBundle = App.getModule(LanguageModuleApi.class).getBundle(UiThemeModule.class);
        }

        return resourceBundle;
    }

    @Override
    public void registerLafPlugin(LafProvider lafProvider) {
        lafProviders.add(lafProvider);
    }

    @Override
    public List<LafProvider> getLafProviders() {
        return lafProviders;
    }

    @Override
    public void registerThemeInit() {
        UiModuleApi uiModule = App.getModule(UiModuleApi.class);
        uiModule.addPreInitAction(() -> {
            OptionsModuleApi optionsModule = App.getModule(OptionsModuleApi.class);
            ThemeOptions themeOptions = new ThemeOptions(optionsModule.getAppOptions());

            LanguageModuleApi languageModule = App.getModule(LanguageModuleApi.class);
            String iconSet = themeOptions.getIconSet();
            if (!iconSet.isEmpty()) {
                languageModule.switchToIconSet(iconSet);
            }

            // Rendering should be initialized first before any GUI is used
            String renderingMode = themeOptions.getRenderingMode();
            if ("software".equals(renderingMode)) {
                System.setProperty("sun.java2d.noddraw", "true");
            } else if ("directdraw".equals(renderingMode)) {
                System.setProperty("sun.java2d.d3d", "false");
            } else if ("hw_scale".equals(renderingMode)) {
                System.setProperty("sun.java2d.d3d", "true");
                System.setProperty("sun.java2d.ddforcevram", "true");
                System.setProperty("sun.java2d.translaccel", "true");
                System.setProperty("sun.java2d.ddscale", "true");
            } else if ("opengl".equals(renderingMode)) {
                System.setProperty("sun.java2d.opengl", "true");
            } else if ("xrender".equals(renderingMode)) {
                System.setProperty("sun.java2d.xrender", "true");
            } else if ("metal".equals(renderingMode)) {
                System.setProperty("sun.java2d.metal", "true");
            } else if ("wayland".equals(renderingMode)) {
                System.setProperty("awt.toolkit.name", "WLToolkit");
            }

            String guiScaling = themeOptions.getGuiScaling();
            if (!guiScaling.isEmpty()) {
                if ("custom".equals(guiScaling)) {
                    float guiScalingRate = themeOptions.getGuiScalingRate();
                    String scalingRateText = guiScalingRate == Math.floor(guiScalingRate) ? String.format("%.0f", guiScalingRate) : String.valueOf(guiScalingRate);
                    System.setProperty("sun.java2d.uiScale.enabled", "true");
                    System.setProperty("sun.java2d.uiScale", scalingRateText);
                } else {
                    System.setProperty("sun.java2d.uiScale.enabled", guiScaling);
                }
            }

            String fontAntialiasing = themeOptions.getFontAntialiasing();
            if (!fontAntialiasing.isEmpty()) {
                System.setProperty("awt.useSystemAAFontSettings", fontAntialiasing);
            }

            if (DesktopUtils.detectBasicOs() == DesktopUtils.OsType.MACOSX) {
                boolean useScreenMenuBar = themeOptions.isUseScreenMenuBar();
                if (useScreenMenuBar) {
                    System.setProperty("apple.laf.useScreenMenuBar", "true");
                }

                String macOsAppearance = themeOptions.getMacOsAppearance();
                String parameter = null;
                if ("light".equals(macOsAppearance)) {
                    parameter = "NSAppearanceNameAqua";
                } else if ("dark".equals(macOsAppearance)) {
                    parameter = "NSAppearanceNameDarkAqua";
                } else if ("system".equals(macOsAppearance)) {
                    parameter = "system";
                }

                if (parameter != null) {
                    System.setProperty("apple.awt.application.appearance", parameter);
                }
            }

            for (LafProvider lafProvider : lafProviders) {
                lafProvider.installLaf();
            }

            switchToLookAndFeel(themeOptions.getLookAndFeel());
        });
    }

    public void switchToLookAndFeel(String laf) {
        if (ThemeSettingsComponent.METAL_LAF_ID.equals(laf)) {
            OptionsModuleApi optionsModule = App.getModule(OptionsModuleApi.class);
            MetalLafOptions metalLafOptions = new MetalLafOptions(optionsModule.getAppOptions());
            String fontMode = metalLafOptions.getFontMode();
            if (!fontMode.isEmpty()) {
                MetalLafFontMode metalFontMode = MetalLafFontMode.valueOf(fontMode);
                switch (metalFontMode) {
                    case PLAIN:
                        UIManager.put("swing.boldMetal", Boolean.FALSE);
                        break;
                    case BOLD:
                        UIManager.put("swing.boldMetal", Boolean.TRUE);
                        break;
                    default:
                        throw new AssertionError();
                }
            }

            String metalTheme = metalLafOptions.getMetalTheme();
            if (!metalTheme.isEmpty()) {
                MetalTheme theme;
                try {
                    MetalLafTheme metalLafTheme = MetalLafTheme.valueOf(metalTheme);
                    switch (metalLafTheme) {
                        case DEFAULT:
                            theme = null;
                            break;
                        case DARK:
                            theme = new DarkMetalTheme();
                            break;
                        case OCEAN:
                            theme = new OceanTheme();
                            break;
                        case STEEL:
                            theme = new DefaultMetalTheme();
                            break;
                        default:
                            throw new AssertionError();
                    }

                    if (theme != null) {
                        MetalLookAndFeel.setCurrentTheme(theme);
                    }
                    UIManager.setLookAndFeel(new MetalLookAndFeel());
                } catch (UnsupportedLookAndFeelException ex) {
                    Logger.getLogger(UiThemeModule.class.getName()).log(Level.SEVERE, null, ex);
                }
            }

            return;
        } else if (ThemeSettingsComponent.NIMBUS_LAF_ID.equals(laf)) {
            OptionsModuleApi optionsModule = App.getModule(OptionsModuleApi.class);
            NimbusLafOptions nimbusLafOptions = new NimbusLafOptions(optionsModule.getAppOptions());
            String nimbusTheme = nimbusLafOptions.getNimbusTheme();
            if (NimbusLafTheme.GRAY.name().equals(nimbusTheme)) {
                Color caretForeground = new Color(230, 230, 230);
                Color selectionBackground = new Color(104, 93, 156);
                Color selectedText = new Color(255, 255, 255);

                UIManager.put("control", new Color(128, 128, 128));
                UIManager.put("info", new Color(128, 128, 128));
                UIManager.put("nimbusBase", new Color(18, 30, 49));
                UIManager.put("nimbusAlertYellow", new Color(248, 187, 0));
                UIManager.put("nimbusDisabledText", new Color(196, 196, 196));
                UIManager.put("nimbusFocus", new Color(115, 164, 209));
                UIManager.put("nimbusGreen", new Color(176, 179, 50));
                UIManager.put("nimbusInfoBlue", new Color(66, 139, 221));
                UIManager.put("nimbusLightBackground", new Color(18, 30, 49));
                UIManager.put("nimbusOrange", new Color(191, 98, 4));
                UIManager.put("nimbusRed", new Color(169, 46, 34));
                UIManager.put("nimbusSelectedText", selectedText);
                UIManager.put("nimbusSelectionBackground", selectionBackground);
                UIManager.put("text", new Color(230, 230, 230));
                UIManager.put("PropSheet.setBackground", new Color(112, 112, 112));
                UIManager.put("PropSheet.selectedSetBackground", new Color(100, 100, 100));
                UIManager.put("TextField.selectionForeground", selectedText);
                UIManager.put("TextField.selectionBackground", selectionBackground);
                UIManager.put("TextField.caretForeground", caretForeground);
                UIManager.put("selection.highlight", new Color(202, 152, 0));
                UIManager.put("textArea.background", new Color(128, 128, 128));
                UIManager.put("List[Selected].textForeground", UIManager.getColor("nimbusSelectedText"));
            } else if (NimbusLafTheme.DARK.name().equals(nimbusTheme)) {
                Color caretForeground = new Color(230, 230, 230);
                Color selectionBackground = new Color(58, 96, 142);
                Color selectedText = new Color(255, 255, 255);

                UIManager.put("control", new Color(45, 48, 53));
                UIManager.put("info", new Color(45, 48, 53));
                UIManager.put("nimbusBase", new Color(30, 32, 36));
                UIManager.put("nimbusAlertYellow", new Color(248, 187, 0));
                UIManager.put("nimbusDisabledText", new Color(128, 128, 128));
                UIManager.put("nimbusFocus", new Color(115, 164, 209));
                UIManager.put("nimbusGreen", new Color(176, 179, 50));
                UIManager.put("nimbusInfoBlue", new Color(66, 139, 221));
                UIManager.put("nimbusLightBackground", new Color(36, 39, 44));
                UIManager.put("nimbusOrange", new Color(191, 98, 4));
                UIManager.put("nimbusRed", new Color(169, 46, 34));
                UIManager.put("nimbusSelectedText", selectedText);
                UIManager.put("nimbusSelectionBackground", selectionBackground);
                UIManager.put("text", new Color(220, 223, 228));
                UIManager.put("PropSheet.setBackground", new Color(112, 112, 112));
                UIManager.put("PropSheet.selectedSetBackground", new Color(100, 100, 100));
                UIManager.put("TextField.selectionForeground", selectedText);
                UIManager.put("TextField.selectionBackground", selectionBackground);
                UIManager.put("TextField.caretForeground", caretForeground);
                UIManager.put("selection.highlight", new Color(202, 152, 0));
                UIManager.put("textArea.background", new Color(128, 128, 128));
                UIManager.put("List[Selected].textForeground", UIManager.getColor("nimbusSelectedText"));
            }
        }

        for (LafProvider provider : lafProviders) {
            if (laf.equals(provider.getLafId())) {
                provider.applyLaf();
                return;
            }
        }

        try {
            if (laf.isEmpty()) {
                String osName = System.getProperty("os.name").toLowerCase();
                if (!osName.startsWith("windows") && !osName.startsWith("mac")) {
                    // Try "GTK+" on linux
                    try {
                        UIManager.setLookAndFeel("com.sun.java.swing.plaf.gtk.GTKLookAndFeel");
                    } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException ex) {
                        laf = UIManager.getSystemLookAndFeelClassName();
                    }
                } else {
                    laf = UIManager.getSystemLookAndFeelClassName();
                }
            }

            if (laf != null && !laf.isEmpty()) {
//                LookAndFeelApplier applier = lafPlugins.get(laf);
//                if (applier != null) {
//                    applier.applyLookAndFeel(laf);
//                } else {
                UIManager.setLookAndFeel(laf);
//                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException ex) {
            Logger.getLogger(UiThemeModule.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public void registerSettings() {
        OptionsSettingsModuleApi settingsModule = App.getModule(OptionsSettingsModuleApi.class);
        OptionsSettingsManagement settingsManagement = settingsModule.getMainSettingsManager();

        settingsManagement.registerSettingsOptions(ThemeOptions.class, (optionsStorage) -> new ThemeOptions(optionsStorage));
        settingsManagement.registerSettingsOptions(MetalLafOptions.class, (optionsStorage) -> new MetalLafOptions(optionsStorage));
        settingsManagement.registerSettingsOptions(NimbusLafOptions.class, (optionsStorage) -> new NimbusLafOptions(optionsStorage));

        settingsManagement.registerApplySetting(ThemeOptions.class, new ApplySettingsContribution(ThemeSettingsApplier.APPLIER_ID, new ThemeSettingsApplier()));
        settingsManagement.registerApplyContextSetting(Object.class, new ApplySettingsContribution(ThemeSettingsApplier.APPLIER_ID, new ThemeSettingsApplier()));

        SettingsComponentContribution settingsComponent = settingsManagement.registerComponent(ThemeSettingsComponent.COMPONENT_ID, new ThemeSettingsComponent());
        settingsManagement.registerSettingsRule(settingsComponent, new SettingsPageContributionRule(FrameModuleApi.SETTINGS_PAGE_ID));
    }
}
