package app.controller;

import app.model.Cours;
import app.model.ApprenantFormateur;
import app.service.StatFormateurService;
import app.util.SessionUser;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;

public class DashboardFormateurController {

    // ─── Header ──────────────────────────────────────────────────────────────
    @FXML private Label labelUsername;

    // ─── KPIs ────────────────────────────────────────────────────────────────
    @FXML private Label kpiNomMatiere;
    @FXML private Label kpiNombreApprenants;
    @FXML private Label kpiMoyennePromotion;

    // ─── Tableau des cours ────────────────────────────────────────────────────
    @FXML private TableView<Cours> tableCours;
    @FXML private TableColumn<Cours, String> colCoursDate;
    @FXML private TableColumn<Cours, String> colCoursHoraire;
    @FXML private TableColumn<Cours, String> colCoursMatiere;

    // ─── Tableau des apprenants ───────────────────────────────────────────────
    @FXML private TableView<ApprenantFormateur> tableApprenants;
    @FXML private TableColumn<ApprenantFormateur, String> colApprenantNom;
    @FXML private TableColumn<ApprenantFormateur, String> colApprenantMoyenne;
    @FXML private TableColumn<ApprenantFormateur, String> colApprenantPresence;
    @FXML private TableColumn<ApprenantFormateur, String> colApprenantAvis;

    // ─── Graphique ───────────────────────────────────────────────────────────
    @FXML private PieChart pieChartNotes;

    // ─── Service ─────────────────────────────────────────────────────────────
    private StatFormateurService statService;

    // =========================================================================
    // INITIALISATION
    // =========================================================================

    @FXML
    public void initialize() {
        labelUsername.setText("Bonjour, " + SessionUser.getUsername());

        Integer idFormateur = SessionUser.getIdFormateur();
        if (idFormateur == null) {
            showErreur("Impossible de récupérer votre identifiant formateur.");
            return;
        }

        statService = new StatFormateurService(idFormateur);

        chargerKpis();
        configurerTableCours();
        configurerTableApprenants();
        chargerCours();
        chargerApprenants();
        chargerPieChart();
    }

    // =========================================================================
    // KPIs
    // =========================================================================

    private void chargerKpis() {
        kpiNombreApprenants.setText(String.valueOf(statService.getNombreApprenants()));

        double moy = statService.getMoyennePromotion();
        kpiMoyennePromotion.setText(moy >= 0 ? String.format("%.1f/20", moy) : "—");

        // Nom de la matière depuis le premier cours
        List<Cours> cours = statService.getCours();
        String nomMatiere = "—";
        if (!cours.isEmpty() && cours.get(0).getMatiere() != null) {
            nomMatiere = cours.get(0).getMatiere().getNom();
        }
        kpiNomMatiere.setText(nomMatiere);
    }

    // =========================================================================
    // TABLEAU DES COURS
    // =========================================================================

    private void configurerTableCours() {
        colCoursDate.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getDateCourte()));

        colCoursHoraire.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getHoraireFormate()));

        colCoursMatiere.setCellValueFactory(data -> {
            Cours.MatiereRef m = data.getValue().getMatiere();
            return new javafx.beans.property.SimpleStringProperty(
                m != null ? m.getNom() : "—");
        });
    }

    private void chargerCours() {
        ObservableList<Cours> data = FXCollections.observableArrayList(statService.getCours());
        tableCours.setItems(data);
        tableCours.setPlaceholder(new Label("Aucun cours enregistré"));
    }

    // =========================================================================
    // TABLEAU DES APPRENANTS
    // =========================================================================

    private void configurerTableApprenants() {
        colApprenantNom.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getNomComplet()));

        colApprenantMoyenne.setCellValueFactory(data -> {
            double moy = statService.getMoyenneApprenant(data.getValue().getId_apprenant());
            return new javafx.beans.property.SimpleStringProperty(
                moy >= 0 ? String.format("%.1f", moy) : "—");
        });

        colApprenantPresence.setCellValueFactory(data -> {
            double taux = statService.getTauxPresenceApprenant(data.getValue().getId_apprenant());
            return new javafx.beans.property.SimpleStringProperty(
                taux >= 0 ? String.format("%.0f%%", taux) : "—");
        });

        // Affiche le contenu de l'avis directement, rien si absent
        colApprenantAvis.setCellValueFactory(data -> {
            ApprenantFormateur.AvisRef avis = data.getValue().getAvis();
            return new javafx.beans.property.SimpleStringProperty(
                avis != null ? avis.getContenu() : "");
        });

        colApprenantAvis.setCellFactory(col -> new TableCell<ApprenantFormateur, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isEmpty()) {
                    setText(null);
                    setStyle("");
                } else {
                    setText("« " + item + " »");
                    setStyle("-fx-text-fill: #2d6a4f; -fx-font-style: italic;");
                }
            }
        });
    }

    private void chargerApprenants() {
        ObservableList<ApprenantFormateur> data = FXCollections.observableArrayList(statService.getApprenants());
        tableApprenants.setItems(data);
        tableApprenants.setPlaceholder(new Label("Aucun apprenant trouvé"));
    }

    // =========================================================================
    // GRAPHIQUE
    // =========================================================================

    private void chargerPieChart() {
        int[] rep = statService.getRepartitionNotesPromotion();
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        if (rep[0] > 0) pieData.add(new PieChart.Data("Insuffisant < 8 (" + rep[0] + ")", rep[0]));
        if (rep[1] > 0) pieData.add(new PieChart.Data("Moyen 8–12 (" + rep[1] + ")", rep[1]));
        if (rep[2] > 0) pieData.add(new PieChart.Data("Bon > 12 (" + rep[2] + ")", rep[2]));
        if (pieData.isEmpty()) pieData.add(new PieChart.Data("Aucune note", 1));

        pieChartNotes.setData(pieData);
        pieChartNotes.setLegendVisible(true);

        Platform.runLater(() -> pieChartNotes.getData().forEach(data -> {
            String nom = data.getName();
            String couleur;
            if      (nom.startsWith("Insuffisant")) couleur = "#e53e3e";
            else if (nom.startsWith("Moyen"))        couleur = "#ed8936";
            else if (nom.startsWith("Bon"))          couleur = "#48bb78";
            else                                     couleur = "#718096";
            if (data.getNode() != null)
                data.getNode().setStyle("-fx-pie-color: " + couleur + ";");
        }));
    }

    // =========================================================================
    // DÉCONNEXION
    // =========================================================================

    @FXML
    private void handleDeconnexion() {
        try {
            SessionUser.clear();
            Parent root = FXMLLoader.load(getClass().getResource("/app/view/Login.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
            labelUsername.getScene().getWindow().hide();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================================================================
    // HELPERS
    // =========================================================================

    private void showErreur(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
