package app.service;

import app.model.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Service de statistiques pour le dashboard Admin.
 *
 * Appels API utilisés :
 *   GET /api/apprenant?limit=1000     → tous les apprenants
 *   GET /api/formateur?limit=1000     → tous les formateurs
 *   GET /api/formation                → toutes les formations
 *   GET /api/inscription?limit=1000   → toutes les inscriptions
 *   GET /api/presence?limit=1000      → toutes les présences
 */
public class StatAdminService {

    private final ApiService api = new ApiService();

    // ─── Récupération des données brutes ─────────────────────────────────────

    public List<Apprenant> getAllApprenants() {
        ApiService.ApprenantResponse resp = api.get(
            "/api/apprenant?limit=1000", ApiService.ApprenantResponse.class
        );
        return resp != null && resp.getApprenants() != null
            ? resp.getApprenants() : new ArrayList<>();
    }

    public List<Formateur> getAllFormateurs() {
        ApiService.FormateurResponse resp = api.get(
            "/api/formateur?limit=1000", ApiService.FormateurResponse.class
        );
        return resp != null && resp.getFormateur() != null
            ? resp.getFormateur() : new ArrayList<>();
    }

    public List<Formation> getAllFormations() {
        // GET /api/formation retourne directement un tableau JSON
        com.google.gson.reflect.TypeToken<List<Formation>> token =
            new com.google.gson.reflect.TypeToken<List<Formation>>(){};
        List<Formation> formations = api.get("/api/formation", token.getType());
        return formations != null ? formations : new ArrayList<>();
    }

    public List<Inscription> getAllInscriptions() {
        ApiService.InscriptionResponse resp = api.get(
            "/api/inscription?limit=1000", ApiService.InscriptionResponse.class
        );
        return resp != null && resp.getInscription() != null
            ? resp.getInscription() : new ArrayList<>();
    }

    public List<Presence> getAllPresences() {
        ApiService.PresenceResponse resp = api.get(
            "/api/presence?limit=1000", ApiService.PresenceResponse.class
        );
        return resp != null && resp.getPresence() != null
            ? resp.getPresence() : new ArrayList<>();
    }

    // ─── Statistiques calculées ───────────────────────────────────────────────

    /** Nombre total d'apprenants inscrits. */
    public int getNbApprenants() {
        return getAllApprenants().size();
    }

    /** Nombre total de formateurs. */
    public int getNbFormateurs() {
        return getAllFormateurs().size();
    }

    /** Nombre total de formations. */
    public int getNbFormations() {
        return getAllFormations().size();
    }

    /** Nombre total d'inscriptions. */
    public int getNbInscriptions() {
        return getAllInscriptions().size();
    }

    /**
     * Taux de présence global en pourcentage.
     * présences enregistrées (presence == 1) / total présences * 100
     */
    public double getTauxPresenceGlobal() {
        List<Presence> presences = getAllPresences();
        if (presences.isEmpty()) return 0.0;
        long nbPresents = presences.stream().filter(Presence::isPresent).count();
        return (double) nbPresents / presences.size() * 100;
    }

    /**
     * Retourne pour chaque formation le nombre d'apprenants inscrits.
     * Utilisé pour le BarChart "Inscrits par formation".
     * Retourne une liste de tableaux [nomFormation, nbInscrits].
     */
    public List<Object[]> getInscriptionsParFormation() {
        List<Formation> formations = getAllFormations();
        List<Inscription> inscriptions = getAllInscriptions();
        List<Object[]> result = new ArrayList<>();

        for (Formation f : formations) {
            long count = inscriptions.stream()
                .filter(i -> i.getId_formation() == f.getId_formation())
                .count();
            result.add(new Object[]{ f.getNom(), (int) count });
        }
        return result;
    }
}
