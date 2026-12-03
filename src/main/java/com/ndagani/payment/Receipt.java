package com.ndagani.payment;

import java.time.LocalDateTime;
import java.util.Objects;

public final class Receipt {

    private final String paymentType;
    private final double amount;
    private final Double changeDue;
    private final String referenceCode;
    private final LocalDateTime processedAt;

    public Receipt(
            String paymentType,
            double amount,
            Double changeDue,
            String referenceCode,
            LocalDateTime processedAt
    ) {
        this.paymentType = Objects.requireNonNull(
                paymentType,
                "paymentType"
        );
        this.amount = amount;
        this.changeDue = changeDue;
        this.referenceCode = referenceCode;
        this.processedAt = Objects.requireNonNull(
                processedAt,
                "processedAt"
        );
    }

    public String getPaymentType() {
        return paymentType;
    }

    public double getAmount() {
        return amount;
    }

    public Double getChangeDue() {
        return changeDue;
    }

    public boolean hasChangeDue() {
        return changeDue != null;
    }

    public String getReferenceCode() {
        return referenceCode;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public String getReceiptText() {

        StringBuilder receipt = new StringBuilder();

        receipt.append("PAYMENT RECEIPT\n");
        receipt.append("--------------------------\n");
        receipt.append("Payment: ")
                .append(paymentType)
                .append("\n");
        receipt.append("Amount: KSh ")
                .append(String.format("%.2f", amount))
                .append("\n");

        if (changeDue != null) {
            receipt.append("Change Due: KSh ")
                    .append(String.format("%.2f", changeDue))
                    .append("\n");
        }

        if (referenceCode != null) {
            receipt.append("Transaction Code: ")
                    .append(referenceCode)
                    .append("\n");
        }

        receipt.append("Processed: ")
                .append(processedAt)
                .append("\n");
        receipt.append("--------------------------");

        return receipt.toString();
    }

    @Override
    public String toString() {
        return getReceiptText();
    }
}
