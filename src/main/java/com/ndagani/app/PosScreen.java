
package com.ndagani.app;

import com.ndagani.dao.ProductDAO;
import com.ndagani.dao.SaleDAO;
import com.ndagani.model.Product;
import com.ndagani.model.User;
import com.ndagani.model.Sale;
import com.ndagani.model.SaleItem;
import com.ndagani.payment.CashPayment;
import com.ndagani.payment.MpesaPayment;
import com.ndagani.payment.PaymentMethod;

import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.SimpleStringProperty;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PosScreen {

    private final Stage stage;
    private final User user;
    private final Runnable onBack;

    private final ProductDAO productDAO = new ProductDAO();
    private final SaleDAO saleDAO = new SaleDAO();

    private final ObservableList<Product> products =
            FXCollections.observableArrayList();

    private final ObservableList<CartItem> cart =
            FXCollections.observableArrayList();

    private TableView<Product> productTable;
    private TableView<CartItem> cartTable;

    private Label totalLabel;
    private TextField quantityField;

    public PosScreen(Stage stage, User user, Runnable onBack) {
        this.stage = stage;
        this.user = user;
        this.onBack = onBack;
    }

    // ================= SHOW POS SCREEN =================

    public void show() {

        Label heading = new Label("NDAGANI AGROVET - POINT OF SALE");

        heading.setStyle(
                "-fx-font-size: 23px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: darkgreen;"
        );

        Label cashierLabel = new Label(
                "Cashier: " + user.getUsername()
        );

        // ================= PRODUCT TABLE =================

        productTable = new TableView<>();

        TableColumn<Product, Number> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(
                data -> new ReadOnlyIntegerWrapper(
                        data.getValue().getProductId()
                )
        );

        TableColumn<Product, String> nameColumn =
                new TableColumn<>("Product");

        nameColumn.setCellValueFactory(
                data -> new SimpleStringProperty(
                        data.getValue().getName()
                )
        );

        TableColumn<Product, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(
                data -> new SimpleStringProperty(
                        data.getValue().getCategory()
                )
        );

        TableColumn<Product, Number> priceColumn =
                new TableColumn<>("Price");

        priceColumn.setCellValueFactory(
                data -> new ReadOnlyDoubleWrapper(
                        data.getValue().getUnitPrice()
                )
        );

        TableColumn<Product, Number> stockColumn =
                new TableColumn<>("Stock");

        stockColumn.setCellValueFactory(
                data -> new ReadOnlyIntegerWrapper(
                        data.getValue().getStock()
                )
        );

        productTable.getColumns().addAll(
                idColumn,
                nameColumn,
                categoryColumn,
                priceColumn,
                stockColumn
        );

        productTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        // ================= QUANTITY AND ADD BUTTON =================

        quantityField = new TextField("1");
        quantityField.setPromptText("Quantity");
        quantityField.setMaxWidth(100);

        Button addButton = new Button("ADD TO CART");

        addButton.setStyle(
                "-fx-background-color: darkgreen;" +
                        "-fx-text-fill: white;"
        );

        addButton.setOnAction(event -> addToCart());

        HBox productControls = new HBox(
                15,
                new Label("Quantity:"),
                quantityField,
                addButton
        );

        productControls.setAlignment(Pos.CENTER_LEFT);

        VBox productSection = new VBox(
                10,
                new Label("AVAILABLE PRODUCTS"),
                productTable,
                productControls
        );

        // ================= SHOPPING CART TABLE =================

        cartTable = new TableView<>();

        TableColumn<CartItem, String> cartName =
                new TableColumn<>("Product");

        cartName.setCellValueFactory(
                data -> new SimpleStringProperty(
                        data.getValue().getProduct().getName()
                )
        );

        TableColumn<CartItem, Number> cartQuantity =
                new TableColumn<>("Quantity");

        cartQuantity.setCellValueFactory(
                data -> new ReadOnlyIntegerWrapper(
                        data.getValue().getQuantity()
                )
        );

        TableColumn<CartItem, Number> cartPrice =
                new TableColumn<>("Unit Price");

        cartPrice.setCellValueFactory(
                data -> new ReadOnlyDoubleWrapper(
                        data.getValue().getProduct().getUnitPrice()
                )
        );

        TableColumn<CartItem, Number> cartTotal =
                new TableColumn<>("Subtotal");

        cartTotal.setCellValueFactory(
                data -> new ReadOnlyDoubleWrapper(
                        data.getValue().getSubtotal()
                )
        );

        cartTable.getColumns().addAll(
                cartName,
                cartQuantity,
                cartPrice,
                cartTotal
        );

        cartTable.setItems(cart);

        cartTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        // ================= REMOVE SELECTED BUTTON =================

        Button removeButton = new Button("REMOVE SELECTED");

        removeButton.setOnAction(event -> {

            CartItem selected =
                    cartTable.getSelectionModel().getSelectedItem();

            if (selected != null) {

                cart.remove(selected);
                updateTotal();

            } else {

                showAlert("Select a cart item first.");
            }
        });

        // ================= CLEAR CART BUTTON =================

        Button clearButton = new Button("CLEAR CART");

        clearButton.setOnAction(event -> {

            cart.clear();
            updateTotal();
        });

        // ================= TOTAL LABEL =================

        totalLabel = new Label("TOTAL: KSh 0.00");

        totalLabel.setStyle(
                "-fx-font-size: 21px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: darkgreen;"
        );

        // ================= CHECKOUT BUTTON =================

        Button checkoutButton = new Button("CHECKOUT");

        checkoutButton.setStyle(
                "-fx-background-color: darkgreen;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;"
        );

        checkoutButton.setOnAction(event -> checkout());

        HBox cartControls = new HBox(
                10,
                removeButton,
                clearButton,
                checkoutButton
        );

        cartControls.setAlignment(Pos.CENTER_LEFT);

        VBox cartSection = new VBox(
                12,
                new Label("SHOPPING CART"),
                cartTable,
                cartControls,
                totalLabel
        );

        // ================= BACK BUTTON =================

        Button backButton = new Button("BACK TO DASHBOARD");

        backButton.setOnAction(event -> onBack.run());

        HBox topBar = new HBox(
                20,
                heading,
                backButton
        );

        topBar.setAlignment(Pos.CENTER_LEFT);

        // ================= MAIN LAYOUT =================

        VBox mainLayout = new VBox(
                15,
                topBar,
                cashierLabel,
                productSection,
                cartSection
        );

        mainLayout.setPadding(new Insets(20));

        mainLayout.setStyle(
                "-fx-background-color: #f4f8f4;"
        );

        VBox.setVgrow(productTable, Priority.ALWAYS);
        VBox.setVgrow(cartTable, Priority.ALWAYS);

        Scene scene = new Scene(mainLayout, 1050, 750);

        stage.setTitle("Ndagani Agrovet - Point of Sale");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();

        loadProducts();
    }

    // ================= LOAD PRODUCTS =================

    private void loadProducts() {

        try {

            List<Product> productList =
                    productDAO.getAllProducts();

            products.setAll(productList);

            productTable.setItems(products);

        } catch (Exception e) {

            showAlert(
                    "Could not load products: " + e.getMessage()
            );
        }
    }

    // ================= ADD PRODUCT TO CART =================

    private void addToCart() {

        Product selected =
                productTable.getSelectionModel().getSelectedItem();

        if (selected == null) {

            showAlert("Please select a product.");
            return;
        }

        try {

            int quantity = Integer.parseInt(
                    quantityField.getText().trim()
            );

            if (quantity <= 0) {

                showAlert("Quantity must be greater than zero.");
                return;
            }

            if (quantity > selected.getStock()) {

                showAlert("Insufficient stock available.");
                return;
            }

            CartItem existing = null;

            for (CartItem item : cart) {

                if (item.getProduct().getProductId()
                        == selected.getProductId()) {

                    existing = item;
                    break;
                }
            }

            if (existing != null) {

                int newQuantity =
                        existing.getQuantity() + quantity;

                if (newQuantity > selected.getStock()) {

                    showAlert(
                            "Insufficient stock for this quantity."
                    );
                    return;
                }

                existing.setQuantity(newQuantity);

            } else {

                cart.add(new CartItem(selected, quantity));
            }

            cartTable.refresh();
            updateTotal();

            quantityField.setText("1");

        } catch (NumberFormatException e) {

            showAlert("Please enter a valid whole number.");
        }
    }

    // ================= CALCULATE TOTAL =================

    private void updateTotal() {

        double total = 0;

        for (CartItem item : cart) {

            total += item.getSubtotal();
        }

        totalLabel.setText(
                String.format("TOTAL: KSh %.2f", total)
        );
    }

    // ================= CHECKOUT AND PAYMENT =================

    private void checkout() {

        if (cart.isEmpty()) {

            showAlert("Your shopping cart is empty.");
            return;
        }

        double total = 0;

        for (CartItem item : cart) {

            total += item.getSubtotal();
        }

        // Select payment method

        Alert choice = new Alert(Alert.AlertType.CONFIRMATION);

        choice.setTitle("Payment Method");

        choice.setHeaderText(
                "Total Amount: KSh " +
                        String.format("%.2f", total)
        );

        choice.setContentText(
                "Choose the customer's payment method."
        );

        ButtonType cashButton = new ButtonType("CASH");
        ButtonType mpesaButton = new ButtonType("MPESA");
        ButtonType cancelButton = ButtonType.CANCEL;

        choice.getButtonTypes().setAll(
                cashButton,
                mpesaButton,
                cancelButton
        );

        ButtonType selected =
                choice.showAndWait().orElse(cancelButton);

        if (selected == cancelButton) {
            return;
        }

        PaymentMethod payment;

        double change = 0;

        // ================= CASH PAYMENT =================

        if (selected == cashButton) {

            TextInputDialog cashDialog =
                    new TextInputDialog(
                            String.format("%.2f", total)
                    );

            cashDialog.setTitle("Cash Payment");

            cashDialog.setHeaderText(
                    "Total: KSh " +
                            String.format("%.2f", total)
            );

            cashDialog.setContentText("Amount received:");

            String amountText =
                    cashDialog.showAndWait().orElse(null);

            if (amountText == null) {
                return;
            }

            try {

                double amount = Double.parseDouble(
                        amountText.trim()
                );

                CashPayment cash = new CashPayment(amount);

                if (!cash.validatePayment(total)) {

                    showAlert("Insufficient cash payment.");
                    return;
                }

                change = cash.calculateChange(total);

                payment = cash;

            } catch (NumberFormatException e) {

                showAlert("Enter a valid cash amount.");
                return;
            }

        } else {

            // ================= M-PESA PAYMENT =================

            TextInputDialog mpesaDialog =
                    new TextInputDialog();

            mpesaDialog.setTitle("M-Pesa Payment");

            mpesaDialog.setHeaderText(
                    "Total: KSh " +
                            String.format("%.2f", total)
            );

            mpesaDialog.setContentText(
                    "Enter M-Pesa transaction code:"
            );

            String code =
                    mpesaDialog.showAndWait().orElse(null);

            if (code == null) {
                return;
            }

            MpesaPayment mpesa = new MpesaPayment(code);

            if (!mpesa.validatePayment(total)) {

                showAlert("Invalid M-Pesa transaction code.");
                return;
            }

            payment = mpesa;
        }

        // ================= CREATE SALE RECORD =================

        Sale sale = new Sale(
                0,
                user.getUserId(),
                LocalDateTime.now(),
                payment.getPaymentType(),
                payment.getReferenceCode(),
                total
        );

        // ================= CREATE SALE ITEMS =================

        List<SaleItem> saleItems = new ArrayList<>();

        for (CartItem item : cart) {

            SaleItem saleItem = new SaleItem(
                    0,
                    item.getProduct().getProductId(),
                    item.getQuantity(),
                    item.getSubtotal()
            );

            saleItems.add(saleItem);
        }

        // ================= SAVE SALE TO DATABASE =================

        try {

            saleDAO.saveSale(sale, saleItems);

            // ================= GENERATE RECEIPT =================

            String receipt = "NDAGANI AGROVET\n"
                    + "SALES RECEIPT\n"
                    + "--------------------------\n"
                    + "Cashier: " + user.getUsername() + "\n"
                    + "Payment: " + payment.getPaymentType() + "\n"
                    + "Total: KSh "
                    + String.format("%.2f", total) + "\n";

            if (payment.getPaymentType().equals("CASH")) {

                receipt += "Change: KSh "
                        + String.format("%.2f", change)
                        + "\n";

            } else {

                receipt += "M-Pesa Code: "
                        + payment.getReferenceCode()
                        + "\n";
            }

            receipt += "--------------------------\n"
                    + "Thank you for shopping with us!";

            Alert success =
                    new Alert(Alert.AlertType.INFORMATION);

            success.setTitle("Sale Completed");

            success.setHeaderText(
                    "Payment recorded successfully."
            );

            success.setContentText(receipt);

            success.showAndWait();

            // ================= CLEAR CART AND REFRESH STOCK =================

            cart.clear();

            cartTable.refresh();

            updateTotal();

            loadProducts();

        } catch (Exception e) {

            showAlert(
                    "Sale could not be completed: "
                            + e.getMessage()
            );
        }
    }

    // ================= DISPLAY ALERTS =================

    private void showAlert(String message) {

        Alert alert =
                new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Ndagani Agrovet POS");

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }

    // ================= CART ITEM MODEL =================

    public static class CartItem {

        private final Product product;

        private int quantity;

        public CartItem(Product product, int quantity) {

            this.product = product;
            this.quantity = quantity;
        }

        public Product getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getSubtotal() {

            return product.getUnitPrice() * quantity;
        }
    }
}
