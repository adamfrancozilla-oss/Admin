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
package uk.chromis.administration.users;

import java.awt.image.BufferedImage;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.image.ImageView;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.ImageUtils;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.globals.IconFactory;

public class UserInfo {

    private String userId;
    private String userName;
    private String userFirstName;
    private String userSurname;
    private String userAppPassword;
    private String userCard;
    private String userRole;
    private String siteGuid;
    private Boolean active;
    private Boolean waiter;
    private BufferedImage userImage;
    private ImageView activeImage;
    private ImageView waiterImage;

    public UserInfo() {

    }

    public UserInfo(String userId, String userName, String userFirstName, String userSurname, String userAppPassword, String userCard, String userRole, Boolean active, Boolean waiter, BufferedImage userImage, String siteguid) {
        this.userId = userId;
        this.userName = userName;
        this.userFirstName = userFirstName;
        this.userSurname = userSurname;
        this.userCard = userCard;
        this.userRole = userRole;
        this.userAppPassword = userAppPassword;
        this.siteGuid = siteguid;
        this.userImage = userImage;
        this.active = active;
        this.waiter = waiter;
        this.activeImage = (active) ? IconFactory.getIconImage("tick.png") : null;
        this.waiterImage = (waiter) ? IconFactory.getIconImage("tick.png") : null;

    }

    public ImageView getActiveImage() {
        return activeImage;
    }
    
    public ImageView getWaiterImage() {
        return waiterImage;
    }
    

    public void setUserId(String id) {
        userId = id;
    }

    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserFirstName() {
        return userFirstName;
    }

    public String getUserSurname() {
        return userSurname;
    }

    public String getUserAppPassword() {
        return userAppPassword;
    }

    public String getUserCard() {
        return userCard;
    }

    public String getUserRole() {
        return userRole;
    }

    public String getSiteGuid() {
        return siteGuid;
    }

    public void setUserCard(String userCard) {
        this.userCard = userCard;
    }

    public SimpleStringProperty userIdProperty() {
        return new SimpleStringProperty(userId);
    }

    public SimpleStringProperty userNameProperty() {
        return new SimpleStringProperty(userName);
    }

    public SimpleStringProperty userFirstNameProperty() {
        return new SimpleStringProperty(userFirstName);
    }

    public SimpleStringProperty userSurnameProperty() {
        return new SimpleStringProperty(userSurname);
    }

    public SimpleStringProperty userCardProperty() {
        return new SimpleStringProperty(userCard);
    }

    public SimpleStringProperty userRoleProperty() {
        return new SimpleStringProperty(userRole);
    }

    public SimpleStringProperty siteGuidProperty() {
        return new SimpleStringProperty(siteGuid);
    }

    public SimpleStringProperty appPasswordProperty() {
        return new SimpleStringProperty(userAppPassword);
    }

    public Boolean isActive() {
        return active;
    }

    public Boolean isWaiter() {
        return waiter;
    }

    public BufferedImage getUserImage() {
        return userImage;
    }

    public static SerializerRead getSerializerRead() {
        return (DataRead dr) -> new UserInfo(
                dr.getString(1),
                dr.getString(2),
                dr.getString(3),
                dr.getString(4),
                dr.getString(5),
                dr.getString(6),
                dr.getString(7),
                dr.getBoolean(8),
                dr.getBoolean(9),
                ImageUtils.readImage(dr.getBytes(10)),
                dr.getString(11)
        );
    }

}
