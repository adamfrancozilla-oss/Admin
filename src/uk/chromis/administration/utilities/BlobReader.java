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


package uk.chromis.administration.utilities;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javax.imageio.ImageIO;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.administration.resources.ResourceDataLogic;
import uk.chromis.data.loader.ConnectionFactory;
import uk.chromis.pos.forms.LocalResource;

/**
 *
 * @author John
 */
public class BlobReader {

    private static Connection con;
    private ResourceDataLogic resourceDataLogic = new ResourceDataLogic();

    public void BlobReader() {
        con = ConnectionFactory.getInstance().getConnection();

        new File(System.getProperty("user.dir") + "/ChromisFiles").mkdirs();

        try {
            String sql = "select * from resources where restype='0'";
            Statement pstmt = con.createStatement();

            ResultSet rs = pstmt.executeQuery(sql);
            while (rs.next()) {
                java.sql.Blob blob = rs.getBlob("content");

                if (rs.getString("name").indexOf('/') == -1) {
                    InputStream in = blob.getBinaryStream();
                    String extension = (rs.getString("extension") != null) ? "." + rs.getString("extension") : "";
                    OutputStream out = new FileOutputStream(System.getProperty("user.dir") + "/ChromisFiles/" + rs.getString("name") + extension);
                    byte[] buff = new byte[4096];  // how much of the blob to read/write at a time
                    int len = 0;

                    while ((len = in.read(buff)) != -1) {
                        out.write(buff, 0, len);
                    }

                }
            }

            sql = "select * from resources where restype='1'";
            pstmt = con.createStatement();

            rs = pstmt.executeQuery(sql);
            while (rs.next()) {
                Image image = resourceDataLogic.getResourceAsImage(rs.getString("name"));

                BufferedImage bImage = SwingFXUtils.fromFXImage(image, null);
                try {
                    File outputFile = new File(System.getProperty("user.dir") + "/ChromisFiles/" + rs.getString("name") + ".png");
                    ImageIO.write(bImage, "png", outputFile);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

            Dialogs.showDialog(350, 150, Dialogs.INFORMATION, LocalResource.getString("dialog.savedResources"), Start.BASESTAGE, true);

            //Image image = resourceDataLogic.getResourceAsImage(selectedResource.getName());
        } catch (SQLException ex) {
            Logger.getLogger(BlobReader.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(BlobReader.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
