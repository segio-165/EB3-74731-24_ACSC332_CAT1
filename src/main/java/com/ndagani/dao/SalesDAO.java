
package com.ndagani.dao;

import com.ndagani.config.DBConnection;
import com.ndagani.model.Product;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class SalesDAO {

    /**
     * Retrieves all completed sales joined with the cashier's username,
     * ordered from most recent to oldest.
     *
     * @return a list of rows, each containing sale ID, username, sale time,
     *         payment method, M-Pesa code and total
     * @throws Exception if a database error occurs
     */
    public List<Object[]> getSalesRecords() throws Exception {

        List<Object[]> records = new ArrayList<>();

        String sql = """
                SELECT s.sale_id,
                       u.username,
                       s.sale_time,
                       s.payment_method,
                       s.mpesa_code,
                       s.total
                FROM sales s
                INNER JOIN users u ON s.user_id = u.user_id
                ORDER BY s.sale_time DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Object[] row = {
                        rs.getInt("sale_id"),
                        rs.getString("username"),
                        rs.getTimestamp("sale_time"),
                        rs.getString("payment_method"),
                        rs.getString("mpesa_code"),
                        rs.getBigDecimal("total")
                };

                records.add(row);
            }
        }

        return records;
    }

    /**
     * Retrieves the total number of sales and the combined revenue across
     * all recorded sales.
     *
     * @return an array where index 0 is the sale count and index 1 is the
     *         total revenue as a {@link BigDecimal}
     * @throws Exception if a database error occurs
     */
    public Object[] getSalesSummary() throws Exception {

        String sql = """
                SELECT COUNT(*) AS sale_count,
                       COALESCE(SUM(total), 0) AS total_revenue
                FROM sales
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return new Object[]{
                        rs.getInt("sale_count"),
                        rs.getBigDecimal("total_revenue")
                };
            }
        }

        return new Object[]{0, BigDecimal.ZERO};
    }

    /**
     * Retrieves products whose current stock has reached or fallen below
     * their reorder level, ordered by lowest stock first.
     *
     * @return a list of products that need restocking
     * @throws Exception if a database error occurs
     */
    public List<Product> getLowStockProducts() throws Exception {

        List<Product> products = new ArrayList<>();

        String sql = """
                SELECT product_id,
                       name,
                       category,
                       unit_price,
                       stock,
                       reorder_level
                FROM products
                WHERE stock <= reorder_level
                ORDER BY stock ASC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Product product = new Product(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("unit_price"),
                        rs.getInt("stock"),
                        rs.getInt("reorder_level")
                );

                products.add(product);
            }
        }

        return products;
    }
}

