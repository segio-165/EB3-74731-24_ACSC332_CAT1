package com.ndagani.viewmodel;

import com.ndagani.dao.ProductDAO;
import com.ndagani.dao.SaleDAO;
import com.ndagani.model.Product;
import com.ndagani.model.Sale;
import com.ndagani.model.SaleItem;
import com.ndagani.model.User;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PosViewModel {

    private final ProductDAO productDAO = new ProductDAO();
    private final SaleDAO saleDAO = new SaleDAO();

    private final ObservableList<Product> products =
            FXCollections.observableArrayList();

    private final ObservableList<CartItem> cart =
            FXCollections.observableArrayList();

    private final StringProperty searchText = new SimpleStringProperty("");
    private final DoubleProperty total = new SimpleDoubleProperty(0);
    private final StringProperty totalText =
            new SimpleStringProperty("TOTAL: KSh 0.00");
    private final StringProperty message = new SimpleStringProperty("");
    private final BooleanProperty busy = new SimpleBooleanProperty(false);

    private User cashier;

    public PosViewModel() {

        searchText.addListener(
                (observable, oldValue, newValue) -> refreshProducts()
        );

        cart.addListener(
                (ListChangeListener<CartItem>) change -> updateTotal()
        );
    }

    public ObservableList<Product> products() {
        return products;
    }

    public ObservableList<CartItem> cart() {
        return cart;
    }

    public StringProperty searchTextProperty() {
        return searchText;
    }

    public DoubleProperty totalProperty() {
        return total;
    }

    public StringProperty totalTextProperty() {
        return totalText;
    }

    public StringProperty messageProperty() {
        return message;
    }

    public BooleanProperty busyProperty() {
        return busy;
    }

    public double getTotal() {
        return total.get();
    }

    public void setMessage(String message) {
        this.message.set(message == null ? "" : message);
    }

    public void clearMessage() {
        message.set("");
    }

    public void setCashier(User cashier) {
        this.cashier = cashier;
        refreshProducts();
    }

    public void refreshProducts() {

        try {
            List<Product> result =
                    productDAO.searchProducts(searchText.get());

            products.setAll(result);

        } catch (RuntimeException e) {
            setMessage("Could not load products.");
        }
    }

    public void addToCart(Product product, int quantity) {

        if (product == null) {
            setMessage("Please select a product.");
            return;
        }

        if (quantity <= 0) {
            setMessage("Quantity must be greater than zero.");
            return;
        }

        if (quantity > product.getStock()) {
            setMessage("Insufficient stock available.");
            return;
        }

        CartItem existing = findCartItem(product.getProductId());

        if (existing != null) {

            int newQuantity = existing.getQuantity() + quantity;

            if (newQuantity > product.getStock()) {
                setMessage("Insufficient stock for this quantity.");
                return;
            }

            existing.setQuantity(newQuantity);

        } else {

            cart.add(new CartItem(product, quantity));
        }

        setMessage("");
    }

    public void removeFromCart(CartItem item) {

        if (item == null) {
            setMessage("Select a cart item first.");
            return;
        }

        cart.remove(item);
        setMessage("");
    }

    public void clearCart() {
        cart.clear();
        setMessage("");
    }

    public String checkout(String paymentMethod, String referenceCode) {

        if (cart.isEmpty()) {
            setMessage("Your shopping cart is empty.");
            return null;
        }

        if (cashier == null) {
            setMessage("Cashier is not set.");
            return null;
        }

        busy.set(true);

        try {

            Sale sale = new Sale(
                    0,
                    cashier.getUserId(),
                    LocalDateTime.now(),
                    paymentMethod,
                    referenceCode,
                    total.get()
            );

            List<SaleItem> saleItems = new ArrayList<>();

            for (CartItem item : cart) {

                saleItems.add(new SaleItem(
                        0,
                        item.getProduct().getProductId(),
                        item.getQuantity(),
                        item.getSubtotal()
                ));
            }

            boolean saved = saleDAO.saveSale(sale, saleItems);

            if (!saved) {
                setMessage("Sale could not be completed.");
                return null;
            }

            String receipt = buildReceipt(
                    paymentMethod,
                    referenceCode,
                    sale.getTotal()
            );

            cart.clear();
            refreshProducts();
            setMessage("");

            return receipt;

        } catch (RuntimeException e) {

            setMessage("Sale could not be completed: " + e.getMessage());
            return null;

        } finally {
            busy.set(false);
        }
    }

    private CartItem findCartItem(int productId) {

        for (CartItem item : cart) {

            if (item.getProduct().getProductId() == productId) {
                return item;
            }
        }

        return null;
    }

    private void updateTotal() {

        double sum = 0;

        for (CartItem item : cart) {
            sum += item.getSubtotal();
        }

        total.set(sum);
        totalText.set(String.format("TOTAL: KSh %.2f", sum));
    }

    private String buildReceipt(
            String paymentMethod,
            String referenceCode,
            double saleTotal
    ) {

        StringBuilder receipt = new StringBuilder();

        receipt.append("NDAGANI AGROVET\n");
        receipt.append("SALES RECEIPT\n");
        receipt.append("--------------------------\n");
        receipt.append("Cashier: ")
                .append(cashier.getUsername())
                .append("\n");
        receipt.append("Payment: ")
                .append(paymentMethod)
                .append("\n");
        receipt.append("Total: KSh ")
                .append(String.format("%.2f", saleTotal))
                .append("\n");

        if ("MPESA".equals(paymentMethod)) {
            receipt.append("M-Pesa Code: ")
                    .append(referenceCode)
                    .append("\n");
        }

        receipt.append("--------------------------\n");
        receipt.append("Thank you for shopping with us!");

        return receipt.toString();
    }

    public static class CartItem {

        private final Product product;
        private final IntegerProperty quantity =
                new SimpleIntegerProperty();
        private final DoubleProperty subtotal =
                new SimpleDoubleProperty();

        public CartItem(Product product, int quantity) {
            this.product = product;
            setQuantity(quantity);
        }

        public Product getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity.get();
        }

        public void setQuantity(int quantity) {
            this.quantity.set(quantity);
            this.subtotal.set(product.getUnitPrice() * quantity);
        }

        public IntegerProperty quantityProperty() {
            return quantity;
        }

        public DoubleProperty subtotalProperty() {
            return subtotal;
        }

        public double getSubtotal() {
            return subtotal.get();
        }
    }
}
