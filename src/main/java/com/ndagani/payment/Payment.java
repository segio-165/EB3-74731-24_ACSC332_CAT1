package com.ndagani.payment;

public abstract class Payment {

    public abstract Receipt process(double amount);

    public abstract String getPaymentType();

    public abstract String getReferenceCode();
}
