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
import java.awt.Font;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import org.jspecify.annotations.NullMarked;

/**
 * Dark Metal theme derived from NetBeans.
 */
@NullMarked
public class DarkMetalTheme extends DefaultMetalTheme {

    private static final FontUIResource DEFAULT_FONT = new FontUIResource("Dialog", Font.PLAIN, 11); //NOI18N

    private final ColorUIResource primary1 = new ColorUIResource(121, 121, 125);
    private final ColorUIResource primary2 = new ColorUIResource(71, 71, 75);
    private final ColorUIResource primary3 = new ColorUIResource(99, 99, 99);
    private final ColorUIResource secondary1 = new ColorUIResource(113, 113, 113);
    private final ColorUIResource secondary2 = new ColorUIResource(91, 91, 95);
    private final ColorUIResource secondary3 = new ColorUIResource(51, 51, 55);
    private final ColorUIResource black = new ColorUIResource(222, 222, 222);
    private final ColorUIResource white = new ColorUIResource(18, 30, 49);

    @Override
    public String getName() {
        return "Dark";
    }

    @Override
    public void addCustomEntriesToTable(UIDefaults table) {
        super.addCustomEntriesToTable(table);

        UIManager.put("selection.highlight", new Color(202, 152, 0));
        UIManager.put("textArea.background", new Color(51, 51, 55));
        UIManager.put("MenuItem.acceleratorForeground", new Color(198, 198, 198));
        UIManager.put("CheckBoxMenuItem.acceleratorForeground", new Color(198, 198, 198));
        UIManager.put("RadioButtonMenuItem.acceleratorForeground", new Color(198, 198, 198));
    }

    @Override
    protected ColorUIResource getPrimary1() {
        return primary1;
    }

    @Override
    protected ColorUIResource getPrimary2() {
        return primary2;
    }

    @Override
    protected ColorUIResource getPrimary3() {
        return primary3;
    }

    @Override
    protected ColorUIResource getSecondary1() {
        return secondary1;
    }

    @Override
    protected ColorUIResource getSecondary2() {
        return secondary2;
    }

    @Override
    protected ColorUIResource getSecondary3() {
        return secondary3;
    }

    @Override
    protected ColorUIResource getWhite() {
        return white;
    }

    @Override
    protected ColorUIResource getBlack() {
        return black;
    }

    @Override
    public FontUIResource getControlTextFont() {
        return DEFAULT_FONT;
    }

    @Override
    public FontUIResource getSystemTextFont() {
        return DEFAULT_FONT;
    }

    @Override
    public FontUIResource getUserTextFont() {
        return DEFAULT_FONT;
    }

    @Override
    public FontUIResource getMenuTextFont() {
        return DEFAULT_FONT;
    }

    @Override
    public FontUIResource getWindowTitleFont() {
        return DEFAULT_FONT;
    }

    @Override
    public FontUIResource getSubTextFont() {
        return DEFAULT_FONT;
    }

    public static void install() {
        try {
            // Optional: disable bold fonts on Metal controls
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            MetalLookAndFeel.setCurrentTheme(new DarkMetalTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException ex) {
            Logger.getLogger(DarkMetalTheme.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
