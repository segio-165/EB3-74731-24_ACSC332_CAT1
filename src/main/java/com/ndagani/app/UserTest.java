
package com.ndagani.app;

import com.ndagani.dao.UserDAO;
import com.ndagani.model.User;

import java.util.Scanner;

public class UserTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        UserDAO userDAO = new UserDAO();

        System.out.println("================================");
        System.out.println("   NDAGANI AGROVET LOGIN TEST");
        System.out.println("================================");

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User user;

        try {
            user = userDAO.login(username, password);
        } catch (RuntimeException e) {
            System.out.println("\nLOGIN FAILED!");
            System.out.println("Database error: " + e.getMessage());
            scanner.close();
            return;
        }

        if (user != null) {

            System.out.println("\nLOGIN SUCCESSFUL!");
            System.out.println("Welcome: " + user.getUsername());
            System.out.println("User ID: " + user.getUserId());
            System.out.println("Role: " + user.getRole());

        } else {

            System.out.println("\nLOGIN FAILED!");
            System.out.println("Invalid username or password.");
        }

        scanner.close();
    }
}
