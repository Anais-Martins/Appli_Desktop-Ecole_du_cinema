package app.controller;

import app.model.Inscription;
import app.service.StatAdminService;
import app.util.SessionUser;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.util.List;

public class DashboardAdminController {

    // ─── KPI Labels ──────────────────────────────────────────────────────────
    @FXML private Label labelUsername;
    @FXML private Label kpiApprenants;
    @FXML private Label kpiFormateurs;
    @FXML private Label kpiFormations;
    @FXML private Label kpiPresence;

    // ─── Graphiques ──────────────────────────────────────────────────────────
    @FXML private BarChart<String, Number> barChartInscrits;
    @FXML private PieChart pieChartRoles;

    // ─── Tableau inscriptions ─────────────────────────────────────────────────
    @FXML private TableView<InscriptionRow> tableInscriptions;
    @FXML private TableColumn<InscriptionRow, String> colInscDate;
    @FXML private TableColumn<InscriptionRow, String> colInscApprenant;
    @FXML private TableColumn<InscriptionRow, String> colInscFormation;

    private final StatAdminService statService = new StatAdminService();

    // ─── Initialisation ───────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        // Afficher le nom de l'utilisateur connecté
        labelUsername.setText("Bonjour, " + SessionUser.getUsername());

        chargerKpis();
        chargerBarChart();
        chargerPieChart();
        chargerTableau();
    }

    // ─── KPIs ─────────────────────────────────────────────────────────────────

    private void chargerKpis() {
        kpiApprenants.setText(String.valueOf(statService.getNbApprenants()));
        kpiFormateurs.setText(String.valueOf(statService.getNbFormateurs()));
        kpiFormations.setText(String.valueOf(statService.getNbFormations()));

        double taux = statService.getTauxPresenceGlobal();
        kpiPresence.setText(String.format("%.0f%%", taux));
    }

    // ─── BarChart : inscrits par formation ────────────────────────────────────

    private void chargerBarChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Inscrits");

        List<Object[]> data = statService.getInscriptionsParFormation();
        for (Object[] row : data) {
            String nomFormation = (String) row[0];
            int nbInscrits = (int) row[1];
            // Tronquer les noms longs pour l'axe X
            String label = nomFormation.length() > 15
                ? nomFormation.substring(0, 15) + "…"
                : nomFormation;
            series.getData().add(new XYChart.Data<>(label, nbInscrits));
        }

        barChartInscrits.getData().clear();
        barChartInscrits.getData().add(series);

        // Style des barres
        barChartInscrits.setLegendVisible(false);
        barChartInscrits.lookup(".chart-plot-background")
            .setStyle("-fx-background-color: transparent;");
    }

    // ─── PieChart : répartition apprenants / formateurs ───────────────────────

    private void chargerPieChart() {
        int nbApprenants = statService.getNbApprenants();
        int nbFormateurs = statService.getNbFormateurs();

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
            new PieChart.Data("Apprenants (" + nbApprenants + ")", nbApprenants),
            new PieChart.Data("Formateurs (" + nbFormateurs + ")", nbFormateurs)
        );

        pieChartRoles.setData(pieData);
        pieChartRoles.setLegendVisible(true);
    }

    // ─── Tableau : dernières inscriptions ─────────────────────────────────────

    private void chargerTableau() {
        colInscDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colInscApprenant.setCellValueFactory(new PropertyValueFactory<>("apprenant"));
        colInscFormation.setCellValueFactory(new PropertyValueFactory<>("formation"));

        List<Inscription> inscriptions = statService.getAllInscriptions();

        ObservableList<InscriptionRow> rows = FXCollections.observableArrayList();
        // Afficher les 20 dernières inscriptions max
        int debut = Math.max(0, inscriptions.size() - 20);
        for (int i = inscriptions.size() - 1; i >= debut; i--) {
            Inscription insc = inscriptions.get(i);

            String apprenant = (insc.getApprenant() != null)
                ? insc.getApprenant().getPrenom() + " " + insc.getApprenant().getNom()
                : "ID " + insc.getId_apprenant();

            String formation = (insc.getFormation() != null)
                ? insc.getFormation().getNom()
                : "ID " + insc.getId_formation();

            rows.add(new InscriptionRow(insc.getDate(), apprenant, formation));
        }

        tableInscriptions.setItems(rows);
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

            // Fermer le dashboard
            labelUsername.getScene().getWindow().hide();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ─── Classe interne pour le TableView ─────────────────────────────────────

    /**
     * Représente une ligne dans le tableau des inscriptions.
     * Les PropertyValueFactory ont besoin de cette classe avec des getters
     * dont le nom correspond exactement au nom de colonne.
     */
    public static class InscriptionRow {
        private final String date;
        private final String apprenant;
        private final String formation;

        public InscriptionRow(String date, String apprenant, String formation) {
            this.date = date != null ? date : "—";
            this.apprenant = apprenant;
            this.formation = formation;
        }

        public String getDate() { return date; }
        public String getApprenant() { return apprenant; }
        public String getFormation() { return formation; }
    }
}
