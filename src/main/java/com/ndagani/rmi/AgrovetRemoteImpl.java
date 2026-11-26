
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

    public AgrovetRemoteImpl() throws RemoteException {
        super();

        productDAO = new ProductDAO();
        userDAO = new UserDAO();
    }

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

    @Override
    public String testConnection() throws RemoteException {
        return "Nd agani Agrovet RMI Server is running successfully!";
    }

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
