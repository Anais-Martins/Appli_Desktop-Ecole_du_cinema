package app.controller;

import app.model.Formation;
import app.service.StatApprenantService;
import app.util.SessionUser;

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

public class DashboardApprenantController {

    // ─── KPI Labels ──────────────────────────────────────────────────────────
    @FXML private Label labelUsername;
    @FXML private Label kpiFormationNom;   // affiche le nom de la formation (plus le nombre)
    @FXML private Label kpiMoyenne;
    @FXML private Label kpiPresence;

    // ─── Graphiques ──────────────────────────────────────────────────────────
    @FXML private PieChart pieChartNotes;
    @FXML private BarChart<String, Number> barChartMatieres;

    private StatApprenantService statService;

    // ─── Initialisation ───────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        labelUsername.setText("Bonjour, " + SessionUser.getUsername());

        Integer idApprenant = SessionUser.getIdApprenant();

        if (idApprenant == null) {
            showErreur("Impossible de récupérer votre identifiant apprenant.");
            return;
        }

        statService = new StatApprenantService(idApprenant);

        chargerKpis();
        chargerPieChart();
        chargerBarChart();
    }

    // ─── KPIs ─────────────────────────────────────────────────────────────────

    private void chargerKpis() {
        // Afficher le nom de la formation (on prend la première de la liste)
        List<Formation> formations = statService.getFormations();
        if (formations != null && !formations.isEmpty()) {
            String nom = formations.get(0).getNom();
            if (nom.toLowerCase().startsWith("formation ")) { nom = nom.substring("Formation ".length()); }
            kpiFormationNom.setText(nom);
        } else {
            kpiFormationNom.setText("Aucune formation");
        }

        double moyenne = statService.getMoyenneGenerale();
        kpiMoyenne.setText(String.format("%.1f/20", moyenne));

        double taux = statService.getTauxPresence();
        kpiPresence.setText(String.format("%.0f%%", taux));
    }

    // ─── PieChart : répartition notes ────────────────────────────────────────

    private void chargerPieChart() {
        int[] repartition = statService.getRepartitionNotes();
        int mauvaises = repartition[0];
        int moyennes  = repartition[1];
        int bonnes    = repartition[2];

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();

        if (mauvaises > 0)
            pieData.add(new PieChart.Data("Insuffisant < 8 (" + mauvaises + ")", mauvaises));
        if (moyennes > 0)
            pieData.add(new PieChart.Data("Moyen 8–12 (" + moyennes + ")", moyennes));
        if (bonnes > 0)
            pieData.add(new PieChart.Data("Bon > 12 (" + bonnes + ")", bonnes));

        if (pieData.isEmpty()) {
            pieData.add(new PieChart.Data("Aucune note", 1));
        }

        pieChartNotes.setData(pieData);
        pieChartNotes.setLegendVisible(true);

        applyCouleursPieChart();
    }

    private void applyCouleursPieChart() {
        javafx.application.Platform.runLater(() -> {
            pieChartNotes.getData().forEach(data -> {
                String nom = data.getName();
                String couleur;
                if (nom.startsWith("Insuffisant")) {
                    couleur = "#e53e3e";
                } else if (nom.startsWith("Moyen")) {
                    couleur = "#ed8936";
                } else if (nom.startsWith("Bon")) {
                    couleur = "#48bb78";
                } else {
                    couleur = "#718096";
                }
                if (data.getNode() != null) {
                    data.getNode().setStyle("-fx-pie-color: " + couleur + ";");
                }
            });
        });
    }

    // ─── BarChart : moyenne par matière ───────────────────────────────────────

    private void chargerBarChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Moyenne");

        List<Object[]> data = statService.getMoyenneParMatiere();
        for (Object[] row : data) {
            String nomMatiere = (String) row[0];
            double moyenne = (double) row[1];
            String label = nomMatiere.length() > 15
                ? nomMatiere.substring(0, 15) + "…"
                : nomMatiere;
            series.getData().add(new XYChart.Data<>(label, moyenne));
        }

        barChartMatieres.getData().clear();
        barChartMatieres.getData().add(series);
        barChartMatieres.setLegendVisible(false);
    }

    // ─── Déconnexion ──────────────────────────────────────────────────────────

    @FXML
    private void handleDeconnexion() {
        try {
            SessionUser.clear();
            Parent root = FXMLLoader.load(
                getClass().getResource("/app/view/Login.fxml")
            );
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
            labelUsername.getScene().getWindow().hide();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private void showErreur(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
