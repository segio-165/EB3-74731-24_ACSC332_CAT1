
package com.ndagani.app;

import com.ndagani.dao.ProductDAO;
import com.ndagani.model.Product;

import java.util.List;

public class ProductTest {

    public static void main(String[] args) {

        ProductDAO productDAO = new ProductDAO();

        List<Product> products = productDAO.getAllProducts();

        System.out.println("NDAGANI AGROVET PRODUCTS");
        System.out.println("------------------------");

        for (Product product : products) {
            System.out.println(product);
        }

        System.out.println("------------------------");
        System.out.println("Total products: " + products.size());
    }
}
