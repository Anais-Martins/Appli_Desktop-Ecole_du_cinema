package app.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import app.model.LoginResponse;
import app.model.User;
import app.service.UserService;
import app.util.SessionUser;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    private final UserService userService = new UserService();

    @FXML
    private void handleLogin() {

        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs.");
            return;
        }

        LoginResponse response = userService.login(username, password);

        if (response != null && response.isSuccess()) {

            User user = response.getUser();

            // Sauvegarder l'utilisateur + le token dans la session
            SessionUser.setUser(user);
            SessionUser.setToken(response.getToken());

            // Redirection vers le bon dashboard selon le rôle
            if (user.isAdmin()) {
                ouvrirDashboard("/app/view/DashboardAdmin.fxml", "Tableau de bord - Admin");
            } else if (user.isFormateur()) {
                ouvrirDashboard("/app/view/DashboardFormateur.fxml", "Tableau de bord - Formateur");
            } else if (user.isApprenant()) {
                ouvrirDashboard("/app/view/DashboardApprenant.fxml", "Tableau de bord - Apprenant");
            } else {
                showAlert("Erreur", "Rôle inconnu : " + user.getRole());
            }

        } else {
            showAlert("Erreur", "Identifiants incorrects.");
        }
    }

    private void ouvrirDashboard(String fxmlPath, String titre) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle(titre);
            stage.show();

            // Fermer la fenêtre de login
            usernameField.getScene().getWindow().hide();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir le tableau de bord.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
