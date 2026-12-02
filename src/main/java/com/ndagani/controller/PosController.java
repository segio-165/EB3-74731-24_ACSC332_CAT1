package com.ndagani.controller;

import com.ndagani.model.Product;
import com.ndagani.model.User;
import com.ndagani.payment.CashPayment;
import com.ndagani.payment.MpesaPayment;
import com.ndagani.viewmodel.PosViewModel;
import com.ndagani.viewmodel.PosViewModel.CartItem;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.layout.Priority;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class PosController {

    @FXML
    private VBox posRoot;

    @FXML
    private Label cashierLabel;

    @FXML
    private Button backButton;

    @FXML
    private TextField searchField;

    @FXML
    private VBox productSection;

    @FXML
    private TableView<Product> productTable;

    @FXML
    private TextField quantityField;

    @FXML
    private Button addToCartButton;

    @FXML
    private VBox cartSection;

    @FXML
    private TableView<CartItem> cartTable;

    @FXML
    private Button removeButton;

    @FXML
    private Button clearButton;

    @FXML
    private Button checkoutButton;

    @FXML
    private Label totalLabel;

    @FXML
    private Label messageLabel;

    private final PosViewModel viewModel = new PosViewModel();
    private Runnable onBack;

    @FXML
    public void initialize() {

        posRoot.setPadding(new Insets(20));

        VBox.setVgrow(productSection, Priority.ALWAYS);
        VBox.setVgrow(cartSection, Priority.ALWAYS);
        VBox.setVgrow(productTable, Priority.ALWAYS);
        VBox.setVgrow(cartTable, Priority.ALWAYS);

        quantityField.setMaxWidth(90);
        searchField.setMaxWidth(340);

        setupProductColumns();
        setupCartColumns();

        productTable.setItems(viewModel.products());
        cartTable.setItems(viewModel.cart());
        productTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        viewModel.cart().addListener(
                (ListChangeListener<CartItem>) change -> cartTable.refresh()
        );

        searchField.textProperty()
                .bindBidirectional(viewModel.searchTextProperty());
        totalLabel.textProperty()
                .bind(viewModel.totalTextProperty());
        messageLabel.textProperty()
                .bind(viewModel.messageProperty());
        checkoutButton.disableProperty()
                .bind(viewModel.busyProperty());

        addToCartButton.setOnAction(event -> handleAddToCart());
        removeButton.setOnAction(event -> handleRemove());
        clearButton.setOnAction(event -> handleClear());
        checkoutButton.setOnAction(event -> handleCheckout());
        backButton.setOnAction(event -> {
            if (onBack != null) {
                onBack.run();
            }
        });
        searchField.setOnAction(event -> viewModel.refreshProducts());
    }

    public void setUser(User user) {
        cashierLabel.setText(
                "Cashier: " + (user == null ? "" : user.getUsername())
        );
        viewModel.setCashier(user);
    }

    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }

    private void setupProductColumns() {

        TableColumn<Product, Number> idColumn = new TableColumn<>("ID");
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
    }

    private void setupCartColumns() {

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
    }

    private void handleAddToCart() {

        Product selected =
                productTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            viewModel.setMessage("Please select a product.");
            return;
        }

        int quantity;

        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            viewModel.setMessage("Please enter a valid whole number.");
            return;
        }

        viewModel.addToCart(selected, quantity);
        cartTable.refresh();

        if (viewModel.messageProperty().get().isEmpty()) {
            quantityField.setText("1");
        }
    }

    private void handleRemove() {

        CartItem selected =
                cartTable.getSelectionModel().getSelectedItem();

        viewModel.removeFromCart(selected);
        cartTable.refresh();
    }

    private void handleClear() {
        viewModel.clearCart();
        cartTable.refresh();
    }

    private void handleCheckout() {

        if (viewModel.cart().isEmpty()) {
            viewModel.setMessage("Your shopping cart is empty.");
            return;
        }

        double total = viewModel.getTotal();

        Alert choice = new Alert(Alert.AlertType.CONFIRMATION);
        choice.setTitle("Payment Method");
        choice.setHeaderText(
                "Total Amount: KSh " + String.format("%.2f", total)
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

        String paymentMethod;
        String referenceCode;
        String changeText = "";

        if (selected == cashButton) {

            TextInputDialog cashDialog =
                    new TextInputDialog(String.format("%.2f", total));

            cashDialog.setTitle("Cash Payment");
            cashDialog.setHeaderText(
                    "Total: KSh " + String.format("%.2f", total)
            );
            cashDialog.setContentText("Amount received:");

            String amountText = cashDialog.showAndWait().orElse(null);

            if (amountText == null) {
                return;
            }

            double amount;

            try {
                amount = Double.parseDouble(amountText.trim());
            } catch (NumberFormatException e) {
                viewModel.setMessage("Enter a valid cash amount.");
                return;
            }

            CashPayment cash = new CashPayment(amount);

            if (!cash.validatePayment(total)) {
                viewModel.setMessage("Insufficient cash payment.");
                return;
            }

            double change = cash.calculateChange(total);

            paymentMethod = "CASH";
            referenceCode = null;
            changeText = "Change: KSh "
                    + String.format("%.2f", change);

        } else {

            TextInputDialog mpesaDialog = new TextInputDialog();

            mpesaDialog.setTitle("M-Pesa Payment");
            mpesaDialog.setHeaderText(
                    "Total: KSh " + String.format("%.2f", total)
            );
            mpesaDialog.setContentText(
                    "Enter M-Pesa transaction code:"
            );

            String code = mpesaDialog.showAndWait().orElse(null);

            if (code == null) {
                return;
            }

            MpesaPayment mpesa = new MpesaPayment(code);

            if (!mpesa.validatePayment(total)) {
                viewModel.setMessage("Invalid M-Pesa transaction code.");
                return;
            }

            paymentMethod = "MPESA";
            referenceCode = mpesa.getReferenceCode();
        }

        String receipt = viewModel.checkout(paymentMethod, referenceCode);

        if (receipt != null) {

            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Sale Completed");
            success.setHeaderText(
                    "Payment recorded successfully."
                            + (changeText.isEmpty()
                                    ? ""
                                    : " " + changeText)
            );
            success.setContentText(receipt);
            success.showAndWait();

            cartTable.refresh();
        }
    }
}
