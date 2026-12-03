
package com.ndagani.app;

import com.ndagani.dao.SaleDAO;
import com.ndagani.dao.UserDAO;
import com.ndagani.dao.ProductDAO;

import com.ndagani.model.Sale;
import com.ndagani.model.SaleItem;
import com.ndagani.model.User;
import com.ndagani.model.Product;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SaleTest {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();
        ProductDAO productDAO = new ProductDAO();
        SaleDAO saleDAO = new SaleDAO();

        // Find the cashier
        User cashier;

        try {
            cashier = userDAO.getUserByUsername("cashier1");
        } catch (RuntimeException e) {
            System.out.println(
                    "Database error while loading cashier: "
                            + e.getMessage()
            );
            return;
        }

        if (cashier == null) {
            System.out.println("Cashier account not found.");
            return;
        }

        // Find the product
        Product product = productDAO.getProductById(1);

        if (product == null) {
            System.out.println("Product not found.");
            return;
        }

        // Purchase two bags
        int quantity = 2;

        if (product.getStock() < quantity) {
            System.out.println("Insufficient stock.");
            return;
        }

        double lineTotal = product.getUnitPrice() * quantity;

        Sale sale = new Sale(
                0,
                cashier.getUserId(),
                LocalDateTime.now(),
                "CASH",
                null,
                lineTotal
        );

        SaleItem item = new SaleItem(
                0,
                product.getProductId(),
                quantity,
                lineTotal
        );

        List<SaleItem> items = new ArrayList<>();
        items.add(item);

        System.out.println("STARTING SALE TEST");
        System.out.println("Cashier: " + cashier.getUsername());
        System.out.println("Product: " + product.getName());
        System.out.println("Quantity: " + quantity);
        System.out.println("Total: KSh " + lineTotal);

        try {

            boolean success = saleDAO.saveSale(sale, items);

            if (success) {
                System.out.println("SALE TEST PASSED!");
                System.out.println("Generated sale ID: " + sale.getSaleId());
            } else {
                System.out.println("SALE TEST FAILED!");
            }

        } catch (RuntimeException e) {
            System.out.println("SALE TEST FAILED!");
            e.printStackTrace();
        }
    }
}
