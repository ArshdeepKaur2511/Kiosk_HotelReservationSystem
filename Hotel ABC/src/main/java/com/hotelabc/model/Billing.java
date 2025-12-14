// File: src/main/java/com/hotelabc/model/Billing.java
package com.hotelabc.model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class Billing {
    private int billID;
    private int reservationID;
    private BigDecimal amount;
    private BigDecimal tax;
    private BigDecimal totalAmount;
    private BigDecimal discount;

    // Constructor
    public Billing(int billID, int reservationID, BigDecimal amount, BigDecimal tax, BigDecimal totalAmount, BigDecimal discount) {
        this.billID = billID;
        this.reservationID = reservationID;
        this.amount = amount;
        this.tax = tax;
        this.totalAmount = totalAmount;
        this.discount = discount;
    }

    // Getters
    public int getBillID() {
        return billID;
    }

    public int getReservationID() {
        return reservationID;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    // Setters
    public void setBillID(int billID) {
        this.billID = billID;
    }

    public void setReservationID(int reservationID) {
        this.reservationID = reservationID;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    // Methods as per proposal
    public Map<String, String> generateBill() {
        // This would calculate initial amount, tax, and total before discount
        // Placeholder values for now
        this.amount = new BigDecimal("100.00"); // Example base amount
        this.tax = new BigDecimal("13.00");    // Example tax
        calculateTotal(); // Calculate total with current amount and tax
        System.out.println("Generating bill for reservation ID: " + reservationID);

        Map<String, String> billDetails = new HashMap<>();
        billDetails.put("ReservationID", String.valueOf(reservationID));
        billDetails.put("Amount", amount.toPlainString());
        billDetails.put("Tax", tax.toPlainString());
        billDetails.put("Discount", discount.toPlainString());
        billDetails.put("TotalAmount", totalAmount.toPlainString());
        return billDetails;
    }

    public boolean applyDiscount(BigDecimal discountPercentage) {
        if (discountPercentage.compareTo(BigDecimal.ZERO) < 0 || discountPercentage.compareTo(new BigDecimal("100")) > 0) {
            System.out.println("Invalid discount percentage. Must be between 0 and 100.");
            return false;
        }
        // Calculate discount amount based on initial amount (or subtotal before tax, depending on business rules)
        BigDecimal discountAmount = this.amount.multiply(discountPercentage.divide(new BigDecimal("100")));
        this.discount = discountAmount;
        calculateTotal(); // Recalculate total after applying discount
        System.out.println("Applied " + discountPercentage.toPlainString() + "% discount: " + discountAmount.toPlainString());
        return true;
    }

    public BigDecimal calculateTotal() {
        // Total = (Amount + Tax) - Discount
        this.totalAmount = (this.amount.add(this.tax)).subtract(this.discount);
        return this.totalAmount;
    }

    public void printBill() {
        System.out.println("\n--- Bill Details ---");
        System.out.println("Reservation ID: " + reservationID);
        System.out.println("Base Amount: $" + amount.toPlainString());
        System.out.println("Tax:         $" + tax.toPlainString());
        System.out.println("Discount:    $" + discount.toPlainString());
        System.out.println("--------------------");
        System.out.println("Total Due:   $" + totalAmount.toPlainString());
        System.out.println("--------------------\n");
    }

    @Override
    public String toString() {
        return "Billing [ID=" + billID + ", ResID=" + reservationID + ", Total=$" + totalAmount.toPlainString() + "]";
    }
}