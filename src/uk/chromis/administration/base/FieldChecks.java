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

import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class FieldChecks extends BaseLocaleInfo {

    private Object fieldName;
    private String field = null;
    private String message;
    private String messageSize = null;
    private String numberType = null;
    private String testType = null;

    private Double testDoubleValue = 0.0;
    private Integer testIntegerValue = 0;
    private Integer minimumLength = 1;

    public FieldChecks(Object fieldName, String message, Integer minimumLength) {
        this.message = message;
        this.fieldName = fieldName;
        this.minimumLength = minimumLength;
    }

    public FieldChecks(Object fieldName, String message, Integer minimumLength, String messageSize) {
        this.message = message;
        this.fieldName = fieldName;
        this.minimumLength = minimumLength;
        this.messageSize = messageSize;
    }

    public FieldChecks(Object fieldName, String message) {
        this.message = message;
        this.fieldName = fieldName;
    }

    public FieldChecks(Object fieldName, String field, String message, String testType, Double testValue) {
        this.message = message;
        this.field = field;
        this.fieldName = fieldName;
        this.testType = testType;
        this.testDoubleValue = testValue;
        numberType = "Double";
    }

    public FieldChecks(Object fieldName, String field, String message, String testType, Integer testValue) {
        this.message = message;
         this.field = field;
        this.fieldName = fieldName;
        this.testType = testType;
        this.testIntegerValue = testValue;
        numberType = "Integer";
    }

    public String getNumberType() {
        return numberType;
    }

    public String getTestType() {
        return testType;
    }

    public Object getFieldName() {
        return fieldName;
    }

    public String getField() {
        return field;
    }

    public String getMessage() {
        return message;
    }

    public Boolean isEmpty() {
        if (((TextField) fieldName).textProperty().getValue() == null) {
            return true;
        }
        return ((TextField) fieldName).textProperty().getValue().trim().isEmpty() || ((TextField) fieldName).textProperty().getValue().trim().isBlank();
    }

    public Boolean isEmptyTextArea() {
        if (((TextArea) fieldName).textProperty().getValue() == null) {
            return true;
        }
        return ((TextArea) fieldName).textProperty().getValue().trim().isEmpty() || ((TextArea) fieldName).textProperty().getValue().trim().isBlank();
    }

    public Boolean checkFieldMinimumSize() {
        if (isEmpty()) {
            return false;
        }
        if ((((TextField) fieldName).textProperty().getValue().trim().length() > 0) && (((TextField) fieldName).textProperty().getValue().trim().length() < minimumLength)) {
            message = messageSize;
        }
        return (((TextField) fieldName).textProperty().getValue().trim().length() >= minimumLength);
    }

    public Boolean checkTextAreaFieldMinimumSize() {
        if (isEmptyTextArea()) {
            return false;
        }
        if ((((TextArea) fieldName).textProperty().getValue().trim().length() > 0) && (((TextArea) fieldName).textProperty().getValue().trim().length() < minimumLength)) {
            message = messageSize;
        }
        return (((TextArea) fieldName).getText().trim().length() >= minimumLength);
    }

    public Boolean evaluateFieldCheck() {
        if (numberType.equals("Double")) {
            Double testValue = Double.valueOf(((TextField) fieldName).textProperty().getValue());
            switch (testType) {
                case "<":
                    return testValue < testDoubleValue;
                case "<=":
                    return testValue <= testDoubleValue;
                case "==":
                    return testValue == testDoubleValue;
                case "!=":
                    return testValue != testDoubleValue;
                case ">=":
                    return testValue >= testDoubleValue;
                case ">":
                    return testValue > testDoubleValue;
            }
        } else {
            Integer testValue = Integer.valueOf(((TextField) fieldName).textProperty().getValue());
            switch (testType) {
                case "<":
                    return testValue < testIntegerValue;
                case "<=":
                    return testValue <= testIntegerValue;
                case "==":
                    return testValue == testIntegerValue;
                case "!=":
                    return testValue != testIntegerValue;
                case ">=":
                    return testValue >= testIntegerValue;
                case ">":
                    return testValue > testIntegerValue;
            }
        }
        return false;
    }
}
