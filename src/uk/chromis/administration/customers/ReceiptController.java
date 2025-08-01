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


package uk.chromis.administration.customers;

import javafx.fxml.Initializable;
import javafx.scene.control.TextArea;
import javafx.scene.layout.AnchorPane;
import java.net.URL;
import java.util.List;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.stage.Stage;
import uk.chromis.administration.tax.TaxDataLogic;
import uk.chromis.basic.BasicException;
import uk.chromis.format.Formats;
import uk.chromis.pos.payment.PaymentInfoTicket;
import uk.chromis.pos.ticket.ReceiptTaxesInfo;
import uk.chromis.pos.ticket.TicketInfo;
import uk.chromis.pos.ticket.TicketLineInfo;

public class ReceiptController implements Initializable {

    public AnchorPane apAnchor;
    public TextArea txtArea;
    private CustomerDataLogic customerDataLogic = new CustomerDataLogic();
    private TaxDataLogic taxDataLogic = new TaxDataLogic();
    private String ticketId;

    public void initialize(URL location, ResourceBundle resources) {
        try {
            show();
        } catch (BasicException ex) {
            Logger.getLogger(ReceiptController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void btnExit() {
        Stage stage = (Stage) apAnchor.getScene().getWindow();
        stage.close();
    }

    public void setReceipt(String id) {
        this.ticketId = id;
    }

    private void buildLine(String opening, Integer x1, String value, Integer x) {
        StringBuilder sb = new StringBuilder();
        sb.append("                                          ");
        sb.insert(0, opening);
        if (value != null) {
            sb.insert(x, value);
        }
        sb.append("\n");
        txtArea.appendText(sb.toString());
    }

    private void buildLine(String str1, Integer posX1, String str2, Integer posX2,
            String str3, Integer posX3, String str4, Integer posX4) {
        StringBuilder sb = new StringBuilder();
        sb.append("                                          ");
        sb.insert(posX1, str1);
        sb.insert(posX2, str2);
        sb.insert(posX3, str3);
        sb.insert(posX4, str4);
        sb.append("\n");
        txtArea.appendText(sb.toString());
    }

    private void buildLine(String str1, Integer posX1, String str2, Integer posX2,
            String str3, Integer posX3) {
        StringBuilder sb = new StringBuilder();
        sb.append("                                          ");
        sb.insert(posX1, str1);
        sb.insert(posX2, str2);
        sb.insert(posX3, str3);

        sb.append("\n");
        txtArea.appendText(sb.toString());
    }

    public void show() throws BasicException {
        txtArea.clear();

        TicketInfo ticket = null;
        try {
            ticket = customerDataLogic.loadTicket(ticketId);
        } catch (BasicException ex) {
            Logger.getLogger(ReceiptController.class.getName()).log(Level.SEVERE, null, ex);
        }

        String nett = null;
        ReceiptTaxesInfo ltr = new ReceiptTaxesInfo();
        List<ReceiptTaxesInfo> lines = null;
        lines = ltr.getReceiptTaxLines(taxDataLogic.getLineTaxRates(ticket.getId()));
        nett = ((ticket.isTaxInclusive()) ? ltr.printReceiptSubTotal(lines, ticket.getTicketTotal())
                : Formats.CURRENCY.formatValue(ticket.getSubTotalExcluding()));

        txtArea.appendText("\n");

        if (ticket.getTicketType().getId() == 0 || ticket.getTicketType().getId() == 2) {
            buildLine("Receipt:", 0, ticket.printId(), 15);
        }

        if (ticket.getTicketType().getId() == -1) {
            buildLine("Refund:", 0, ticket.printId(), 15);
            buildLine("Sales ticket:", 0, ticket.getLine(0).getProperty("salesticket"), 15);
        }

        buildLine("Date:", 0, ticket.printDate(), 15);
        buildLine("Terminal:", 0, ticket.getHostname(), 15);
        buildLine("Cashier:", 0, ticket.printUser(), 15);
        txtArea.appendText("\n");
        if (ticket.getTicketOwner() != null) {
            buildLine("Waiter:", 0, ticket.printTicketOwner(), 15);
        }
        if (!ticket.getTableDetails().isBlank()) {
            buildLine("Table:", 0, ticket.getTableDetails(), 15);
        }

        txtArea.appendText("\n");

        if (ticket.getCustomerType() != null && ticket.getCustomerType().equalsIgnoreCase("account")) {
            buildLine("Customer:", 0, ticket.getCustomerName(), 15);
            if (ticket.getCustomerDiscount() != 0.00) {
                buildLine("Discount:", 0, String.valueOf(ticket.getCustomerDiscount()), 15);
            }
            buildLine("Account:", 0, ticket.getCustomerAccount(), 15);
            buildLine("Current Debt:", 0, ticket.getCustomerDebt(), 15);
        }

        /*
	#if (${tickettext.place} != ${place})
		<line><text align="left" length="15">Table:</text><text>${place}</text></line>
	#end        
         */
        txtArea.appendText("\n");

        buildLine("Item", 0, "Price", 20, "Qty", 29, "Value", 37);
        buildLine("------------------------------------------", 0, null, null);
        ticket.getLines().forEach((TicketLineInfo t) -> {
            buildLine((t.printName().length() >= 17) ? t.printName().substring(0, 16) : t.printName(), 0,
                    t.printPrice(), 25 - t.printPrice().length(),
                    "x" + t.printMultiply(), 31 - t.printMultiply().length(),
                    t.printValueExcl(), 42 - t.printValueExcl().length());

            if (t.getProductAttSetId() != null) {
                buildLine(t.getProductAttSetInstDesc(), 0, null, null);
            }

            if (t.getProperty("cardnotes") != null) {
                buildLine(t.getProperty("cardnotes"), 0, null, null);
            }
            if (t.getProperty("cardbalance") != null) {
                buildLine("-> New Card Balance", 0, t.getProperty("cardbalance"), 42 - t.getProperty("cardbalance").length());
            }

        });
        buildLine("------------------------------------------", 0, null, null);
        buildLine("Items Count :", 0, String.format("%.0f", ticket.getArticlesCount()), 16);
        txtArea.appendText("\n");

        buildLine("Nett of Tax :", 0, nett, 42 - nett.length());
        buildLine("Taxes :", 0, null, null);

        for (int i = 0; i < lines.size(); i++) {
            ReceiptTaxesInfo taxReceipt = (ReceiptTaxesInfo) lines.get(i);
            buildLine(taxReceipt.getReceiptTaxName(), 2,
                    taxReceipt.printReceiptTaxNett(), 30 - taxReceipt.printReceiptTaxNett().length(),
                    taxReceipt.printReceiptTax(), 42 - taxReceipt.printReceiptTax().length());
        }
        txtArea.appendText("\n");
        buildLine("Total  :", 0, ticket.printTotal(), 42 - ticket.printTotal().length());
        txtArea.appendText("\n");

        for (int i = 0; i < ticket.getPayments().size(); i++) {
            PaymentInfoTicket payment = (PaymentInfoTicket) ticket.getPayments().get(i);

            switch (payment.getName()) {
                case "cash":
                    buildLine("Cash", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "cashrefund":
                    buildLine("Refund", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "magcard":
                    buildLine("Card Payment", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "magcardrefund":
                    buildLine("Card Refund", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "cheque":
                    buildLine("Cheque", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "chequerefund":
                    buildLine("Cheque Refund", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "paperin":
                    buildLine("Note", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "customin":
                    buildLine("Cash", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "paperout":
                    buildLine("Note Refund", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "customout":
                    buildLine("Custom Refund", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "free":
                    buildLine("Free", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "debt":
                    buildLine("On Account", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "bank":
                    buildLine("Bank", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "loyalty":
                    buildLine("Loyalty Vouchers", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
                case "giftcard":
                    buildLine("Giftcard Payment", 0, payment.printPaid(), 42 - payment.printPaid().length());
                    break;
            }
        }
        buildLine("------------------------------------------", 0, null, null);
        buildLine("Tendered:", 0, ticket.printTotalTendered(), 42 - ticket.printTotalTendered().length());
        buildLine("Change:", 0, ticket.printChange(), 42 - ticket.printChange().length());
        txtArea.appendText("\n");
        txtArea.appendText("\n");

        if (!ticket.getECardNumber().isBlank()) {
            //if (ticket.getCustomerType().equalsIgnoreCase("loyalty")) {
            buildLine("Loyalty Card:", 0, ticket.getECardNumber(), 42 - ticket.getECardNumber().length());
            buildLine("Previous points balance", 0, String.valueOf(ticket.getECardBalance()), 42 - String.valueOf(ticket.getECardBalance()).length());
            buildLine("Points earned this purchase", 0, String.valueOf(ticket.getEarnPoints()), 42 - String.valueOf(ticket.getEarnPoints()).length());

            if (ticket.getBurnPoints() != null && ticket.getBurnPoints() != 0) {
                buildLine("Points redeemed this purchase", 0, String.valueOf(ticket.getBurnPoints()), 42 - String.valueOf(ticket.getBurnPoints()).length());
            }
        }

        for (int i = 0; i < ticket.getPayments().size(); i++) {
            PaymentInfoTicket payment = (PaymentInfoTicket) ticket.getPayments().get(i);
            if (payment.getName().equalsIgnoreCase("giftcard")) {
                buildLine("Card Number", 0, payment.getECardNumber(), 42 - payment.getECardNumber().length());
                buildLine("New Card Balance", 0, payment.printECardBalance(), 42 - payment.printECardBalance().length());
            }
        }

    }

}
