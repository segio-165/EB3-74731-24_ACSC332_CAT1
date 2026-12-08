
package com.ndagani.rmi;

import com.ndagani.model.Product;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface AgrovetRemote extends Remote {

    /**
     * Retrieves all products from the shop's catalogue.
     *
     * @return a list containing every product
     * @throws RemoteException if remote communication or data retrieval fails
     */
    List<Product> getAllProducts() throws RemoteException;

    /**
     * Retrieves a single product by its ID.
     *
     * @param productId the ID of the product to retrieve
     * @return the matching product
     * @throws RemoteException if remote communication fails or the product cannot be retrieved
     */
    Product getProductById(int productId) throws RemoteException;

    /**
     * Tests whether the remote service is reachable.
     *
     * @return a status message confirming the server is running
     * @throws RemoteException if remote communication fails
     */
    String testConnection() throws RemoteException;

    /**
     * Updates a product's stock quantity remotely.
     * The caller must supply valid Supervisor or Admin credentials.
     *
     * @param productId the ID of the product whose stock is being updated
     * @param newStock the new stock quantity; must not be negative
     * @param username the username used to authenticate the request
     * @param password the password used to authenticate the request
     * @return {@code true} if the stock was updated successfully
     * @throws RemoteException if remote communication fails, credentials are
     *         invalid, the role is not permitted, or the update cannot be completed
     */
    boolean updateStock(
            int productId,
            int newStock,
            String username,
            String password
    ) throws RemoteException;

}

