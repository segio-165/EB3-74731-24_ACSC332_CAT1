
package com.ndagani.payment;

import java.time.LocalDateTime;

public class CashPayment extends Payment {

    private final double amountTendered;

    public CashPayment(double amountTendered) {
        this.amountTendered = amountTendered;
    }

    @Override
    public Receipt process(double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero."
            );
        }

        if (amountTendered < amount) {
            throw new IllegalArgumentException(
                    "Insufficient cash payment."
            );
        }

        double change = Math.round(
                (amountTendered - amount) * 100.0
        ) / 100.0;

        return new Receipt(
                "CASH",
                amount,
                change,
                null,
                LocalDateTime.now()
        );
    }

    @Override
    public String getPaymentType() {
        return "CASH";
    }

    @Override
    public String getReferenceCode() {
        return null;
    }

    public double getAmountTendered() {
        return amountTendered;
    }
}
