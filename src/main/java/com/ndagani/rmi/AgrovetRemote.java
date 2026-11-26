
package com.ndagani.rmi;

import com.ndagani.model.Product;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface AgrovetRemote extends Remote {

    // Retrieve all products
    List<Product> getAllProducts() throws RemoteException;

    // Retrieve one product by ID
    Product getProductById(int productId) throws RemoteException;

    // Test remote connection
    String testConnection() throws RemoteException;

    // Update product stock remotely
    boolean updateStock(
            int productId,
            int newStock,
            String username,
            String password
    ) throws RemoteException;

}

