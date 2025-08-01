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
package uk.chromis.administration.changepassword;

import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import uk.chromis.data.loader.ConnectionFactory;
import uk.chromis.pos.util.Hashcypher;

import java.awt.*;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.pos.forms.LocalResource;

public class ChangePasswordController implements Initializable {

    public Pane chromisLogo;
    public TextField userName;
    public PasswordField currentPassword;
    public PasswordField newPassword;
    public PasswordField confirmPassword;
    public Button btnOK;

    private Boolean authenticated = false;
    private String user;
    private String appPassword = null;

    private Boolean changeUserPWD = false;
    private Boolean newUser = false;

    public void setUser(String user) {
        changeUserPWD = true;
        this.user = user;
    }

    public void setNewUser(String user) {
        changeUserPWD = true;
        newUser = true;
        this.user = user;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        chromisLogo.getChildren().addAll(new ImageView(getClass().getResource("/uk/chromis/administration/images/chromis-logo2.png").toString()));
        Toolkit.getDefaultToolkit().getScreenSize();
        btnOK.setDefaultButton(true);
    }

    public void cancel() {
        Stage stage = (Stage) btnOK.getScene().getWindow();
        stage.close();
    }

    public String getAppPassword() {
        return appPassword;
    }

    public void changed() {
        Connection con = ConnectionFactory.getInstance().getConnection();
        String sql;
        PreparedStatement stmt;
        ResultSet rs;
        String storedPassword = null;

        if (changeUserPWD) {
            if (newPassword.getText().equals(confirmPassword.getText())) {

                if (storedPassword != null && storedPassword.equals(Hashcypher.hashString(confirmPassword.getText()))) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.oldNewPasswordsSame"), (Stage) newPassword.getScene().getWindow(), true);
                    return;
                }
                if (newPassword.getText().length() < 6) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.userPasswordTooShort"), (Stage) newPassword.getScene().getWindow(), true);
                    return;
                }

                if (!newUser) {
                    try {
                        sql = "update people set apppassword = ? where name = ? ";
                        stmt = con.prepareStatement(sql);
                        stmt.setString(1, Hashcypher.hashString(newPassword.getText()));
                        stmt.setString(2, user);
                        stmt.executeUpdate();
                        appPassword = Hashcypher.hashString(newPassword.getText());
                    } catch (SQLException ex) {
                        System.out.println("error");
                    }
                    Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.userPasswordChanged"), (Stage) newPassword.getScene().getWindow(), true);
                    cancel();
                } else {
                    appPassword = Hashcypher.hashString(newPassword.getText());
                    cancel();
                }

            } else {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.passwordsDoNotMatch"), (Stage) newPassword.getScene().getWindow(), true);
            }
            return;
        }

        //First check the current password
        try {
            sql = "select * from people where name = ? ";
            stmt = con.prepareStatement(sql);
            stmt.setString(1, Start.getActiveUser());
            rs = stmt.executeQuery();
            while (rs.next()) {
                storedPassword = rs.getString("apppassword");
                authenticated = Hashcypher.authenticate(currentPassword.getText(), rs.getString("apppassword"));
            }
        } catch (SQLException ex) {

        }

        if (!authenticated) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.passwordChangeFailed"), (Stage) newPassword.getScene().getWindow(), true);
            return;
        }

        if (newPassword.getText().equals(confirmPassword.getText())) {

            if (storedPassword != null && storedPassword.equals(Hashcypher.hashString(confirmPassword.getText()))) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.oldNewPasswordsSame"), (Stage) newPassword.getScene().getWindow(), true);
                return;
            }
            if (newPassword.getText().length() < 6) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.passwordTooShort"), (Stage) newPassword.getScene().getWindow(), true);
                return;
            }

            try {
                sql = "update people set apppassword = ? where name = ? ";
                stmt = con.prepareStatement(sql);
                stmt.setString(1, Hashcypher.hashString(newPassword.getText()));
                stmt.setString(2, Start.getActiveUser());
                stmt.executeUpdate();
            } catch (SQLException ex) {
                System.out.println("error");
            }
            Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.passwordChanged"), (Stage) newPassword.getScene().getWindow(), true);
        } else {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.passwordsDoNotMatch"), (Stage) newPassword.getScene().getWindow(), true);
        }

    }
}
