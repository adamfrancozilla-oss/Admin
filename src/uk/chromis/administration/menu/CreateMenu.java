/*
**    Chromis Administration  - Open Source Point of Sale
**
**    This file is part of Chromis Administration Version Chromis V1.5.4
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
package uk.chromis.administration.menu;

import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import uk.chromis.data.loader.ConnectionFactory;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.StartController;
import uk.chromis.pos.forms.LocalResource;

public class CreateMenu {

    private final MenuBar menuBar;
    private Menu menu = null;
    private Menu subMenu;
    private MenuItem lineItem;
    private InputStream xmlFile;
    private Boolean separatorFlag = true;
    private Boolean mainItemFlag = true;
    private CheckMenuItem checkMenuItem;
    private HashSet<String> m_apermissions;
    private Integer rightsLevel;
    private final LogicalUse lu = new LogicalUse();

    public CreateMenu(MenuBar menuBar) {
        this.menuBar = menuBar;
        m_apermissions = new HashSet<>();
    }

    public void setPermission(HashSet<String> permissions, Integer rightslevel) {
        this.m_apermissions = permissions;
        this.rightsLevel = rightslevel;
    }

    public void setPermission() {
        m_apermissions = new HashSet<>();
    }

    public void populateLoginMenu() {
        menuBar.getMenus().clear();
        xmlFile = getClass().getResourceAsStream("loginmenu.xml");
        populate();
        populateFullMenu();
    }

    public void populateLogoutMenu() {
        menuBar.getMenus().clear();
        xmlFile = getClass().getResourceAsStream("logoutmenu.xml");
        populate();
        populateFullMenu();
    }

    private void populateFullMenu() {
        xmlFile = getClass().getResourceAsStream("menu.xml");
        populate();
    }

    private void populate() {

        try {
            DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = builderFactory.newDocumentBuilder();
            Document document = dBuilder.parse(xmlFile);
            document.normalize();

            //get the root node of the XML
            NodeList rootNodes = document.getElementsByTagName("menuBar");
            Node rootNode = rootNodes.item(0);
            //Get rootNode as element
            Element rootElement = (Element) rootNode;

            //get list of all the menu titles for
            NodeList menuList = rootElement.getElementsByTagName("menuTitle");

            for (int i = 0; i < menuList.getLength(); i++) {
                Node menuTitle = menuList.item(i);
                Element menuTitleElement = (Element) menuTitle;

                menu = new Menu(LocalResource.getString(menuTitleElement.getAttribute("text")));
                menuBar.getMenus().addAll(menu);

                NodeList menuItems = menuTitleElement.getElementsByTagName("menuEntry");
                for (int h = 0; h < menuItems.getLength(); h++) {
                    Node itemLine = menuItems.item(h);
                    Element itemLineElement = (Element) itemLine;
                    if (getNodePath(itemLine).equals("/#document/menuBar/menuTitle/menuEntry")) {
                        processEntry(itemLineElement, menu);
                    }
                }
                if (!mainItemFlag) {
                    menuBar.getMenus().remove(menu);
                }
                mainItemFlag = false;
            }
        } catch (ParserConfigurationException ex) {
        } catch (SAXException | IOException ex) {
            Logger.getLogger(CreateMenu.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private String getNodePath(Node node) {
        String nodePath = "";
        String tmp = "/" + node.getNodeName();
        while (node.getNodeType() != 9) {
            node = node.getParentNode();
            nodePath = "/" + node.getNodeName() + tmp;
            tmp = nodePath;
        }
        return nodePath;
    }

    private void processEntry(Element element, Menu menu) {
        switch (element.getAttribute("type")) {
            case "separator":
                if (!separatorFlag) {
                    menu.getItems().add(new SeparatorMenuItem());
                    separatorFlag = true;
                }
                break;
            case "menuitem":
                if (element.getAttribute("permissionclass").length() == 0) {
                    lineItem = new MenuItem(String.format("%-35s", LocalResource.getString(element.getAttribute("text")).trim()));
                    shortCutKeys(element, lineItem);
                    if (element.getAttribute("actionClass").length() != 0 && element.getAttribute("actionMethod").length() != 0) {
                        lineItem.setOnAction((ActionEvent e) -> {
                            if (StartController.jobClass.getValue() != null) {
                                try {
                                    Class cls = Class.forName(StartController.jobClass.getValue());
                                    Object obj = cls.getDeclaredConstructor().newInstance();
                                    Method method = cls.getDeclaredMethod("processDataChecks");
                                    method.invoke(obj);
                                } catch (ClassNotFoundException | NoSuchMethodException | SecurityException | IllegalAccessException | IllegalArgumentException | InvocationTargetException | InstantiationException ex) {
                                    Dialogs.errorAlert(ex, "Show Panel Exit Error");
                                }
                            }
                            callClassByName(element.getAttribute("actionClass"), element.getAttribute("actionMethod"));
                        });

                        if (m_apermissions.contains(element.getAttribute("previousClass")) || m_apermissions.contains(element.getAttribute("accessName"))
                                || element.getAttribute("alwaysAvailable").equalsIgnoreCase("true")) {
                            String showSql = element.getAttribute("showCheck");
//                            if (showSql.isEmpty()) {
                            menu.getItems().add(lineItem);
                            mainItemFlag = true;
//                            } else {
//                                if (lu.getBooleanCount(showSql)) {
//                                    menu.getItems().add(lineItem);
//                                    mainItemFlag = true;
//                                }
//                            }
                        }
                        separatorFlag = false;
                    }
                }
                break;
            case "submenu":
                subMenu = new Menu(String.format("%-35s", element.getAttribute("parent").trim()));
                menu.getItems().add(subMenu);
                NodeList subMenuItems = element.getElementsByTagName("subMenuEntry");
                for (int i = 0; i < subMenuItems.getLength(); i++) {
                    Element tmpElement = (Element) subMenuItems.item(i);
                    NodeList tmpList = tmpElement.getElementsByTagName("menuEntry");
                    for (int k = 0; k < tmpList.getLength(); k++) {
                        Node tmpitemLine = tmpList.item(k);
                        Element subItemLineElement = (Element) tmpitemLine;
                        processEntry(subItemLineElement, subMenu);
                    }
                }
                break;
            case "checkmenuitem":
                checkMenuItem = new CheckMenuItem(String.format("%-35s", LocalResource.getString(element.getAttribute("text")).trim()));
                if (element.getAttribute("actionClass").length() != 0 && element.getAttribute("actionMethod").length() != 0) {
                    checkMenuItem.setOnAction((ActionEvent e) -> {
                        callClassByNameParameter(element.getAttribute("actionClass"), element.getAttribute("actionMethod"), element.getAttribute("option"));
                    });
                }
                menu.getItems().add(checkMenuItem);
                checkMenuItem.setSelected(CheckedItems.getInstance().getCheckedMenuState(element.getAttribute("option")));
                separatorFlag = false;
                mainItemFlag = true;
                break;
            case "singleuseitem":
                if (!lu.getBooleanCount(element.getAttribute("sql"))) {
                    lineItem = new MenuItem(String.format("%-35s", LocalResource.getString(element.getAttribute("text")).trim()));
                    if (element.getAttribute("actionClass").length() != 0 && element.getAttribute("actionMethod").length() != 0) {
                        lineItem.setOnAction((ActionEvent e) -> {
                            callClassByNameParameter(element.getAttribute("actionClass"), element.getAttribute("actionMethod"), (MenuItem) e.getSource());
                            if (((MenuItem) e.getSource()).isDisable()) {
                                menu.getItems().remove((MenuItem) e.getSource());
                            }
                        });
                    }
                    menu.getItems().add(lineItem);
                    separatorFlag = false;
                    mainItemFlag = true;
                }
                break;
        }
    }

    private void shortCutKeys(Element element, MenuItem item) {
        if ((element.getAttribute("shortCutKey1").length() == 1)
                && (convertToKeyCombination(element.getAttribute("shortCutKey2")) != null)) {
            if (convertToKeyCombination(element.getAttribute("shortCutKey3")) != null) {
                item.setAccelerator(new KeyCodeCombination(convertToKeyCode(element.getAttribute("shortCutKey1")),
                        convertToKeyCombination(element.getAttribute("shortCutKey2")),
                        convertToKeyCombination(element.getAttribute("shortCutKey3"))
                ));
            } else {
                item.setAccelerator(new KeyCodeCombination(convertToKeyCode(element.getAttribute("shortCutKey1")),
                        convertToKeyCombination(element.getAttribute("shortCutKey2"))
                ));
            }
        }
    }

    private KeyCode convertToKeyCode(String key) {
        for (KeyCode c : KeyCode.values()) {
            if (c.getName().equals(key.toUpperCase())) {
                return c;
            }
        }
        return null;
    }

    private KeyCombination.Modifier convertToKeyCombination(String str) {
        if (str.equals("")) {
            return null;
        }
        switch (str) {
            case "ALT_ANY":
                return KeyCombination.ALT_ANY;

            case "ALT_DOWN":
                return KeyCombination.ALT_DOWN;

            case "CONTROL_ANY":
                return KeyCombination.CONTROL_ANY;

            case "CONTROL_DOWN":
                return KeyCombination.CONTROL_DOWN;

            case "META_ANY":
                return KeyCombination.META_ANY;

            case "META_DOWN":
                return KeyCombination.META_DOWN;

            case "SHIFT_ANY":
                return KeyCombination.SHIFT_ANY;

            case "SHIFT_DOWN":
                return KeyCombination.SHIFT_DOWN;

        }
        return null;
    }

    public void callClassByName(String clsStr, String funcName) {
        if (funcName == null || clsStr == null) {
            return;
        }
        try {
            Class cls = Class.forName(clsStr);
            Object obj = cls.getDeclaredConstructor().newInstance();
            Method method = cls.getDeclaredMethod(funcName);
            method.invoke(obj);
        } catch (ClassNotFoundException | NoSuchMethodException | SecurityException | IllegalAccessException | IllegalArgumentException | InvocationTargetException ex) {
            Logger.getLogger(CreateMenu.class.getName()).log(Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            Logger.getLogger(CreateMenu.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void callClassByNameParameter(String clsStr, String funcName, String value) {
        if (funcName == null || clsStr == null) {
            return;
        }

        try {
            Class cls = Class.forName(clsStr);
            Object obj = cls.getDeclaredConstructor().newInstance();
            Method method = cls.getDeclaredMethod(funcName, String.class);
            method.invoke(obj, value);
        } catch (ClassNotFoundException | NoSuchMethodException | SecurityException | IllegalAccessException | IllegalArgumentException | InvocationTargetException | InstantiationException ex) {
            Logger.getLogger(CreateMenu.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void callClassByNameParameter(String clsStr, String funcName, MenuItem value) {
        if (funcName == null || clsStr == null) {
            return;
        }

        try {
            Class cls = Class.forName(clsStr);
            Object obj = cls.getDeclaredConstructor().newInstance();
            Method method = cls.getDeclaredMethod(funcName, MenuItem.class);
            method.invoke(obj, value);
        } catch (ClassNotFoundException | NoSuchMethodException | SecurityException | IllegalAccessException | IllegalArgumentException | InvocationTargetException | InstantiationException ex) {
            Logger.getLogger(CreateMenu.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private Boolean isAllowed(String classpermission, String role) {
        Connection con = ConnectionFactory.getInstance().getConnection();
        PreparedStatement stmt;
        ResultSet rs;
        try {
            stmt = con.prepareStatement("select * from rolepermissions where id = ? and class = ? ");
            stmt.setString(1, role);
            stmt.setString(2, classpermission);
            rs = stmt.executeQuery();
            while (rs.next()) {
                return true;
            }
        } catch (SQLException e) {
        }
        return false;
    }
}
