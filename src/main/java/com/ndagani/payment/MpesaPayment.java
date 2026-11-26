
package com.ndagani.payment;

public class MpesaPayment implements PaymentMethod {

    private final String transactionCode;

    public MpesaPayment(String transactionCode) {
        this.transactionCode = transactionCode == null
                ? ""
                : transactionCode.trim().toUpperCase();
    }

    @Override
    public boolean validatePayment(double total) {

        return total > 0
                && transactionCode.matches("[A-Z0-9]{1,10}");
    }

    @Override
    public String getPaymentType() {
        return "MPESA";
    }

    @Override
    public String getReferenceCode() {
        return transactionCode;
    }

    public String getTransactionCode() {
        return transactionCode;
    }
}
