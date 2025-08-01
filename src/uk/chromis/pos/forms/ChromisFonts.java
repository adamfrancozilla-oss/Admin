/*
**    Chromis POS  - Open Source Point of Sale
**
**    This file is part of Chromis POS Version Chromis V1.5.4
**
**    Copyright (c) 2015-2023 Chromis & previous Openbravo POS related works   
**
**    https://www.chromis.co.uk
**   
**    Chromis POS is free software: you can redistribute it and/or modify
**    it under the terms of the GNU General Public License as published by
**    the Free Software Foundation, either version 3 of the License, or
**    (at your option) any later version.
**
**    Chromis POS is distributed in the hope that it will be useful,
**    but WITHOUT ANY WARRANTY; without even the implied warranty of
**    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
**    GNU General Public License for more details.
**
**    You should have received a copy of the GNU General Public License
**    along with Chromis POS.  If not, see <http://www.gnu.org/licenses/>
**
 */
package uk.chromis.pos.forms;

import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

public class ChromisFonts {

    public static Font DEFAULTFONT;
    public static Font DEFAULTFONT18;
    public static Font DEFAULTFONTBOLD;
    public static Font DEFAULTBUTTONFONT;
    public static Font CHROMISFONT;
    public static Font CHROMISFONTBOLD;
    public static java.awt.Font DEFAULTSWINGFONT;
    public static java.awt.Font CHROMISSWINGFONT;
    

    public static void setFont(String fontName) {

        DEFAULTFONT = Font.font(fontName, FontWeight.NORMAL, FontPosture.REGULAR, 16);
        DEFAULTFONT18 = Font.font(fontName, FontWeight.NORMAL, FontPosture.REGULAR, 18);
        DEFAULTFONTBOLD = Font.font(fontName, FontWeight.BOLD, FontPosture.REGULAR, 16);
        DEFAULTBUTTONFONT = Font.font(fontName, FontWeight.BOLD, FontPosture.REGULAR, 18);
        CHROMISFONT = Font.font("Courgette", FontWeight.NORMAL, FontPosture.REGULAR, 14);
        CHROMISFONTBOLD = Font.font("Courgette", FontWeight.BOLD, FontPosture.REGULAR, 14);
        DEFAULTSWINGFONT = new java.awt.Font(fontName, java.awt.Font.PLAIN, 16);
        CHROMISSWINGFONT = new java.awt.Font("Courgette", java.awt.Font.PLAIN, 14);
      
    }

}
