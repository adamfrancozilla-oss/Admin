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

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.ToolBar;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.text.Font;
import uk.chromis.administration.base.BasePanelController;
import uk.chromis.administration.main.Start;
import uk.chromis.globals.IconFactory;
import uk.chromis.pos.forms.LocalResource;

public class ButtonPanel extends ToolBar {

    public Button btnUp;
    public Button btnDown;
    public Button btnRefresh;
    public Button btnAddNew;
    public Button btnSearch;
    public Button btnDelete;
    public Button btnSave;
    public Button btnTop;
    public Button btnBottom;
    public Button btnResetSearch;
    public Button btnResetFields;

    public Button btnCancel;
    private final Font tooltipFont;
    public ImageView dirtySave = IconFactory.getIconImage("dirtysave.png");
    public ImageView save = IconFactory.getIconImage("save.png");

    public ButtonPanel() {
        btnUp = new Button("", IconFactory.getIconImage("up.png"));
        btnDown = new Button("", IconFactory.getIconImage("down.png"));
        btnRefresh = new Button("", IconFactory.getIconImage("refresh.png"));
        btnAddNew = new Button("", IconFactory.getIconImage("add.png"));
        btnSearch = new Button("", IconFactory.getIconImage("search.png"));
        btnDelete = new Button("", IconFactory.getIconImage("delete.png"));
        btnSave = new Button("", IconFactory.getIconImage("save.png"));
        btnTop = new Button("", IconFactory.getIconImage("upload.png"));
        btnBottom = new Button("", IconFactory.getIconImage("download.png"));
        btnResetSearch = new Button("", IconFactory.getIconImage("sync.png"));
        btnResetFields = new Button("", IconFactory.getIconImage("resetfields.png"));
        btnCancel = new Button("", IconFactory.getIconImage("editcancel.png"));

        btnUp.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnDown.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnRefresh.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnAddNew.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnSearch.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnDelete.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnSave.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnTop.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnBottom.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnResetSearch.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnResetFields.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnCancel.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");

        btnUp.setTooltip(new Tooltip(LocalResource.getString("tooltip.btnUp")));
        Tooltip tt = btnUp.getTooltip();
        tooltipFont = new Font(tt.getFont().getName(), 14);
        btnUp.getTooltip().setFont(tooltipFont);
        btnDown.setTooltip(new Tooltip(LocalResource.getString("tooltip.btnDown")));
        btnDown.getTooltip().setFont(tooltipFont);
        btnRefresh.setTooltip(new Tooltip(LocalResource.getString("tooltip.btnRefresh")));
        btnRefresh.getTooltip().setFont(tooltipFont);
        btnAddNew.setTooltip(new Tooltip(LocalResource.getString("tooltip.btnAddNew")));
        btnAddNew.getTooltip().setFont(tooltipFont);
        btnSearch.setTooltip(new Tooltip(LocalResource.getString("tooltip.btnSearch")));
        btnSearch.getTooltip().setFont(tooltipFont);
        btnDelete.setTooltip(new Tooltip(LocalResource.getString("tooltip.btnDelete")));
        btnDelete.getTooltip().setFont(tooltipFont);
        btnSave.setTooltip(new Tooltip(LocalResource.getString("tooltip.btnSave")));
        btnSave.getTooltip().setFont(tooltipFont);
        btnTop.setTooltip(new Tooltip(LocalResource.getString("tooltip.gotoTop")));
        btnTop.getTooltip().setFont(tooltipFont);
        btnBottom.setTooltip(new Tooltip(LocalResource.getString("tooltip.gotoBottom")));
        btnBottom.getTooltip().setFont(tooltipFont);
        btnResetSearch.setTooltip(new Tooltip(LocalResource.getString("tooltip.resetRecords")));
        btnResetSearch.getTooltip().setFont(tooltipFont);
        btnResetFields.setTooltip(new Tooltip(LocalResource.getString("tooltip.resetRecords")));
        btnResetFields.getTooltip().setFont(tooltipFont);
        btnCancel.setTooltip(new Tooltip(LocalResource.getString("tooltip.cancelRecord")));
        btnCancel.getTooltip().setFont(tooltipFont);

        btnSave.setPadding(Insets.EMPTY);

        setOrientation(Orientation.HORIZONTAL);
        setPrefHeight(40.0);
        this.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());

