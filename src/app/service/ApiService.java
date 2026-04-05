package app.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import app.util.SessionUser;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Service HTTP générique utilisé par tous les dashboards.
 *
 * Il gère automatiquement :
 *   - l'URL de base de l'API
 *   - l'ajout du token JWT dans le header Authorization
 *   - la désérialisation JSON → objet Java via Gson
 *
 * Utilisation :
 *   ApiService api = new ApiService();
 *
 *   // Récupérer un objet simple
 *   MyModel obj = api.get("/api/monendpoint", MyModel.class);
 *
 *   // Récupérer une liste
 *   Type listType = new TypeToken<List<MyModel>>(){}.getType();
 *   List<MyModel> liste = api.get("/api/monendpoint", listType);
 *
 *   // Récupérer un nœud JSON brut (quand la réponse est enveloppée)
 *   JsonWrapper wrapper = api.get("/api/apprenants", JsonWrapper.class);
 *   List<Apprenant> apprenants = wrapper.getApprenants();
 */
public class ApiService {

    // ⚠️ Changer cette URL si ton API tourne sur un autre port
    private static final String BASE_URL = "https://localhost:3001";

    private final Gson gson = new Gson();

    // ─── GET générique → désérialise en classe ────────────────────────────────

    /**
     * Envoie un GET authentifié et désérialise la réponse en objet du type donné.
     *
     * @param endpoint  ex: "/api/apprenant/5/notes"
     * @param classType ex: NoteResponse.class
     */
    public <T> T get(String endpoint, Class<T> classType) {
        return get(endpoint, (Type) classType);
    }

    /**
     * Surcharge pour les types génériques (ex: List<Note>).
     *
     * @param endpoint ex: "/api/formations"
     * @param type     ex: new TypeToken<List<Formation>>(){}.getType()
     */
    public <T> T get(String endpoint, Type type) {
        try {
            URL url = new URL(BASE_URL + endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Content-Type", "application/json");

            // Ajout du token JWT si l'utilisateur est connecté
            String token = SessionUser.getToken();
            if (token != null && !token.isEmpty()) {
                conn.setRequestProperty("Authorization", "Bearer " + token);
            }

            int statusCode = conn.getResponseCode();

            if (statusCode == 200) {
                InputStreamReader reader = new InputStreamReader(conn.getInputStream());
                return gson.fromJson(reader, type);
            } else {
                System.err.println("⚠️ ApiService GET " + endpoint + " → HTTP " + statusCode);
            }

        } catch (Exception e) {
            System.err.println("❌ ApiService erreur GET " + endpoint);
            e.printStackTrace();
        }

        return null;
    }

    // ─── Classes wrapper pour les réponses paginées de l'API ─────────────────
    // L'API Node.js enveloppe souvent les données dans un objet :
    // { "apprenants": [...], "pagination": {...} }
    // Ces classes internes permettent de les désérialiser proprement.

    /**
     * Wrapper pour GET /api/apprenant
     * Réponse : { "apprenants": [...], "pagination": {...} }
     */
    public static class ApprenantResponse {
        private java.util.List<app.model.Apprenant> apprenants;
        public java.util.List<app.model.Apprenant> getApprenants() { return apprenants; }
    }

    /**
     * Wrapper pour GET /api/formateur
     * Réponse : { "formateur": [...], "pagination": {...} }
     */
    public static class FormateurResponse {
        private java.util.List<app.model.Formateur> formateur;
        public java.util.List<app.model.Formateur> getFormateur() { return formateur; }
    }

    /**
     * Wrapper pour GET /api/inscriptions
     * Réponse : { "inscription": [...], "pagination": {...} }
     */
    public static class InscriptionResponse {
        private java.util.List<app.model.Inscription> inscription;
        public java.util.List<app.model.Inscription> getInscription() { return inscription; }
    }

    /**
     * Wrapper pour GET /api/notes
     * Réponse : { "note": [...], "pagination": {...} }
     */
    public static class NoteResponse {
        private java.util.List<app.model.Note> note;
        public java.util.List<app.model.Note> getNote() { return note; }
    }

    /**
     * Wrapper pour GET /api/presences
     * Réponse : { "presence": [...], "pagination": {...} }
     */
    public static class PresenceResponse {
        private java.util.List<app.model.Presence> presence;
        public java.util.List<app.model.Presence> getPresence() { return presence; }
    }
}
