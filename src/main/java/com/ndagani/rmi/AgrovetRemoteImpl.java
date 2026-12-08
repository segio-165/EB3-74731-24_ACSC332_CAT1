
package com.ndagani.rmi;

import com.ndagani.dao.ProductDAO;
import com.ndagani.dao.UserDAO;
import com.ndagani.model.Product;
import com.ndagani.model.User;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class AgrovetRemoteImpl extends UnicastRemoteObject
        implements AgrovetRemote {

    private final ProductDAO productDAO;
    private final UserDAO userDAO;

    /**
     * Creates the remote service implementation and its DAO dependencies.
     *
     * @throws RemoteException if the remote object cannot be exported
     */
    public AgrovetRemoteImpl() throws RemoteException {
        super();

        productDAO = new ProductDAO();
        userDAO = new UserDAO();
    }

    /**
     * Retrieves all products from the database on behalf of a remote client.
     *
     * @return a list containing every product in the catalogue
     * @throws RemoteException if the products cannot be retrieved
     */
    @Override
    public List<Product> getAllProducts() throws RemoteException {
        try {
            return productDAO.getAllProducts();
        } catch (Exception e) {
            throw new RemoteException(
                    "Unable to retrieve products.", e
            );
        }
    }

    /**
     * Retrieves a single product by its ID on behalf of a remote client.
     *
     * @param productId the ID of the product to retrieve; must be positive
     * @return the matching product
     * @throws RemoteException if the ID is invalid or the product cannot be retrieved
     */
    @Override
    public Product getProductById(int productId)
            throws RemoteException {

        try {
            if (productId <= 0) {
                throw new RemoteException(
                        "Invalid product ID."
                );
            }

            return productDAO.getProductById(productId);

        } catch (RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException(
                    "Unable to retrieve product.", e
            );
        }
    }

    /**
     * Returns a status message confirming the RMI service is running.
     *
     * @return a confirmation message
     * @throws RemoteException if remote communication fails
     */
    @Override
    public String testConnection() throws RemoteException {
        return "Nd agani Agrovet RMI Server is running successfully!";
    }

    /**
     * Updates a product's stock quantity on behalf of a remote client.
     * Authenticates the supplied credentials and only allows users with the
     * SUPERVISOR or ADMIN role to perform the update.
     *
     * @param productId the ID of the product whose stock is being updated; must be positive
     * @param newStock the new stock quantity; must not be negative
     * @param username the username used to authenticate the request
     * @param password the password used to authenticate the request
     * @return {@code true} if the stock was updated successfully
     * @throws RemoteException if the input is invalid, authentication fails,
     *         the role is not permitted, the product is not found, or the
     *         update cannot be completed
     */
    @Override
    public boolean updateStock(
            int productId,
            int newStock,
            String username,
            String password
    ) throws RemoteException {

        try {
            if (productId <= 0 || newStock < 0) {
                throw new RemoteException(
                        "Invalid product ID or stock quantity."
                );
            }

            if (username == null || username.isBlank()
                    || password == null || password.isBlank()) {
                throw new RemoteException(
                        "Username and password are required."
                );
            }

            // Authenticate the user
            User user = userDAO.login(username, password);

            if (user == null) {
                throw new RemoteException(
                        "Invalid username or password."
                );
            }

            // Check user role
            String role = user.getRole()
                    .trim()
                    .toUpperCase();

            if (!role.equals("SUPERVISOR")
                    && !role.equals("ADMIN")) {

                throw new RemoteException(
                        "Access denied. Supervisor or Admin required."
                );
            }

            // Find the product
            Product product =
                    productDAO.getProductById(productId);

            if (product == null) {
                throw new RemoteException(
                        "Product not found."
                );
            }

            // Update stock
            product.setStock(newStock);
            productDAO.updateProduct(product);

            return true;

        } catch (RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException(
                    "Unable to update product stock.", e
            );
        }
    }
}
