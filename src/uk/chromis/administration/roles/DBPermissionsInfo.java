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


package uk.chromis.administration.roles;

import org.apache.commons.lang.StringUtils;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.pos.forms.LocalResource;

public class DBPermissionsInfo {


    private static final long serialVersionUID = 1L;
    private String m_displayName;
    private String m_className;
    private String m_section;
    private String m_description;
    private String m_siteGuid;

    public DBPermissionsInfo(String className, String section, String displayName, String description, String siteGuid) {
        m_className = className;
        m_section = ((StringUtils.substring(section, 0, 2)).equals("##")) ? LocalResource.getString(StringUtils.right(section, section.length() - 2)) : section;
        m_displayName = ((StringUtils.substring(displayName, 0, 2)).equals("##")) ? LocalResource.getString(StringUtils.right(displayName, displayName.length() - 2)) : displayName;
        m_description = ((StringUtils.substring(description, 0, 2)).equals("##")) ? LocalResource.getString(StringUtils.right(description, description.length() - 2)) : description;
        m_siteGuid = siteGuid;
    }

    public String getClassName() {
        return m_className;
    }

    public void setClassName(String m_className) {
        this.m_className = m_className;
    }

    public String getSiteGUID() {
        return m_siteGuid;
    }

    public void setSiteGUID(String guid) {
        this.m_siteGuid = guid;
    }


    public String getSection() {
        return m_section;
    }

    public void setSection(String section) {
        this.m_section = section;
    }

    public String getDisplayName() {
        return m_displayName;
    }

    public void setDisplayName(String displayName) {
        this.m_displayName = displayName;
    }

    public String getDescription() {
        return m_description;
    }

    public void setDescription(String description) {
        this.m_description = description;
    }

    @Override
    public String toString() {
        return m_displayName;
    }

    public void getKeyed(){

    }

    public static SerializerRead getSerializerRead() {
        return (DataRead dr) -> new DBPermissionsInfo(
                dr.getString(1),
                dr.getString(2),
                dr.getString(3),
                dr.getString(4),
                dr.getString(5));
    }


}
