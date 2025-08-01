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

import java.net.URL;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;

public class PeriodDateController implements Initializable {

    public Button exit;
    public DatePicker periodDate;
    public Date result = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        LocalDate dateNow = LocalDate.now();
        periodDate.setValue(LocalDate.of(dateNow.getYear(), dateNow.getMonth(), dateNow.getDayOfMonth()));
    }

    public Date getResult() {
        return result;
    }

    public void cancel() {
        result = null;
        Stage current = (Stage) exit.getScene().getWindow();
        current.close();
    }

    public void save() {
        Stage current = (Stage) exit.getScene().getWindow();
        result = Timestamp.valueOf(LocalDateTime.of(periodDate.getValue(),
                LocalTime.now()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        current.close();
    }
}
