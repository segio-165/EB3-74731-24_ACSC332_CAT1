
package com.ndagani.app;

import com.ndagani.dao.ProductDAO;
import com.ndagani.dao.SalesDAO;
import com.ndagani.model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class BackOfficeFrame extends JFrame {

    // Database access objects
    private final ProductDAO productDAO;
    private final SalesDAO salesDAO;

    // Tables
    private JTable productTable;
    private JTable salesTable;
    private JTable lowStockTable;
    private JLabel salesSummaryLabel;

    // Table models
    private DefaultTableModel tableModel;
    private DefaultTableModel salesTableModel;
    private DefaultTableModel lowStockTableModel;

    // Status display
    private JLabel statusLabel;

    // Constructor
    public BackOfficeFrame() {

        productDAO = new ProductDAO();
        salesDAO = new SalesDAO();

        setTitle("Ndagani Agrovet - Back Office Management");
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Heading
        JLabel heading = new JLabel(
                "NDAGANI AGROVET - BACK OFFICE MANAGEMENT",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setBorder(
                BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );

        add(heading, BorderLayout.NORTH);

        // Create tabs
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Product Management", createProductPanel());
        tabs.addTab("Sales History", createSalesPanel());
        tabs.addTab("Low Stock Alerts", createLowStockPanel());

        add(tabs, BorderLayout.CENTER);

        // Status label
        statusLabel = new JLabel("Ready");

        statusLabel.setBorder(
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        );

        add(statusLabel, BorderLayout.SOUTH);

        // Load database records
        loadProducts();
        loadSalesRecords();
        loadLowStockProducts();
    }

    // ==========================================
    // PRODUCT MANAGEMENT PANEL
    // ==========================================

    private JPanel createProductPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] columns = {
                "Product ID",
                "Product Name",
                "Category",
                "Unit Price (KSh)",
                "Stock",
                "Reorder Level"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setRowHeight(27);

        JScrollPane scrollPane = new JScrollPane(productTable);

        panel.add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton addButton = new JButton("Add Product");
        JButton editButton = new JButton("Edit Product");
        JButton deleteButton = new JButton("Delete Product");
        JButton refreshButton = new JButton("Refresh Products");

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addProduct());
        editButton.addActionListener(e -> editProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        refreshButton.addActionListener(e -> loadProducts());

        return panel;
    }

    // READ: Load all products
    private void loadProducts() {

        tableModel.setRowCount(0);

        try {

            List<Product> products = productDAO.getAllProducts();

            for (Product product : products) {

                Object[] row = {
                        product.getProductId(),
                        product.getName(),
                        product.getCategory(),
                        product.getUnitPrice(),
                        product.getStock(),
                        product.getReorderLevel()
                };

                tableModel.addRow(row);
            }

            statusLabel.setText(
                    "Products loaded successfully. Total: "
                            + products.size()
            );

        } catch (Exception e) {

            showError("Could not load products", e);
        }
    }

    // CREATE: Add a product
    private void addProduct() {

        Product product = showProductDialog(null);

        if (product == null) {
            return;
        }

        try {

            productDAO.addProduct(product);

            JOptionPane.showMessageDialog(
                    this,
                    "Product added successfully!"
            );

            loadProducts();
            loadLowStockProducts();

        } catch (Exception e) {

            showError("Could not add product", e);
        }
    }

    // UPDATE: Edit a product
    private void editProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a product to edit."
            );

            return;
        }

        int productId = (int) tableModel.getValueAt(
                selectedRow, 0
        );

        try {

            Product existingProduct =
                    productDAO.getProductById(productId);

            if (existingProduct == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Product not found."
                );

                loadProducts();
                return;
            }

            Product updatedProduct =
                    showProductDialog(existingProduct);

            if (updatedProduct == null) {
                return;
            }

            productDAO.updateProduct(updatedProduct);

            JOptionPane.showMessageDialog(
                    this,
                    "Product updated successfully!"
            );

            loadProducts();
            loadLowStockProducts();

        } catch (Exception e) {

            showError("Could not update product", e);
        }
    }

    // DELETE: Delete a product
    private void deleteProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a product to delete."
            );

            return;
        }

        int productId = (int) tableModel.getValueAt(
                selectedRow, 0
        );

        String productName = tableModel.getValueAt(
                selectedRow, 1
        ).toString();

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete "
                        + productName + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            productDAO.deleteProduct(productId);

            JOptionPane.showMessageDialog(
                    this,
                    "Product deleted successfully!"
            );

            loadProducts();
            loadLowStockProducts();

        } catch (Exception e) {

            showError(
                    "Could not delete product. It may be linked to existing sales.",
                    e
            );
        }
    }

    // Product registration and editing form
    private Product showProductDialog(Product existingProduct) {

        JTextField nameField = new JTextField(20);
        JTextField categoryField = new JTextField(20);
        JTextField priceField = new JTextField(20);
        JTextField stockField = new JTextField(20);
        JTextField reorderField = new JTextField(20);

        if (existingProduct != null) {

            nameField.setText(existingProduct.getName());
            categoryField.setText(existingProduct.getCategory());

            priceField.setText(
                    String.valueOf(existingProduct.getUnitPrice())
            );

            stockField.setText(
                    String.valueOf(existingProduct.getStock())
            );

            reorderField.setText(
                    String.valueOf(existingProduct.getReorderLevel())
            );
        }

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));

        panel.add(new JLabel("Product Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Category:"));
        panel.add(categoryField);

        panel.add(new JLabel("Unit Price (KSh):"));
        panel.add(priceField);

        panel.add(new JLabel("Stock Quantity:"));
        panel.add(stockField);

        panel.add(new JLabel("Reorder Level:"));
        panel.add(reorderField);

        String title = existingProduct == null
                ? "Register New Product"
                : "Edit Product";

        while (true) {

            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    title,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            try {

                String name = nameField.getText().trim();
                String category = categoryField.getText().trim();

                double price = Double.parseDouble(
                        priceField.getText().trim()
                );

                int stock = Integer.parseInt(
                        stockField.getText().trim()
                );

                int reorderLevel = Integer.parseInt(
                        reorderField.getText().trim()
                );

                if (name.isEmpty() || category.isEmpty()) {

                    throw new IllegalArgumentException(
                            "Product name and category are required."
                    );
                }

                if (!Double.isFinite(price)
                        || price <= 0
                        || stock < 0
                        || reorderLevel < 0) {

                    throw new IllegalArgumentException(
                            "Enter a positive price and non-negative stock and reorder level."
                    );
                }

                int id = existingProduct == null
                        ? 0
                        : existingProduct.getProductId();

                return new Product(
                        id,
                        name,
                        category,
                        price,
                        stock,
                        reorderLevel
                );

            } catch (NumberFormatException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Enter valid numeric values for price, stock and reorder level.",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE
                );

            } catch (IllegalArgumentException e) {

                JOptionPane.showMessageDialog(
                        this,
                        e.getMessage(),
                        "Invalid Product Details",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // ==========================================
    // SALES HISTORY PANEL
    // ==========================================

    private JPanel createSalesPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] columns = {
                "Sale ID",
                "Cashier",
                "Sale Time",
                "Payment Method",
                "M-Pesa Code",
                "Total (KSh)"
        };

        salesTableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        salesTable = new JTable(salesTableModel);
        salesTable.setRowHeight(27);

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        salesSummaryLabel = new JLabel("Total Sales: -");
        salesSummaryLabel.setFont(new Font("Arial", Font.BOLD, 14));

        summaryPanel.add(salesSummaryLabel);

        panel.add(summaryPanel, BorderLayout.NORTH);

        panel.add(
                new JScrollPane(salesTable),
                BorderLayout.CENTER
        );

        JButton refreshButton = new JButton("Refresh Sales");

        refreshButton.addActionListener(
                e -> loadSalesRecords()
        );

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(refreshButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Load sales records
    private void loadSalesRecords() {

        salesTableModel.setRowCount(0);

        try {

            List<Object[]> records = salesDAO.getSalesRecords();

            for (Object[] record : records) {

                salesTableModel.addRow(record);
            }

            statusLabel.setText(
                    "Sales records loaded: " + records.size()
            );

        } catch (Exception e) {

            showError("Could not load sales records", e);
        }

        loadSalesSummary();
    }

    // Load total sales summary across all sales
    private void loadSalesSummary() {

        try {

            Object[] summary = salesDAO.getSalesSummary();

            int totalSales = (Integer) summary[0];
            BigDecimal revenue = (BigDecimal) summary[1];

            salesSummaryLabel.setText(
                    "Total Sales: " + totalSales
                            + " | Revenue: KSh "
                            + String.format("%.2f", revenue.doubleValue())
            );

        } catch (Exception e) {

            salesSummaryLabel.setText("Total Sales: unavailable");
        }
    }

    // ==========================================
    // LOW STOCK ALERTS PANEL
    // ==========================================

    private JPanel createLowStockPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] columns = {
                "Product ID",
                "Product Name",
                "Category",
                "Unit Price (KSh)",
                "Available Stock",
                "Reorder Level"
        };

        lowStockTableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        lowStockTable = new JTable(lowStockTableModel);
        lowStockTable.setRowHeight(27);

        panel.add(
                new JScrollPane(lowStockTable),
                BorderLayout.CENTER
        );

        JButton refreshButton = new JButton(
                "Refresh Stock Alerts"
        );

        refreshButton.addActionListener(
                e -> loadLowStockProducts()
        );

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(refreshButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Load low-stock products
    private void loadLowStockProducts() {

        lowStockTableModel.setRowCount(0);

        try {

            List<Product> products =
                    salesDAO.getLowStockProducts();

            for (Product product : products) {

                Object[] row = {
                        product.getProductId(),
                        product.getName(),
                        product.getCategory(),
                        product.getUnitPrice(),
                        product.getStock(),
                        product.getReorderLevel()
                };

                lowStockTableModel.addRow(row);
            }

            statusLabel.setText(
                    "Products requiring restocking: "
                            + products.size()
            );

        } catch (Exception e) {

            showError("Could not load low-stock products", e);
        }
    }

    // ==========================================
    // ERROR HANDLING
    // ==========================================

    private void showError(String message, Exception e) {

        JOptionPane.showMessageDialog(
                this,
                message + "\n" + e.getMessage(),
                "Back-Office Error",
                JOptionPane.ERROR_MESSAGE
        );

        if (statusLabel != null) {
            statusLabel.setText("Operation failed.");
        }
    }
}
