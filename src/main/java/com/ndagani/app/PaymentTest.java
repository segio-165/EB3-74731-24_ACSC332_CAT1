
package com.ndagani.app;

import com.ndagani.payment.CashPayment;
import com.ndagani.payment.MpesaPayment;
import com.ndagani.payment.Payment;
import com.ndagani.payment.Receipt;

public class PaymentTest {

    public static void main(String[] args) {

        double total = 9000.00;

        Payment cash = new CashPayment(10000);
        Receipt cashReceipt = cash.process(total);

        System.out.println("CASH PAYMENT TEST");
        System.out.println(cashReceipt.getReceiptText());

        Payment mpesa = new MpesaPayment("QWE1234567");
        Receipt mpesaReceipt = mpesa.process(total);

        System.out.println("\nMPESA PAYMENT TEST");
        System.out.println(mpesaReceipt.getReceiptText());

        try {
            new MpesaPayment("QWE123456").process(total);
            System.out.println("ERROR: invalid M-Pesa code accepted.");
        } catch (IllegalArgumentException e) {
            System.out.println(
                    "\nINVALID MPESA CODE REJECTED: " + e.getMessage()
            );
        }
    }
}

