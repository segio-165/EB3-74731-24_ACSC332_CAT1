
package com.ndagani.payment;

import java.time.LocalDateTime;
import java.util.Locale;

public class MpesaPayment extends Payment {

    private static final String CODE_PATTERN = "[A-Z0-9]{10}";

    private final String transactionCode;

    public MpesaPayment(String transactionCode) {
        this.transactionCode = transactionCode == null
                ? ""
                : transactionCode.trim().toUpperCase(Locale.ROOT);
    }

    @Override
    public Receipt process(double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero."
            );
        }

        if (!transactionCode.matches(CODE_PATTERN)) {
            throw new IllegalArgumentException(
                    "Invalid M-Pesa transaction code."
            );
        }

        return new Receipt(
                "MPESA",
                amount,
                null,
                transactionCode,
                LocalDateTime.now()
        );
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
