package app.service;

import app.model.Cours;
import app.model.ApprenantFormateur;
import app.model.Note;
import app.model.Presence;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.*;

/**
 * Service de statistiques pour le dashboard Formateur.
 *
 * Endpoints consommés (Projet 1 — localhost:3001) :
 *   GET /api/formateur/:id/cours        → liste des cours du formateur
 *   GET /api/formateur/:id/apprenants   → liste des apprenants avec avis
 *   GET /api/formateur/:id/notes        → toutes les notes données par le formateur
 *   GET /api/apprenant/:id/notes        → toutes les notes d'un apprenant (pour cohérence)
 *   GET /api/apprenant/:id/presences    → présences d'un apprenant (pour cohérence)
 */
public class StatFormateurService {

    private final int        idFormateur;
    private final ApiService api = new ApiService();

    // ─── Cache local ────────────────────────────────────────────────────────
    private List<Cours>               coursList      = null;
    private List<ApprenantFormateur>  apprenantsList = null;
    private List<Note>                notesList      = null;

    public StatFormateurService(int idFormateur) {
        this.idFormateur = idFormateur;
    }

    // =========================================================================
    // 1. COURS DU FORMATEUR
    // =========================================================================

    public List<Cours> getCours() {
        if (coursList != null) return coursList;
        Type listType = new TypeToken<List<Cours>>() {}.getType();
        coursList = api.get("/api/formateur/" + idFormateur + "/cours", listType);
        if (coursList == null) coursList = new ArrayList<>();
        return coursList;
    }

    public int getNombreCours() {
        return getCours().size();
    }

    public int getNombreMatieres() {
        Set<Integer> ids = new HashSet<>();
        for (Cours c : getCours()) ids.add(c.getId_matiere());
        return ids.size();
    }

    // =========================================================================
    // 2. APPRENANTS DU FORMATEUR
    // =========================================================================

    public List<ApprenantFormateur> getApprenants() {
        if (apprenantsList != null) return apprenantsList;
        Type listType = new TypeToken<List<ApprenantFormateur>>() {}.getType();
        apprenantsList = api.get("/api/formateur/" + idFormateur + "/apprenants", listType);
        if (apprenantsList == null) apprenantsList = new ArrayList<>();
        return apprenantsList;
    }

    public int getNombreApprenants() {
        Set<Integer> ids = new HashSet<>();
        for (ApprenantFormateur a : getApprenants()) ids.add(a.getId_apprenant());
        return ids.size();
    }

    public int getNombreAvis() {
        int count = 0;
        for (ApprenantFormateur a : getApprenants()) {
            if (a.getAvis() != null) count++;
        }
        return count;
    }

    // =========================================================================
    // 3. NOTES DU FORMATEUR
    // =========================================================================

    public List<Note> getNotes() {
        if (notesList != null) return notesList;
        Type listType = new TypeToken<List<Note>>() {}.getType();
        notesList = api.get("/api/formateur/" + idFormateur + "/notes", listType);
        if (notesList == null) notesList = new ArrayList<>();
        return notesList;
    }

    /**
     * Moyenne d'un apprenant calculée depuis son propre endpoint
     * (même source que le dashboard apprenant → cohérence garantie).
     */
    public double getMoyenneApprenant(int idApprenant) {
        Type listType = new TypeToken<List<Note>>() {}.getType();
        List<Note> notes = api.get("/api/apprenant/" + idApprenant + "/notes", listType);
        if (notes == null || notes.isEmpty()) return -1;
        double sum = 0;
        for (Note n : notes) sum += n.getNote();
        return sum / notes.size();
    }

    public double getMoyennePromotion() {
        List<Note> all = getNotes();
        if (all.isEmpty()) return -1;
        double sum = 0;
        for (Note n : all) sum += n.getNote();
        return sum / all.size();
    }

    // =========================================================================
    // 4. PRÉSENCES D'UN APPRENANT
    // =========================================================================

    /**
     * Taux de présence d'un apprenant calculé sur toutes ses présences
     * (même logique que le dashboard apprenant → cohérence garantie).
     */
    public double getTauxPresenceApprenant(int idApprenant) {
        Type listType = new TypeToken<List<Presence>>() {}.getType();
        List<Presence> presences = api.get("/api/apprenant/" + idApprenant + "/presences", listType);
        if (presences == null || presences.isEmpty()) return -1;
        long present = 0;
        for (Presence p : presences) {
            if (p.isPresent()) present++;
        }
        return (present * 100.0) / presences.size();
    }

    // =========================================================================
    // 5. STATISTIQUES GRAPHIQUES
    // =========================================================================

    public int[] getRepartitionNotesPromotion() {
        int[] rep = {0, 0, 0};
        for (Note n : getNotes()) {
            double val = n.getNote();
            if      (val < 8)   rep[0]++;
            else if (val <= 12) rep[1]++;
            else                rep[2]++;
        }
        return rep;
    }

    public List<Object[]> getMoyenneParMatiere() {
        Map<Integer, double[]> sommes = new LinkedHashMap<>();
        Map<Integer, String>   noms   = new LinkedHashMap<>();

        for (Note n : getNotes()) {
            int idM = n.getId_matiere();
            if (!sommes.containsKey(idM)) {
                sommes.put(idM, new double[]{0, 0});
                String nomMat = (n.getMatiere() != null) ? n.getMatiere().getNom() : "Matière " + idM;
                noms.put(idM, nomMat);
            }
            sommes.get(idM)[0] += n.getNote();
            sommes.get(idM)[1]++;
        }

        List<Object[]> result = new ArrayList<>();
        for (Map.Entry<Integer, double[]> entry : sommes.entrySet()) {
            double moy = entry.getValue()[1] > 0
                ? entry.getValue()[0] / entry.getValue()[1] : 0;
            result.add(new Object[]{noms.get(entry.getKey()), moy});
        }
        return result;
    }
}
