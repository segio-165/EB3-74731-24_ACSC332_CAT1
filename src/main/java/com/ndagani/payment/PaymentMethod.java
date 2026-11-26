
package com.ndagani.payment;

public interface PaymentMethod {

    boolean validatePayment(double total);

    String getPaymentType();

    String getReferenceCode();
}
