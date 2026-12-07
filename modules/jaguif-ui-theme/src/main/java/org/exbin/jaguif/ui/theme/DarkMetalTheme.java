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
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import org.jspecify.annotations.NullMarked;

/**
 * Dark Metal theme derived from NetBeans.
 */
@NullMarked
public class DarkMetalTheme extends DefaultMetalTheme {

    protected final ColorUIResource primary1 = new ColorUIResource(121, 121, 125);
    protected final ColorUIResource primary2 = new ColorUIResource(71, 71, 75);
    protected final ColorUIResource primary3 = new ColorUIResource(99, 99, 99);
    protected final ColorUIResource secondary1 = new ColorUIResource(113, 113, 113);
    protected final ColorUIResource secondary2 = new ColorUIResource(91, 91, 95);
    protected final ColorUIResource secondary3 = new ColorUIResource(51, 51, 55);
    protected final ColorUIResource black = new ColorUIResource(222, 222, 222);
    protected final ColorUIResource white = new ColorUIResource(18, 30, 49);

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
}
