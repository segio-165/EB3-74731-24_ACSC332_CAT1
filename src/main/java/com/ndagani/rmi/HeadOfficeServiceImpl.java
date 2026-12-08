package com.ndagani.rmi;

import com.ndagani.dao.ProductDAO;
import com.ndagani.model.PriceUpdate;
import com.ndagani.model.Product;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementation of the Head Office remote service.
 * Serves product price updates built from the shop's product catalogue and
 * records daily sales totals submitted by branches.
 */
public class HeadOfficeServiceImpl extends UnicastRemoteObject
        implements HeadOfficeService {

    private static final long serialVersionUID = 1L;

    private final ProductDAO productDAO;

    // Stores submitted daily totals keyed by "branchCode|date"
    private final Map<String, Double> dailyTotals = new ConcurrentHashMap<>();

    /**
     * Creates the Head Office service implementation.
     *
     * @throws RemoteException if the remote object cannot be exported
     */
    public HeadOfficeServiceImpl() throws RemoteException {
        super();
        productDAO = new ProductDAO();
    }

    /**
     * Builds the latest price updates from the current product catalogue.
     * Each product is returned as a {@link PriceUpdate} effective today.
     *
     * @return a list of price updates for all products
     * @throws RemoteException if the products cannot be retrieved
     */
    @Override
    public List<PriceUpdate> getPriceUpdates() throws RemoteException {
        try {
            LocalDate today = LocalDate.now();

            return productDAO.getAllProducts().stream()
                    .map(product -> new PriceUpdate(
                            product.getProductId(),
                            product.getName(),
                            product.getUnitPrice(),
                            today
                    ))
                    .toList();

        } catch (Exception e) {
            throw new RemoteException(
                    "Unable to retrieve price updates.", e
            );
        }
    }

    /**
     * Records a branch's daily sales total.
     *
     * @param branchCode the code identifying the submitting branch; must not be blank
     * @param date       the date the total applies to; must not be null
     * @param total      the day's total sales amount; must not be negative
     * @return {@code true} once the total has been recorded
     * @throws RemoteException if the submission is invalid
     */
    @Override
    public boolean submitDailyTotal(
            String branchCode,
            LocalDate date,
            double total
    ) throws RemoteException {

        if (branchCode == null || branchCode.isBlank()) {
            throw new RemoteException("Branch code is required.");
        }
        if (date == null) {
            throw new RemoteException("Date is required.");
        }
        if (total < 0) {
            throw new RemoteException("Total cannot be negative.");
        }

        String key = branchCode.trim() + "|" + date;
        dailyTotals.put(key, total);

        System.out.println(
                "Daily total received - Branch: " + branchCode.trim()
                        + ", Date: " + date
                        + ", Total: KSh " + total
        );

        return true;
    }
}
