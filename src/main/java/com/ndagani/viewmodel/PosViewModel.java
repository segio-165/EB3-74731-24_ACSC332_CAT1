package com.ndagani.viewmodel;

import com.ndagani.dao.ProductDAO;
import com.ndagani.dao.SaleDAO;
import com.ndagani.model.Product;
import com.ndagani.model.Sale;
import com.ndagani.model.SaleItem;
import com.ndagani.model.User;
import javafx.beans.InvalidationListener;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PosViewModel {

    private final ProductDAO productDAO = new ProductDAO();
    private final SaleDAO saleDAO = new SaleDAO();

    private final ObservableList<Product> products =
            FXCollections.observableArrayList();

    private final ObservableList<CartItem> cart =
            FXCollections.observableArrayList();

    private final StringProperty searchText = new SimpleStringProperty("");
    private final DoubleProperty total = new SimpleDoubleProperty(0);
    private final StringBinding totalText = Bindings.createStringBinding(
            () -> String.format("TOTAL: KSh %.2f", total.get()),
            total
    );
    private final BooleanProperty cartEmpty = new SimpleBooleanProperty(true);
    private final StringProperty message = new SimpleStringProperty("");
    private final BooleanProperty busy = new SimpleBooleanProperty(false);
    private final Map<CartItem, InvalidationListener> cartItemListeners =
            new HashMap<>();

    private User cashier;

    public PosViewModel() {

        cart.addListener(
                (ListChangeListener<CartItem>) change -> {
                    while (change.next()) {
                        for (CartItem removed : change.getRemoved()) {
                            InvalidationListener listener =
                                    cartItemListeners.remove(removed);
                            if (listener != null) {
                                removed.subtotalProperty()
                                        .removeListener(listener);
                            }
                        }
                        for (CartItem added : change.getAddedSubList()) {
                            InvalidationListener listener =
                                    observable -> updateTotal();
                            cartItemListeners.put(added, listener);
                            added.subtotalProperty().addListener(listener);
                        }
                    }
                    updateTotal();
                }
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

    public ObservableValue<String> totalTextProperty() {
        return totalText;
    }

    public BooleanProperty cartEmptyProperty() {
        return cartEmpty;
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
    }

    public Task<List<Product>> createProductSearchTask(String query) {
        return new Task<>() {
            @Override
            protected List<Product> call() {
                return productDAO.searchProducts(query);
            }
        };
    }

    public void setProducts(List<Product> products) {
        this.products.setAll(products);
        setMessage("");
    }

    public int getCartQuantity(int productId) {
        CartItem item = findCartItem(productId);
        return item == null ? 0 : item.getQuantity();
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

    public Task<Sale> createCheckoutTask(
            String paymentMethod,
            String referenceCode
    ) {

        if (cart.isEmpty()) {
            throw new IllegalStateException("Your shopping cart is empty.");
        }

        if (cashier == null) {
            throw new IllegalStateException("Cashier is not set.");
        }

        Sale sale = new Sale(
                0,
                cashier.getUserId(),
                LocalDateTime.now(),
                paymentMethod,
                referenceCode,
                calculateCartTotal()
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

        return new Task<>() {
            @Override
            protected Sale call() {
                boolean saved = saleDAO.saveSale(sale, saleItems);

                if (!saved) {
                    throw new RuntimeException("Sale could not be completed.");
                }

                return sale;
            }
        };
    }

    public void completeCheckout() {
        cart.clear();
        setMessage("");
    }

    public String buildReceipt(Sale sale) {

        StringBuilder receipt = new StringBuilder();

        receipt.append("NDAGANI AGROVET\n");
        receipt.append("SALES RECEIPT\n");
        receipt.append("--------------------------\n");
        receipt.append("Cashier: ")
                .append(cashier.getUsername())
                .append("\n");
        receipt.append("Payment: ")
                .append(sale.getPaymentMethod())
                .append("\n");
        receipt.append("Total: KSh ")
                .append(String.format("%.2f", sale.getTotal()))
                .append("\n");

        if ("MPESA".equals(sale.getPaymentMethod())) {
            receipt.append("M-Pesa Code: ")
                    .append(sale.getMpesaCode())
                    .append("\n");
        }

        receipt.append("--------------------------\n");
        receipt.append("Thank you for shopping with us!");

        return receipt.toString();
    }

    private CartItem findCartItem(int productId) {

        for (CartItem item : cart) {

            if (item.getProduct().getProductId() == productId) {
                return item;
            }
        }

        return null;
    }

    private double calculateCartTotal() {
        double sum = 0;

        for (CartItem item : cart) {
            sum += item.getSubtotal();
        }

        return sum;
    }

    private void updateTotal() {
        total.set(calculateCartTotal());
        cartEmpty.set(cart.isEmpty());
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
