
package com.ndagani.app;

import com.ndagani.payment.CashPayment;
import com.ndagani.payment.MpesaPayment;

public class PaymentTest {

    public static void main(String[] args) {

        double total = 9000.00;

        // Test cash payment
        CashPayment cash = new CashPayment(10000);

        System.out.println("CASH PAYMENT TEST");

        System.out.println(
                "Valid: " + cash.validatePayment(total)
        );

        System.out.println(
                "Change: KSh " + cash.calculateChange(total)
        );

        // Test M-Pesa payment
        MpesaPayment mpesa =
                new MpesaPayment("QWE1234567");

        System.out.println("\nMPESA PAYMENT TEST");

        System.out.println(
                "Valid code format: " +
                        mpesa.validatePayment(total)
        );

        System.out.println(
                "Payment method: " + mpesa.getPaymentType()
        );

        System.out.println(
                "Transaction code: " +
                        mpesa.getTransactionCode()
        );
    }
}

