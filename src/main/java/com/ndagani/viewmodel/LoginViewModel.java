package com.ndagani.viewmodel;

import com.ndagani.dao.UserDAO;
import com.ndagani.model.User;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.util.Duration;

public class LoginViewModel {

    private final UserDAO userDAO = new UserDAO();

    private final StringProperty username = new SimpleStringProperty("");
    private final StringProperty password = new SimpleStringProperty("");
    private final StringProperty message = new SimpleStringProperty("");
    private final StringProperty messageStyle = new SimpleStringProperty("");
    private final BooleanProperty busy = new SimpleBooleanProperty(false);
    private final ObjectProperty<User> authenticatedUser = new SimpleObjectProperty<>();

    private static final int MAX_ATTEMPTS = 3;
    private static final int LOCK_SECONDS = 30;

    private int failedAttempts = 0;
    private final BooleanProperty loginLocked = new SimpleBooleanProperty(false);
    private Timeline lockTransition;

    public StringProperty usernameProperty() {
        return username;
    }

    public StringProperty passwordProperty() {
        return password;
    }

    public StringProperty messageProperty() {
        return message;
    }

    public StringProperty messageStyleProperty() {
        return messageStyle;
    }

    public BooleanProperty busyProperty() {
        return busy;
    }

    public BooleanProperty loginLockedProperty() {
        return loginLocked;
    }

    public User getAuthenticatedUser() {
        return authenticatedUser.get();
    }

    public boolean login() {

        if (loginLocked.get()) {
            return false;
        }

        String user = username.get().trim();
        String pass = password.get();

        if (user.isEmpty() || pass.isBlank()) {
            setError("Please enter username and password.");
            return false;
        }

        busy.set(true);

        try {
            User authenticated = userDAO.login(user, pass);

            if (authenticated != null) {
                authenticatedUser.set(authenticated);
                failedAttempts = 0;
                loginLocked.set(false);
                password.set("");
                message.set("");
                messageStyle.set("");
                return true;
            }

            failedAttempts++;
            password.set("");

            if (failedAttempts >= MAX_ATTEMPTS) {
                startLock();
            } else {
                setError("Invalid username or password. Attempts left: "
                        + (MAX_ATTEMPTS - failedAttempts) + ".");
            }

            return false;

        } catch (RuntimeException e) {
            setError("Unable to connect to the database. Please try again.");
            return false;
        } finally {
            busy.set(false);
        }
    }

    private void startLock() {

        loginLocked.set(true);

        if (lockTransition != null) {
            lockTransition.stop();
        }

        String prefix = failedAttempts >= MAX_ATTEMPTS
                ? "Too many failed attempts."
                : "Invalid username or password. Attempts left: "
                        + (MAX_ATTEMPTS - failedAttempts) + ".";

        message.set(prefix + " Try again in " + LOCK_SECONDS + "s.");
        messageStyle.set("-fx-text-fill: #dc2626;");

        lockTransition = new Timeline();

        for (int seconds = LOCK_SECONDS - 1; seconds >= 1; seconds--) {

            int remaining = seconds;

            lockTransition.getKeyFrames().add(
                    new KeyFrame(
                            Duration.seconds(LOCK_SECONDS - seconds),
                            event -> message.set(
                                    prefix + " Try again in " + remaining + "s."
                            )
                    )
            );
        }

        lockTransition.getKeyFrames().add(
                new KeyFrame(Duration.seconds(LOCK_SECONDS), event -> {
                    loginLocked.set(false);

                    if (failedAttempts >= MAX_ATTEMPTS) {
                        failedAttempts = 0;
                    }

                    message.set("");
                    messageStyle.set("");
                })
        );

        lockTransition.play();
    }

    private void setError(String text) {
        message.set(text);
        messageStyle.set("-fx-text-fill: #dc2626;");
    }
}
