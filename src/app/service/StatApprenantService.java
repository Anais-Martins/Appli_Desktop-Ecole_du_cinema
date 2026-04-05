package app.service;

import app.model.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

/**
 * Service de statistiques pour le dashboard Apprenant.
 * Toutes les données sont filtrées pour l'apprenant connecté.
 *
 * Appels API utilisés :
 *   GET /api/apprenant/:id/notes      → notes de l'apprenant (avec matiere incluse)
 *   GET /api/apprenant/:id/presences  → présences de l'apprenant
 *   GET /api/apprenant/:id/formations → formations de l'apprenant
 */
public class StatApprenantService {

    private final ApiService api = new ApiService();
    private final int idApprenant;

    public StatApprenantService(int idApprenant) {
        this.idApprenant = idApprenant;
    }

    // ─── Récupération des données brutes ─────────────────────────────────────

    public List<Note> getNotes() {
        com.google.gson.reflect.TypeToken<List<Note>> token =
            new com.google.gson.reflect.TypeToken<List<Note>>(){};
        List<Note> result = api.get(
            "/api/apprenant/" + idApprenant + "/notes", token.getType()
        );
        return result != null ? result : new ArrayList<>();
    }

    public List<Presence> getPresences() {
        com.google.gson.reflect.TypeToken<List<Presence>> token =
            new com.google.gson.reflect.TypeToken<List<Presence>>(){};
        List<Presence> result = api.get(
            "/api/apprenant/" + idApprenant + "/presences", token.getType()
        );
        return result != null ? result : new ArrayList<>();
    }

    public List<Formation> getFormations() {
        com.google.gson.reflect.TypeToken<List<Formation>> token =
            new com.google.gson.reflect.TypeToken<List<Formation>>(){};
        List<Formation> result = api.get(
            "/api/apprenant/" + idApprenant + "/formations", token.getType()
        );
        return result != null ? result : new ArrayList<>();
    }

    // ─── Statistiques calculées ───────────────────────────────────────────────

    /** Nombre de formations suivies. */
    public int getNbFormations() {
        return getFormations().size();
    }

    /** Moyenne générale de toutes les notes. */
    public double getMoyenneGenerale() {
        List<Note> notes = getNotes();
        if (notes.isEmpty()) return 0.0;
        return notes.stream()
            .mapToDouble(Note::getNote)
            .average()
            .orElse(0.0);
    }

    /**
     * Taux de présence personnel en pourcentage.
     * présences enregistrées / total présences * 100
     */
    public double getTauxPresence() {
        List<Presence> presences = getPresences();
        if (presences.isEmpty()) return 0.0;
        long nbPresents = presences.stream().filter(Presence::isPresent).count();
        return (double) nbPresents / presences.size() * 100;
    }

    /**
     * Répartition des notes en 3 tranches pour le PieChart.
     * Retourne [nbMauvaises (<8), nbMoyennes (8-12), nbBonnes (>12)].
     * Couleurs associées : rouge / orange / vert
     */
    public int[] getRepartitionNotes() {
        List<Note> notes = getNotes();
        int mauvaises = 0, moyennes = 0, bonnes = 0;
        for (Note n : notes) {
            double v = n.getNote();
            if (v < 8) mauvaises++;
            else if (v <= 12) moyennes++;
            else bonnes++;
        }
        return new int[]{ mauvaises, moyennes, bonnes };
    }

    /**
     * Moyenne des notes par matière.
     * Utilisé pour le BarChart "Mes notes par matière".
     * Retourne une liste de tableaux [nomMatiere, moyenne].
     */
    public List<Object[]> getMoyenneParMatiere() {
        List<Note> notes = getNotes();
        Map<String, List<Double>> parMatiere = new HashMap<>();

        for (Note n : notes) {
            String nomMatiere = (n.getMatiere() != null)
                ? n.getMatiere().getNom()
                : "Matière " + n.getId_matiere();

            parMatiere.computeIfAbsent(nomMatiere, k -> new ArrayList<>())
                      .add(n.getNote());
        }

        List<Object[]> result = new ArrayList<>();
        for (Map.Entry<String, List<Double>> entry : parMatiere.entrySet()) {
            double moyenne = entry.getValue().stream()
                .mapToDouble(Double::doubleValue).average().orElse(0.0);
            result.add(new Object[]{ entry.getKey(), moyenne });
        }
        return result;
    }
}
