
package com.ndagani.app;

import com.ndagani.config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DatabaseTest {

    public static void main(String[] args) {

        String sql = "SELECT COUNT(*) FROM products";

        try (
                Connection con = DBConnection.getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql);

                ResultSet rs = ps.executeQuery()
        ) {

            System.out.println(
                    "CONNECTED TO MYSQL SUCCESSFULLY!"
            );

            if (rs.next()) {
                System.out.println(
                        "Total products: " + rs.getInt(1)
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "DATABASE CONNECTION FAILED!"
            );

            e.printStackTrace();
        }
    }
}
