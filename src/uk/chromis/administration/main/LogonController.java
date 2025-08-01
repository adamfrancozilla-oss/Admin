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


package uk.chromis.administration.main;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import javafx.fxml.Initializable;
import javafx.scene.layout.AnchorPane;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.data.loader.ConnectionFactory;
import uk.chromis.pos.forms.LocalResource;
import uk.chromis.pos.util.Hashcypher;

public class LogonController implements Initializable {

    public AnchorPane anchor;
    public AnchorPane INTERNALANCHOR;
    public Label name;
    public Label password;
    public TextField userName;
    public PasswordField userPassword;
    public Button login;

    private Boolean authenticated = false;
    private String user;
    private String id;
    private Integer rightsLevel = 0;
    private String role = null;
    private HashSet<String> m_apermissions;
    private HashSet<String> reports;

    public void initialize(URL location, ResourceBundle resources) {
        userName.setText("Administrator");
    }

    public void exitSystem() {
        System.exit(0);
    }

    public void login() {
        Connection con = ConnectionFactory.getInstance().getConnection();
        Hashcypher hash = new Hashcypher();
        String sql;
        PreparedStatement stmt;
        ResultSet rs;
        user = "";

        m_apermissions = new HashSet();
        reports = new HashSet();
        try {
            sql = "select * from people where card = ? ";
            stmt = con.prepareStatement(sql);
            stmt.setString(1, userName.getText());
            rs = stmt.executeQuery();
            while (rs.next()) {
                authenticated = true;
                user = rs.getString("name");
                role = rs.getString("role");
                id = rs.getString("id");
            }

            if (user.isBlank()) {
                sql = "select * from people where name = ? ";
                stmt = con.prepareStatement(sql);
                stmt.setString(1, userName.getText());
                rs = stmt.executeQuery();
                while (rs.next()) {
                    authenticated = hash.authenticate(userPassword.getText(), rs.getString("apppassword"));
                    user = userName.getText();
                    role = rs.getString("role");
                    id = rs.getString("id");
                }
            }

            sql = "select permissions from roles where id =? ";
            stmt = con.prepareStatement(sql);
            stmt.setString(1, role);
            rs = stmt.executeQuery();
            while (rs.next()) {
                ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(rs.getBytes("permissions")));
                ArrayList<Object> list = (ArrayList<Object>) ois.readObject();
                for (Object o : list) {
                    m_apermissions.add((String) o);
                }
            }

            sql = "select rightslevel from roles where id =? ";
            stmt = con.prepareStatement(sql);
            stmt.setString(1, role);
            rs = stmt.executeQuery();
            while (rs.next()) {
                rightsLevel = rs.getInt("rightslevel");
            }

        } catch (SQLException ex) {

        } catch (IOException | ClassNotFoundException ex) {
            Logger.getLogger(LogonController.class.getName()).log(Level.SEVERE, null, ex);
        }

        if (authenticated) {
            Stage stage = (Stage) userName.getScene().getWindow();
            stage.close();
        } else {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.unableToLogin"), (Stage) userName.getScene().getWindow(), true);
            userName.setText("");
            userPassword.setText("");
        }
    }

    public Integer getUserRightsLevel() {
        return rightsLevel;
    }

    public String getActiveUser() {
        return user;
    }

    public String getUserId() {
        return id;
    }

    public Boolean hasPemissions(String access){
      return  m_apermissions.contains(access);
    }
    
    public HashSet<String> getPermissions() {
        return m_apermissions;
    }

    public String getRole() {
        return role;
    }
}
