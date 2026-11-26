
package com.ndagani.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIServer {

    public static void main(String[] args) {

        try {
            // Create the RMI service implementation
            AgrovetRemote service = new AgrovetRemoteImpl();

            // Start the RMI registry on port 1099
            Registry registry = LocateRegistry.createRegistry(1099);

            // Register the remote service
            registry.rebind("AgrovetService", service);

            System.out.println("====================================");
            System.out.println(" NDAGANI AGROVET RMI SERVER");
            System.out.println("====================================");
            System.out.println("RMI Server started successfully.");
            System.out.println("Port: 1099");
            System.out.println("Service: AgrovetService");
            System.out.println("Waiting for remote clients...");

        } catch (Exception e) {
            System.err.println("RMI Server failed to start:");
            e.printStackTrace();
        }
    }
}
