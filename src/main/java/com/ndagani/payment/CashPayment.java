
package com.ndagani.payment;

public class CashPayment implements PaymentMethod {

    private final double amountTendered;

    public CashPayment(double amountTendered) {
        this.amountTendered = amountTendered;
    }

    @Override
    public boolean validatePayment(double total) {

        return total > 0 && amountTendered >= total;
    }

    @Override
    public String getPaymentType() {
        return "CASH";
    }

    @Override
    public String getReferenceCode() {
        return null;
    }

    public double calculateChange(double total) {

        if (!validatePayment(total)) {
            throw new IllegalArgumentException(
                    "Insufficient cash payment."
            );
        }

        return amountTendered - total;
    }

    public double getAmountTendered() {
        return amountTendered;
    }
}
