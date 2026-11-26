
package com.ndagani.rmi;

import com.ndagani.model.Product;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

public class RMIClientTest {

    public static void main(String[] args) {

        try {
            // Connect to RMI server
            Registry registry =
                    LocateRegistry.getRegistry("localhost", 1099);

            AgrovetRemote service =
                    (AgrovetRemote) registry.lookup("AgrovetService");

            System.out.println("==================================");
            System.out.println(" NDAGANI AGROVET RMI CLIENT");
            System.out.println("==================================");

            // Test connection
            System.out.println(service.testConnection());

            // Retrieve all products
            List<Product> products = service.getAllProducts();

            System.out.println("\nPRODUCTS RETRIEVED");
            System.out.println("----------------------------------");

            for (Product p : products) {
                System.out.println(
                        p.getProductId() + " | " +
                                p.getName() + " | " +
                                p.getCategory() + " | KSh " +
                                p.getUnitPrice() + " | Stock: " +
                                p.getStock()
                );
            }

            System.out.println(
                    "\nTotal products retrieved: " + products.size()
            );

            // Retrieve product ID 1
            Product product = service.getProductById(1);

            if (product != null) {

                int currentStock = product.getStock();

                System.out.println("\nPRODUCT SEARCH BY ID");
                System.out.println("Product: " + product.getName());
                System.out.println("Current stock: " + currentStock);

                // SUPERVISOR TEST
                System.out.println("\nSUPERVISOR PERMISSION TEST");

                boolean supervisorUpdated = service.updateStock(
                        product.getProductId(),
                        currentStock,
                        "supervisor1",
                        "demo1234"
                );

                System.out.println(
                        supervisorUpdated
                                ? "SUCCESS: Supervisor can update stock."
                                : "FAILED: Supervisor update failed."
                );

                // CASHIER TEST
                System.out.println("\nCASHIER PERMISSION TEST");

                try {
                    service.updateStock(
                            product.getProductId(),
                            currentStock,
                            "cashier1",
                            "demo1234"
                    );

                    System.out.println(
                            "ERROR: Cashier was incorrectly allowed."
                    );

                } catch (RemoteException e) {
                    System.out.println(
                            "SUCCESS: Cashier was denied permission."
                    );
                }

                // ADMINISTRATOR TEST
                System.out.println("\nADMINISTRATOR PERMISSION TEST");

                boolean adminUpdated = service.updateStock(
                        product.getProductId(),
                        currentStock,
                        "admin1",
                        "demo1234"
                );

                System.out.println(
                        adminUpdated
                                ? "SUCCESS: Administrator can update stock."
                                : "FAILED: Administrator update failed."
                );

                System.out.println(
                        "\nExisting stock quantity preserved: "
                                + currentStock
                );

            } else {
                System.out.println("Product ID 1 was not found.");
            }

            System.out.println("\nRMI CLIENT TEST COMPLETED.");

        } catch (Exception e) {
            System.err.println("RMI Client failed:");
            e.printStackTrace();
        }
    }
}