        setLayoutY(0.0);
        getItems().addAll(btnSave, btnCancel, btnTop, btnUp, btnDown, btnBottom, btnAddNew, btnSearch, btnResetSearch, btnDelete);

    }

    public void addNewButton(Button newButton) {
        newButton.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        getItems().addAll(newButton);
    }

    public void addNewButton(Button newButton, String toolTip) {
        newButton.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        getItems().addAll(newButton);
        Tooltip tt = new Tooltip(LocalResource.getString(toolTip));
        tt.setFont(tooltipFont);
        newButton.setTooltip(tt);
    }

    public void addNewButton(Button newButton, String toolTip, String image) {
        newButton.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        getItems().addAll(newButton);
        Tooltip tt = new Tooltip(LocalResource.getString(toolTip));
        tt.setFont(tooltipFont);
        newButton.setTooltip(tt);
        if (image != null) {
            tt.setGraphic(new ImageView(getClass().getResource(image).toString()));
        }
    }

    public void changeTooltp(Button btn, String toolTip) {
        Tooltip tt = new Tooltip(LocalResource.getString(toolTip));
        tt.setFont(tooltipFont);
        btn.setTooltip(tt);
    }

    public void changeTooltp(Button btn, String toolTip, String image) {
        Tooltip tt = new Tooltip(LocalResource.getString(toolTip));
        tt.setFont(tooltipFont);
        btn.setTooltip(tt);
        if (image != null) {
            tt.setGraphic(new ImageView(getClass().getResource(image).toString()));
        }
    }

    public void addTooltipGraphic(Button btn, String image) {
        Tooltip tt = btn.getTooltip();
        tt.setFont(tooltipFont);
        if (image != null) {
            if (tt == null) {
                btn.setTooltip(tt);
            }
            tt.setGraphic(new ImageView(getClass().getResource(image).toString()));
        }
    }

    public void removeButton(Button removeButton) {
        getItems().remove(removeButton);
    }

    public void removeAllButtons() {
        getItems().clear();
    }

    public void setDirty(Boolean value) {
        if (value) {
            btnSave.setDisable(false);
            btnCancel.setDisable(false);
        } else {
            btnSave.setDisable(true);
            btnCancel.setDisable(true);
        }
    }

    public void setButtonGraphic(Button btn, ImageView image) {
        btn.setGraphic(image);
    }

    public void addButtonListener(TableView table, BasePanelController base) {
        btnDown.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                base.nextRow();
            }
        });

        btnUp.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                base.previousRow();
            }
        });

        btnTop.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                base.topRow();
            }
        });

        btnBottom.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                base.bottomRow();
            }
        });

        btnRefresh.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                base.refreshRecords();
            }
        });

        btnSearch.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                base.searchRecords();
            }
        });

        btnSave.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                base.saveRecord();
            }
        });

        btnCancel.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                base.cancelEdit();
            }
        });

        btnAddNew.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                base.newRecord();

            }
        });

        btnDelete.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (table.getSelectionModel().getSelectedIndex() != -1 || table.getId().equals("tableAttributeValues")) {
                    base.deleteRecord();
                }
            }
        });

        btnResetSearch.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                base.clearSearchResults();
            }
        });

    }

    public void setDisableStatus(Button btn, Boolean value) {
        btn.setDisable(value);
    }

    public void disableBtn(Button btn) {
        btn.setDisable(true);
    }

    public void enableBtn(Button btn) {
        btn.setDisable(false);
    }

    public Boolean isButtonDisabled(Button btn) {
        return btn.isDisabled();
    }

    public void disableForNewRecord(TableView tableView) {
        btnDelete.setDisable(true);
        btnAddNew.setDisable(true);
        btnSearch.setDisable(true);
        btnUp.setDisable(true);
        btnDown.setDisable(true);
        btnTop.setDisable(true);
        btnBottom.setDisable(true);
        btnResetSearch.setDisable(true);
        btnResetFields.setDisable(true);
        if (tableView != null) {
            tableView.setDisable(true);
        }
    }

    public void enableAfterNewRecord(TableView tableView) {
        btnDelete.setDisable(false);
        btnAddNew.setDisable(false);
        btnSearch.setDisable(false);
        btnUp.setDisable(false);
        btnDown.setDisable(false);
        btnTop.setDisable(false);
        btnBottom.setDisable(false);
        btnResetSearch.setDisable(false);
        btnResetFields.setDisable(false);
        if (tableView != null) {
            tableView.setDisable(false);
        }
    }

    public void enableAll() {
        btnUp.setDisable(false);
        btnDown.setDisable(false);
        btnAddNew.setDisable(false);
        btnSearch.setDisable(false);
        btnDelete.setDisable(false);
        btnSave.setDisable(false);
        btnTop.setDisable(false);
        btnBottom.setDisable(false);
        btnResetSearch.setDisable(false);
        btnResetFields.setDisable(false);
        btnCancel.setDisable(false);
    }

    public void disableAll() {
        btnUp.setDisable(true);
        btnDown.setDisable(true);
        btnAddNew.setDisable(true);
        btnSearch.setDisable(true);
        btnDelete.setDisable(true);
        btnSave.setDisable(true);
        btnTop.setDisable(true);
        btnBottom.setDisable(true);
        btnResetSearch.setDisable(true);
        btnResetFields.setDisable(true);
        btnCancel.setDisable(true);
    }

    public void enableEdit(Boolean value) {
        btnUp.setDisable(value);
        btnDown.setDisable(value);
        btnAddNew.setDisable(value);
        btnSearch.setDisable(value);
        btnDelete.setDisable(value);
        btnTop.setDisable(value);
        btnBottom.setDisable(value);
        btnResetSearch.setDisable(value);
        btnResetFields.setDisable(value);
    }
}
