
package com.ndagani.model;

import java.time.LocalDateTime;

public class Sale {

    private int saleId;
    private int userId;
    private LocalDateTime saleTime;
    private String paymentMethod;
    private String mpesaCode;
    private double total;

    public Sale(int saleId, int userId,
                LocalDateTime saleTime,
                String paymentMethod,
                String mpesaCode,
                double total) {

        this.saleId = saleId;
        this.userId = userId;
        this.saleTime = saleTime;
        this.paymentMethod = paymentMethod;
        this.mpesaCode = mpesaCode;
        this.total = total;
    }

    public int getSaleId() {
        return saleId;
    }

    public int getUserId() {
        return userId;
    }

    public LocalDateTime getSaleTime() {
        return saleTime;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getMpesaCode() {
        return mpesaCode;
    }

    public double getTotal() {
        return total;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setSaleTime(LocalDateTime saleTime) {
        this.saleTime = saleTime;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setMpesaCode(String mpesaCode) {
        this.mpesaCode = mpesaCode;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}

