
package com.ndagani.dao;

import com.ndagani.config.DBConnection;
import com.ndagani.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // Retrieve all products
    public List<Product> getAllProducts() {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products ORDER BY name";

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

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    // Search products by name or category
    public List<Product> searchProducts(String query) {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products " +
                "WHERE name LIKE ? OR category LIKE ? " +
                "ORDER BY name";

        String like = "%" + (query == null ? "" : query.trim()) + "%";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, like);
            ps.setString(2, like);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    products.add(new Product(
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getDouble("unit_price"),
                            rs.getInt("stock"),
                            rs.getInt("reorder_level")
                    ));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Database error while searching products.", e
            );
        }

        return products;
    }

    // Search for a product by ID
    public Product getProductById(int productId) {

        String sql = "SELECT * FROM products WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Product(
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getDouble("unit_price"),
                            rs.getInt("stock"),
                            rs.getInt("reorder_level")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Add a new product
    public boolean addProduct(Product product) {

        String sql = "INSERT INTO products " +
                "(name, category, unit_price, stock, reorder_level) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, product.getName());
            ps.setString(2, product.getCategory());
            ps.setDouble(3, product.getUnitPrice());
            ps.setInt(4, product.getStock());
            ps.setInt(5, product.getReorderLevel());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update an existing product
    public boolean updateProduct(Product product) {

        String sql = "UPDATE products SET name=?, category=?, " +
                "unit_price=?, stock=?, reorder_level=? " +
                "WHERE product_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, product.getName());
            ps.setString(2, product.getCategory());
            ps.setDouble(3, product.getUnitPrice());
            ps.setInt(4, product.getStock());
            ps.setInt(5, product.getReorderLevel());
            ps.setInt(6, product.getProductId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete a product
    public boolean deleteProduct(int productId) {

        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
