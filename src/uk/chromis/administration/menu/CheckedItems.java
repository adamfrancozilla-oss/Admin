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

import java.util.HashMap;
import uk.chromis.commons.utils.TerminalInfo;
import uk.chromis.custom.controls.WebCamera;

public class CheckedItems {

    private static CheckedItems instance = null;
    private static HashMap<String, Boolean> checkMenuList;// = new HashMap<>();

    public static CheckedItems getInstance() {
        if (instance == null) {
            instance = new CheckedItems();
            checkMenuList = new HashMap<>();
        }
        return instance;
    }

    public void setOption(String value) {
        if (instance == null) {
            instance = new CheckedItems();
            checkMenuList = new HashMap<>();
        }

        try {
            Boolean result = checkMenuList.get(value);
            result = !result;
            checkMenuList.put(value, result);
            processCheckedItems(value, result);
        } catch (Exception e) {
            //selected for the first time so must be true
            checkMenuList.put(value, true);
            processCheckedItems(value, true);
        }
    }

    public void setOption(String value, Boolean state) {
        if (instance == null) {
            instance = new CheckedItems();
            checkMenuList = new HashMap<>();
        }
        checkMenuList.put(value, state);
    }

    public Boolean getCheckedMenuState(String value) {
        if (checkMenuList == null || checkMenuList.isEmpty()) {
            return false;
        }
        try {
            return (checkMenuList.get(value) == null) ? false : checkMenuList.get(value);
        } catch (Exception e) {
            return false;
        }
    }

    //if we need to perform an action on check change do it here
    private void processCheckedItems(String value, Boolean result) {
        switch (value) {
            case "webcam":
                actionWebcam(result);
                break;
        }

    }

    private void actionWebcam(Boolean result) {
        TerminalInfo.setWebCam(CheckedItems.getInstance().getCheckedMenuState("webcam"));
        if (TerminalInfo.isWebCamActive()) {
            WebCamera.getInstance().getWebcam();
        }
    }

    public void resetPickupID() {


    }

}
