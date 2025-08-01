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

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.MenuItem;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.dialogs.Dialogs;
import static uk.chromis.administration.main.Start.INTERNALANCHOR;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.Datas;
import uk.chromis.data.loader.PreparedSentence;
import uk.chromis.data.loader.SerializerReadInteger;
import uk.chromis.data.loader.SerializerWriteBasicExt;
import uk.chromis.data.loader.Session;
import uk.chromis.data.loader.SessionFactory;
import uk.chromis.data.loader.StaticSentence;
import uk.chromis.pos.forms.LocalResource;

public class LogicalUse {

    private static Session session;

    public LogicalUse() {
        session = SessionFactory.getInstance().getSession();
    }

    public Boolean getBooleanCount(String sql) {
        try {
            Object count = new StaticSentence(session,
                    sql, null,
                    SerializerReadInteger.INSTANCE
            ).find();
            return (Integer) count != 0;
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "get Boolean check from SQL failed");
        }
        return false;
    }

    public void setPeriodDate(MenuItem menuItem) {
        try {
            Stage showStage = new Stage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/menu/perioddate.fxml"), LocalResource.resources);
            PeriodDateController periodDateControl = new PeriodDateController();
            loader.setController(periodDateControl);
            Parent root = loader.load();
            Scene scene = new Scene(root, 300, 154);
            scene.getStylesheets().add(LocalResource.cssResource);
            showStage.setScene(scene);
            showStage.initStyle(StageStyle.UNDECORATED);
            showStage.initModality(Modality.APPLICATION_MODAL);
            Stage current = (Stage) INTERNALANCHOR.getScene().getWindow();
            showStage.setX(current.getX() + (current.getWidth() / 2) - 150);
            showStage.setY(current.getY() + (current.getHeight() / 2) - 77);
            showStage.setMinWidth(816);
            showStage.showAndWait();
            if (periodDateControl.getResult() != null) {
                try {
                    new PreparedSentence(session,
                            "insert into accountperiod (startdate) values (?)",
                            new SerializerWriteBasicExt(new Datas[]{Datas.TIMESTAMP}, new int[]{0})
                    ).exec(new Object[] {periodDateControl.getResult()});                    
                    DatabaseLogic.getInstance().runSimpleSQL("update stockcurrent set openingvalue = 0.00, units = 0.00 ");                                        
                } catch (BasicException e) {
                    Dialogs.errorAlert(e, "check for stock take reports Error");
                }
                menuItem.setDisable(true);
            }
        } catch (IOException ex) {
        }

    }

}
