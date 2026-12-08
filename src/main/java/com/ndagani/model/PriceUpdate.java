package com.ndagani.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * An immutable, serializable record of a product price update sent between
 * the shop and Head Office over RMI.
 */
public final class PriceUpdate implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int productId;
    private final String productName;
    private final double newPrice;
    private final LocalDate effectiveDate;

    /**
     * Creates a new price update record.
     *
     * @param productId     the ID of the product being repriced; must be positive
     * @param productName   the name of the product; must not be null or blank
     * @param newPrice      the new unit price; must not be negative
     * @param effectiveDate the date the new price takes effect; must not be null
     * @throws IllegalArgumentException if any argument is invalid
     */
    public PriceUpdate(
            int productId,
            String productName,
            double newPrice,
            LocalDate effectiveDate
    ) {
        if (productId <= 0) {
            throw new IllegalArgumentException("Product ID must be positive.");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (newPrice < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        this.productId = productId;
        this.productName = productName.trim();
        this.newPrice = newPrice;
        this.effectiveDate = Objects.requireNonNull(
                effectiveDate, "Effective date is required."
        );
    }

    /**
     * @return the ID of the product being repriced
     */
    public int getProductId() {
        return productId;
    }

    /**
     * @return the name of the product being repriced
     */
    public String getProductName() {
        return productName;
    }

    /**
     * @return the new unit price
     */
    public double getNewPrice() {
        return newPrice;
    }

    /**
     * @return the date the new price takes effect
     */
    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    @Override
    public String toString() {
        return "PriceUpdate{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", newPrice=" + newPrice +
                ", effectiveDate=" + effectiveDate +
                '}';
    }
}
