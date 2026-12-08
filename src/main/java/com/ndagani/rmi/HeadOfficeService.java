package com.ndagani.rmi;

import com.ndagani.model.PriceUpdate;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

/**
 * Remote interface for the Head Office service.
 * Allows shop branches to retrieve the latest product price updates and
 * submit their daily sales totals back to Head Office.
 */
public interface HeadOfficeService extends Remote {

    /**
     * Retrieves the latest product price updates from Head Office.
     *
     * @return a list of price updates that branches should apply
     * @throws RemoteException if remote communication or data retrieval fails
     */
    List<PriceUpdate> getPriceUpdates() throws RemoteException;

    /**
     * Submits a branch's total sales for a given day to Head Office.
     *
     * @param branchCode the code identifying the submitting branch; must not be blank
     * @param date       the date the total applies to; must not be null
     * @param total      the day's total sales amount; must not be negative
     * @return {@code true} if the total was accepted and recorded
     * @throws RemoteException if remote communication fails or the submission is rejected
     */
    boolean submitDailyTotal(
            String branchCode,
            LocalDate date,
            double total
    ) throws RemoteException;
}
