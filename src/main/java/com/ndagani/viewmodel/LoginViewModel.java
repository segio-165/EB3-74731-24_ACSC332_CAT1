package com.ndagani.viewmodel;

import com.ndagani.dao.UserDAO;
import com.ndagani.model.User;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class LoginViewModel {

    private final UserDAO userDAO = new UserDAO();

    private final StringProperty username = new SimpleStringProperty("");
    private final StringProperty password = new SimpleStringProperty("");
    private final StringProperty message = new SimpleStringProperty("");
    private final StringProperty messageStyle = new SimpleStringProperty("");
    private final BooleanProperty busy = new SimpleBooleanProperty(false);
    private final ObjectProperty<User> authenticatedUser = new SimpleObjectProperty<>();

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

    public ObjectProperty<User> authenticatedUserProperty() {
        return authenticatedUser;
    }

    public User getAuthenticatedUser() {
        return authenticatedUser.get();
    }

    public boolean login() {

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
                password.set("");
                message.set("");
                messageStyle.set("");
                return true;
            }

            setError("Invalid username or password.");
            password.set("");
            return false;

        } catch (RuntimeException e) {
            setError("Unable to connect to the database. Please try again.");
            return false;
        } finally {
            busy.set(false);
        }
    }

    private void setError(String text) {
        message.set(text);
        messageStyle.set("-fx-text-fill: #dc2626;");
    }
}
