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


package uk.chromis.custom.controls;

import uk.chromis.administration.KeyedData;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.HashMap;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.JList;

public class ExtendedJList extends JList {

    private HashMap<String, String> nameMap = new HashMap<>();

    public ExtendedJList() {
        super();
    }

    public ExtendedJList(List<KeyedData> list) {
        ObservableList<KeyedData> obsList = FXCollections.observableArrayList(list);
        setItemList(obsList);
    }

    public void setItemList(List<KeyedData> list) {
        ObservableList<KeyedData> obsList = FXCollections.observableArrayList(list);
        setItemList(obsList);
    }

    public ExtendedJList(ObservableList<KeyedData> list) {
        setItemList(list);
    }

    public void setItemList(ObservableList<KeyedData> list) {
        list.forEach((k) -> {
            nameMap.put(k.idProperty().getValue(), k.nameProperty().getValue());
        });

        DefaultListModel listModel = new DefaultListModel();

        list.forEach((k) -> {
            listModel.addElement(k.getName());
        });
        setModel(listModel);
    }

    public String getSelectedKey() {
        for (Object i : nameMap.keySet()) {
            if (nameMap.get(i).equals(getSelectedValue())) {
                return (String) i;
            }
        }
        return null;
    }

}
