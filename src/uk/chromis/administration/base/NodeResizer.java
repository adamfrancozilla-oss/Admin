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


package uk.chromis.administration.base;

import javafx.event.EventHandler;
import javafx.scene.Cursor;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;

public class NodeResizer {

    private static final int RESIZE_MARGIN = 6;
    private final Region region;
    private static int minHeightDefault = 25;
    private static int minWidthDefault = 25;
    private State state = State.DEFAULT;
    private final Delta dragDelta = new Delta();

    public static enum State {
        DEFAULT,
        MOVE,
        RESIZE_HORIZONTAL,
        RESIZE_VERTICAL,
        RESIZE_ALL
    }

    private NodeResizer(Region aRegion) {
        region = aRegion;
    }

    public static void makeResizable(Region region, int minWidth, int minHeight) {
        minWidthDefault = minWidth;
        minHeightDefault = minHeight;
        makeResizable(region);
    }

    public static void makeResizable(Region region) {
        final NodeResizer resizer = new NodeResizer(region);

        region.setOnMousePressed(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                resizer.mousePressed(event);
            }
        });
        region.setOnMouseDragged(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                resizer.mouseDragged(event);
            }
        });
        region.setOnMouseMoved(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                resizer.mouseOver(event);
            }
        });
        region.setOnMouseReleased(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                resizer.mouseReleased(event);
            }
        });
    }

    protected void mouseReleased(MouseEvent event) {
        region.setStyle("-fx-border-color:black; -fx-border-width:2; -fx-background-color: #a5a5a5; -fx-font-size:15;-fx-font-weight:bold; -fx-padding: 0px; ");
        region.setCursor(Cursor.DEFAULT);
        state = State.DEFAULT;
    }

    protected void mouseOver(MouseEvent event) {
        region.setCursor(Cursor.HAND);
        if (event.getX() > (region.getWidth() - RESIZE_MARGIN) && (event.getY() > (region.getHeight() - RESIZE_MARGIN))) {
            region.setCursor(Cursor.NW_RESIZE);
        } else if (event.getX() > (region.getWidth() - RESIZE_MARGIN)) {
            region.setCursor(Cursor.E_RESIZE);
        } else if (event.getY() > (region.getHeight() - RESIZE_MARGIN)) {
            region.setCursor(Cursor.S_RESIZE);
        }
    }

    protected void mouseDragged(MouseEvent event) {
        if (state == State.MOVE) {
            region.setLayoutX(event.getSceneX() + dragDelta.x);
            region.setLayoutY(event.getSceneY() + dragDelta.y);
            return;
        } else if (state == State.RESIZE_ALL) {
            region.setPrefSize((event.getX() > minWidthDefault) ? event.getX() : minWidthDefault,
                    (event.getY() > minHeightDefault) ? event.getY() : minHeightDefault);
        } else if (state == State.RESIZE_HORIZONTAL) {
            region.setPrefWidth((event.getX() > minWidthDefault) ? event.getX() : minWidthDefault);
        } else if (state == State.RESIZE_VERTICAL) {
            region.setPrefHeight((event.getY() > minHeightDefault) ? event.getY() : minHeightDefault);
        }
    }

    protected void mousePressed(MouseEvent event) {
        region.setStyle("-fx-border-color:black; -fx-border-width:2; -fx-background-color: #eceda6; -fx-font-size:15;-fx-font-weight:bold;  -fx-padding: 0px;");
        if (event.getX() > (region.getWidth() - RESIZE_MARGIN) && (event.getY() > (region.getHeight() - RESIZE_MARGIN))) {
            state = State.RESIZE_ALL;
        } else if (event.getX() > (region.getWidth() - RESIZE_MARGIN)) {
            state = State.RESIZE_HORIZONTAL;
        } else if (event.getY() > (region.getHeight() - RESIZE_MARGIN)) {
            state = State.RESIZE_VERTICAL;
        } else {
            state = State.MOVE;
        }

        dragDelta.x = region.getLayoutX() - event.getSceneX();
        dragDelta.y = region.getLayoutY() - event.getSceneY();
    }

    private static class Delta {
        double x, y;
    }

}
