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

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;

import java.awt.*;

public class WebCamera {

    private static WebCamera INSTANCE = new WebCamera();
    private Webcam webcam;
    private WebcamPanel wcPanel;

    public static WebCamera getInstance() {
        if (INSTANCE == null) {
            synchronized (WebCamera.class) {
                if (INSTANCE == null) {
                    INSTANCE = new WebCamera();
                }
            }
        }
        return INSTANCE;
    }

    private WebCamera() {
        try {
            webcam = Webcam.getDefault();
            if (webcam == null) {
                return;
            }
            webcam.setViewSize(new Dimension(320, 240));
            wcPanel = new WebcamPanel(webcam);
            wcPanel.setSize(330, 250);
            wcPanel.start();
            wcPanel.setFPSDisplayed(false);
            wcPanel.setDisplayDebugInfo(false);
            wcPanel.setImageSizeDisplayed(true);
            wcPanel.setMirrored(false);
            webcam.open();
            webcam.getDiscoveryService().setEnabled(false);
            webcam.getDiscoveryService().stop();
        } catch (Exception ex) {
            webcam = null;
        }
    }

    public Boolean isCameraAvailable() {
        return !(webcam == null);
    }

    public Boolean isCameraOpen() {
        if (webcam == null) {
            return false;
        }
        return webcam.isOpen();
    }

    public void closeCamera() {
        if (webcam != null) {
            webcam.close();
        }
    }

    public void openCamera() {
        if (webcam != null) {
            if (!isCameraOpen()) {
                webcam.open();
            }
        }
    }

    public WebcamPanel getWebcamPanel() {
        if (wcPanel != null) {
            return wcPanel;
        }
        return null;
    }

    public Webcam getWebcam() {
        if (webcam != null) {
            return webcam;
        }
        return null;
    }

}
