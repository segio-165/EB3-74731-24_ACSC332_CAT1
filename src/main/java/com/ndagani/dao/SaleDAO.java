
package com.ndagani.dao;

import com.ndagani.config.DBConnection;
import com.ndagani.model.Sale;
import com.ndagani.model.SaleItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class SaleDAO {

    /**
     * Saves a complete sale and its items inside a single database transaction.
     * Inserts the sale record, verifies stock for every item, reduces product
     * quantities and writes the sale items. If any step fails the whole
     * transaction is rolled back so no partial data is left behind.
     *
     * @param sale the sale information (user, payment method, M-Pesa code); its
     *             sale ID and total are populated on success
     * @param items the products and quantities included in the sale
     * @return {@code true} if the sale was committed successfully, {@code false} otherwise
     * @throws RuntimeException if a database error occurs
     */
    public boolean saveSale(Sale sale, List<SaleItem> items) {

        if (sale == null || items == null || items.isEmpty()) {
            System.out.println("Sale or sale items cannot be empty.");
            return false;
        }

        String insertSale = """
                INSERT INTO sales
                (user_id, sale_time, payment_method, mpesa_code, total)
                VALUES (?, ?, ?, ?, ?)
                """;

        String checkStock = """
                SELECT stock FROM products
                WHERE product_id = ? FOR UPDATE
                """;

        String updateStock = """
                UPDATE products
                SET stock = stock - ?
                WHERE product_id = ? AND stock >= ?
                """;

        String insertItem = """
                INSERT INTO sale_items
                (sale_id, product_id, quantity, line_total)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                double calculatedTotal = 0;

                // Calculate the total from the sale items
                for (SaleItem item : items) {

                    if (item.getQuantity() <= 0 ||
                            item.getLineTotal() < 0) {
                        throw new IllegalStateException("Invalid sale item.");
                    }

                    calculatedTotal += item.getLineTotal();
                }

                // Insert the main sale record
                int generatedSaleId;

                try (PreparedStatement ps = con.prepareStatement(
                        insertSale, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, sale.getUserId());

                    LocalDateTime saleTime = sale.getSaleTime();

                    if (saleTime == null) {
                        saleTime = LocalDateTime.now();
                    }

                    ps.setTimestamp(2, Timestamp.valueOf(saleTime));
                    ps.setString(3, sale.getPaymentMethod());
                    ps.setString(4, sale.getMpesaCode());
                    ps.setDouble(5, calculatedTotal);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new IllegalStateException(
                                    "Could not generate sale ID.");
                        }

                        generatedSaleId = keys.getInt(1);
                    }
                }

                // Check stock and reduce quantities
                for (SaleItem item : items) {

                    int availableStock;

                    try (PreparedStatement ps =
                                 con.prepareStatement(checkStock)) {

                        ps.setInt(1, item.getProductId());

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new IllegalStateException(
                                        "Product not found: "
                                                + item.getProductId());
                            }

                            availableStock = rs.getInt("stock");
                        }
                    }

                    if (availableStock < item.getQuantity()) {
                        throw new IllegalStateException(
                                "Insufficient stock for product ID: "
                                        + item.getProductId());
                    }

                    try (PreparedStatement ps =
                                 con.prepareStatement(updateStock)) {

                        ps.setInt(1, item.getQuantity());
                        ps.setInt(2, item.getProductId());
                        ps.setInt(3, item.getQuantity());

                        if (ps.executeUpdate() != 1) {
                            throw new IllegalStateException(
                                    "Stock update failed.");
                        }
                    }

                    // Insert the sale item
                    try (PreparedStatement ps =
                                 con.prepareStatement(insertItem)) {

                        ps.setInt(1, generatedSaleId);
                        ps.setInt(2, item.getProductId());
                        ps.setInt(3, item.getQuantity());
                        ps.setDouble(4, item.getLineTotal());

                        ps.executeUpdate();
                    }
                }

                // Commit all database changes
                con.commit();

                sale.setSaleId(generatedSaleId);
                sale.setTotal(calculatedTotal);

                System.out.println("SALE SAVED SUCCESSFULLY!");
                System.out.println("Sale ID: " + generatedSaleId);
                System.out.println("Total: KSh " + calculatedTotal);

                return true;

            } catch (SQLException e) {

                rollbackQuietly(con);
                throw new RuntimeException(
                        "Database error while saving sale.", e
                );

            } catch (Exception e) {

                // Reverse all changes if anything fails
                rollbackQuietly(con);

                System.out.println("SALE FAILED. TRANSACTION ROLLED BACK.");
                e.printStackTrace();

                return false;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Database error while saving sale.", e
            );
        }
    }

    private static void rollbackQuietly(Connection con) {
        try {
            con.rollback();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
