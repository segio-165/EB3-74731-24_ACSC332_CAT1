package com.ndagani.controller;

import com.ndagani.model.User;
import com.ndagani.viewmodel.LoginViewModel;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.util.Duration;

import java.util.function.Consumer;

public class LoginController {

    public Pane farmScene;
    @FXML
    private StackPane brandPanel;

    @FXML
    private VBox brandContent;

    @FXML
    private StackPane loginPanel;

    @FXML
    private VBox loginCard;

    @FXML
    private StackPane logoMark;

    @FXML
    private Circle sun;

    @FXML
    private Ellipse cloud1;

    @FXML
    private Ellipse cloud2;

    @FXML
    private Pane farmer;

    @FXML
    private Pane crops;

    @FXML
    private HBox statusRow;

    @FXML
    private Circle statusDot;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label messageLabel;

    private final LoginViewModel viewModel = new LoginViewModel();
    private Consumer<User> onLoginSuccess;

    @FXML
    public void initialize() {

        brandPanel.setPrefWidth(380);

        brandContent.setPrefWidth(300);
        brandContent.setMaxWidth(300);
        brandContent.setPadding(new Insets(50, 40, 50, 40));

        loginCard.setPrefWidth(430);
        loginCard.setMaxWidth(430);
        loginCard.setPadding(new Insets(42, 38, 34, 38));

        statusRow.setPadding(new Insets(7, 12, 7, 12));
        statusRow.setMaxWidth(Double.MAX_VALUE);

        usernameField.setMaxWidth(Double.MAX_VALUE);
        passwordField.setMaxWidth(Double.MAX_VALUE);
        loginButton.setMaxWidth(Double.MAX_VALUE);

        usernameField.textProperty().bindBidirectional(viewModel.usernameProperty());
        passwordField.textProperty().bindBidirectional(viewModel.passwordProperty());
        messageLabel.textProperty().bind(viewModel.messageProperty());
        messageLabel.styleProperty().bind(viewModel.messageStyleProperty());
        loginButton.disableProperty().bind(
                viewModel.busyProperty().or(viewModel.loginLockedProperty())
        );

        usernameField.setOnAction(event -> loginButton.fire());
        passwordField.setOnAction(event -> loginButton.fire());
        loginButton.setOnAction(event -> handleLogin());

        loginCard.setOpacity(0);
        loginCard.setTranslateY(24);

        playLoginEntrance(loginCard);
        animatePanelCircles(
                brandPanel,
                new int[]{5200, 6400, 4300, 5800, 7000, 4600, 6000, 5000, 6800},
                new double[]{18, 22, 12, 16, 20, 10, 24, 14, 18}
        );
        animatePanelCircles(
                loginPanel,
                new int[]{6000, 7200, 5000, 6500, 5600},
                new double[]{20, 24, 14, 18, 16}
        );
        pulseNode(logoMark, 2000);
        pulseNode(statusDot, 1200);
        pulseNode(sun, 1600);
        driftNode(cloud1, 9000, 36);
        driftNode(cloud2, 11000, -28);
        bobNode(farmer, 1400, 4);
        swayNode(crops, 1200, 4);

        Platform.runLater(usernameField::requestFocus);
    }

    public void setOnLoginSuccess(Consumer<User> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }

    private void handleLogin() {
        if (viewModel.login() && onLoginSuccess != null) {
            onLoginSuccess.accept(viewModel.getAuthenticatedUser());
        }
    }

    private void animatePanelCircles(StackPane panel, int[] durations, double[] distances) {

        int index = 0;

        for (Node child : panel.getChildren()) {
            if (child instanceof Circle circle) {
                floatCircle(
                        circle,
                        durations[index % durations.length],
                        distances[index % distances.length]
                );
                index++;
            }
        }
    }

    private void playLoginEntrance(Node node) {

        Timeline entrance = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(node.opacityProperty(), 0),
                        new KeyValue(node.translateYProperty(), 24)
                ),
                new KeyFrame(
                        Duration.millis(550),
                        new KeyValue(node.opacityProperty(), 1),
                        new KeyValue(node.translateYProperty(), 0)
                )
        );

        entrance.play();
    }

    private void floatCircle(Circle circle, int durationMillis, double distance) {

        double baseY = circle.getTranslateY();
        double baseOpacity = circle.getOpacity();

        Timeline floatAnimation = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(circle.translateYProperty(), baseY),
                        new KeyValue(circle.opacityProperty(), baseOpacity * 0.75)
                ),
                new KeyFrame(
                        Duration.millis(durationMillis / 2),
                        new KeyValue(circle.translateYProperty(), baseY - distance),
                        new KeyValue(circle.opacityProperty(), baseOpacity)
                ),
                new KeyFrame(
                        Duration.millis(durationMillis),
                        new KeyValue(circle.translateYProperty(), baseY),
                        new KeyValue(circle.opacityProperty(), baseOpacity * 0.75)
                )
        );

        floatAnimation.setCycleCount(Timeline.INDEFINITE);
        floatAnimation.play();
    }

    private void driftNode(Node node, int durationMillis, double distanceX) {

        double baseX = node.getTranslateX();

        Timeline drift = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(node.translateXProperty(), baseX)
                ),
                new KeyFrame(
                        Duration.millis(durationMillis / 2),
                        new KeyValue(node.translateXProperty(), baseX + distanceX)
                ),
                new KeyFrame(
                        Duration.millis(durationMillis),
                        new KeyValue(node.translateXProperty(), baseX)
                )
        );

        drift.setCycleCount(Timeline.INDEFINITE);
        drift.play();
    }

    private void bobNode(Node node, int durationMillis, double distanceY) {

        double baseY = node.getTranslateY();

        Timeline bob = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(node.translateYProperty(), baseY)
                ),
                new KeyFrame(
                        Duration.millis(durationMillis / 2),
                        new KeyValue(node.translateYProperty(), baseY - distanceY)
                ),
                new KeyFrame(
                        Duration.millis(durationMillis),
                        new KeyValue(node.translateYProperty(), baseY)
                )
        );

        bob.setCycleCount(Timeline.INDEFINITE);
        bob.play();
    }

    private void swayNode(Node node, int durationMillis, double angle) {

        Timeline sway = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(node.rotateProperty(), -angle)
                ),
                new KeyFrame(
                        Duration.millis(durationMillis / 2),
                        new KeyValue(node.rotateProperty(), angle)
                ),
                new KeyFrame(
                        Duration.millis(durationMillis),
                        new KeyValue(node.rotateProperty(), -angle)
                )
        );

        sway.setCycleCount(Timeline.INDEFINITE);
        sway.play();
    }

    private void pulseNode(Node node, int durationMillis) {

        Timeline pulse = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(node.scaleXProperty(), 1),
                        new KeyValue(node.scaleYProperty(), 1)
                ),
                new KeyFrame(
                        Duration.millis(durationMillis / 2),
                        new KeyValue(node.scaleXProperty(), 1.14),
                        new KeyValue(node.scaleYProperty(), 1.14)
                ),
                new KeyFrame(
                        Duration.millis(durationMillis),
                        new KeyValue(node.scaleXProperty(), 1),
                        new KeyValue(node.scaleYProperty(), 1)
                )
        );

        pulse.setCycleCount(Timeline.INDEFINITE);
        pulse.play();
    }
}
