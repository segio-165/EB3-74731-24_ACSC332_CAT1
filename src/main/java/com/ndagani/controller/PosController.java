package com.ndagani.controller;
import com.ndagani.model.Product;
import com.ndagani.model.Sale;
import com.ndagani.model.User;
import com.ndagani.payment.CashPayment;
import com.ndagani.payment.MpesaPayment;
import com.ndagani.payment.Payment;
import com.ndagani.payment.Receipt;
import com.ndagani.viewmodel.PosViewModel;
import com.ndagani.viewmodel.PosViewModel.CartItem;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ListChangeListener;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.layout.Priority;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.converter.IntegerStringConverter;

import java.util.List;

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

    @FXML
    private ProgressIndicator searchProgress;

    @FXML
    private ProgressIndicator checkoutProgress;

    private final PosViewModel viewModel = new PosViewModel();
    private Runnable onBack;
    private int productSearchGeneration;

    @FXML
    public void initialize() {

        posRoot.setPadding(new Insets(20));

        VBox.setVgrow(productSection, Priority.ALWAYS);
        VBox.setVgrow(cartSection, Priority.ALWAYS);
        VBox.setVgrow(productTable, Priority.ALWAYS);
        VBox.setVgrow(cartTable, Priority.ALWAYS);

        quantityField.setMaxWidth(90);
        searchField.setMaxWidth(340);

        TextFormatter<Integer> quantityFormatter =
                new TextFormatter<>(
                        new IntegerStringConverter(),
                        1,
                        change -> change.getControlNewText()
                                .matches("\\d*")
                                ? change
                                : null
                );
        quantityField.setTextFormatter(quantityFormatter);

        setupProductColumns();
        setupCartColumns();

        productTable.setItems(viewModel.products());
        cartTable.setItems(viewModel.cart());
        productTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        viewModel.cart().addListener(
                (ListChangeListener<CartItem>) change -> {
                    cartTable.refresh();
                    validateQuantityField();
                }
        );

        totalLabel.textProperty()
                .bind(viewModel.totalTextProperty());
        messageLabel.textProperty()
                .bind(viewModel.messageProperty());
        checkoutButton.disableProperty()
                .bind(viewModel.cartEmptyProperty()
                        .or(viewModel.busyProperty()));

        quantityField.textProperty()
                .addListener((observable, oldValue, newValue) ->
                        validateQuantityField());
        productTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) ->
                        validateQuantityField());
        searchField.textProperty()
                .addListener((observable, oldValue, newValue) ->
                        runProductSearch());

        addToCartButton.setOnAction(event -> handleAddToCart());
        removeButton.setOnAction(event -> handleRemove());
        clearButton.setOnAction(event -> handleClear());
        checkoutButton.setOnAction(event -> handleCheckout());
        backButton.setOnAction(event -> {
            if (onBack != null) {
                onBack.run();
            }
        });
        searchField.setOnAction(event -> runProductSearch());

        validateQuantityField();
    }

    public void setUser(User user) {
        cashierLabel.setText(
                "Cashier: " + (user == null ? "" : user.getUsername())
        );
        viewModel.setCashier(user);
        runProductSearch();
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

        if (!validateQuantityField()) {
            viewModel.setMessage("Enter a valid quantity.");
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
        validateQuantityField();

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

        Payment payment;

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

            payment = new CashPayment(amount);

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

            payment = new MpesaPayment(code);
        }

        Receipt receipt;

        try {
            receipt = payment.process(total);
        } catch (IllegalArgumentException e) {
            viewModel.setMessage(e.getMessage());
            return;
        }

        startCheckoutTask(receipt);
    }

    private void runProductSearch() {

        int generation = ++productSearchGeneration;
        String query = searchField.getText();

        Task<List<Product>> task =
                viewModel.createProductSearchTask(query);
        searchProgress.setVisible(true);

        task.setOnSucceeded(event -> {
            if (generation == productSearchGeneration) {
                viewModel.setProducts(task.getValue());
                searchProgress.setVisible(false);
            }
        });

        task.setOnFailed(event -> {
            if (generation == productSearchGeneration) {
                searchProgress.setVisible(false);
                showErrorAlert(
                        "Product Search Failed",
                        task.getException()
                );
            }
        });

        task.setOnCancelled(event -> {
            if (generation == productSearchGeneration) {
                searchProgress.setVisible(false);
            }
        });

        startTask(task);
    }

    private void startCheckoutTask(Receipt receipt) {

        viewModel.busyProperty().set(true);
        checkoutProgress.setVisible(true);

        Task<Sale> task;

        try {
            task = viewModel.createCheckoutTask(
                    receipt.getPaymentType(),
                    receipt.getReferenceCode()
            );
        } catch (RuntimeException e) {
            finishCheckoutTask();
            showErrorAlert("Checkout Failed", e);
            return;
        }

        task.setOnSucceeded(event -> {
            Sale sale = task.getValue();
            String saleReceipt = viewModel.buildReceipt(sale);
            viewModel.completeCheckout();
            finishCheckoutTask();
            showCheckoutSuccess(saleReceipt, receipt);
            runProductSearch();
        });

        task.setOnFailed(event -> {
            finishCheckoutTask();
            showErrorAlert(
                    "Checkout Failed",
                    task.getException()
            );
        });

        task.setOnCancelled(event -> finishCheckoutTask());

        startTask(task);
    }

    private void startTask(Task<?> task) {
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void finishCheckoutTask() {
        checkoutProgress.setVisible(false);
        viewModel.busyProperty().set(false);
        cartTable.refresh();
    }

    private void showCheckoutSuccess(String saleReceipt, Receipt paymentReceipt) {

        Alert success = new Alert(Alert.AlertType.INFORMATION);
        success.setTitle("Sale Completed");
        success.setHeaderText("Payment recorded successfully.");
        success.setContentText(
                saleReceipt + "\n\n" + paymentReceipt.getReceiptText()
        );
        success.showAndWait();
    }

    private void showErrorAlert(String title, Throwable error) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("The operation could not be completed.");
        alert.setContentText(getErrorMessage(error));
        alert.showAndWait();
    }

    private String getErrorMessage(Throwable error) {

        if (error == null) {
            return "Unknown error.";
        }

        String message = error.getMessage();

        if (message == null || message.isBlank()) {
            Throwable cause = error.getCause();
            message = cause == null ? null : cause.getMessage();
        }

        if (message == null || message.isBlank()) {
            message = error.getClass().getSimpleName();
        }

        return message;
    }

    private boolean validateQuantityField() {

        boolean valid = isQuantityValid();

        quantityField.getStyleClass().remove("quantity-invalid");

        if (!valid) {
            quantityField.getStyleClass().add("quantity-invalid");
        }

        return valid;
    }

    private boolean isQuantityValid() {

        String text = quantityField.getText().trim();

        if (text.isEmpty() || !text.matches("\\d+")) {
            return false;
        }

        int quantity;

        try {
            quantity = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return false;
        }

        if (quantity <= 0) {
            return false;
        }

        Product selected =
                productTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return true;
        }

        int maxQuantity = selected.getStock()
                - viewModel.getCartQuantity(selected.getProductId());

        return quantity <= maxQuantity;
    }
}
