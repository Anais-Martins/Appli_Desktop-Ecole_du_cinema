package app.model;

/**
 * Modèle représentant une présence à un cours.
 * Correspond à la table PRESENCE en base :
 *   id_presence, presence (tinyint 0/1), id_cours, id_apprenant
 *
 * Endpoints utilisés :
 *   GET /api/apprenant/:id/presences  → présences d'un apprenant
 *   GET /api/presences                → toutes les présences (admin)
 *
 * Note : le champ "presence" en BDD est un tinyint(1) — booléen.
 *   1 = présent, 0 = absent.
 * L'API le renvoie sous forme d'entier (1 ou 0).
 * On utilise donc un int, et isPresent() teste == 1.
 */
public class Presence {

    private int id_presence;

    // true = présent, false = absent (booléen JSON renvoyé par l'API)
    private boolean presence;

    private int id_cours;
    private int id_apprenant;

    // Objet cours inclus dans certaines réponses API
    private Cours cours;

    // ─── Getters ────────────────────────────────────────────

    public int getId_presence() { return id_presence; }
    public boolean getPresence() { return presence; }
    public int getId_cours() { return id_cours; }
    public int getId_apprenant() { return id_apprenant; }
    public Cours getCours() { return cours; }

    /**
     * Helper : retourne true si l'apprenant était présent (presence == 1).
     */
    public boolean isPresent() {
        return presence;
    }

    // ─── Setters ────────────────────────────────────────────

    public void setId_presence(int id_presence) { this.id_presence = id_presence; }
    public void setPresence(boolean presence) { this.presence = presence; }
    public void setId_cours(int id_cours) { this.id_cours = id_cours; }
    public void setId_apprenant(int id_apprenant) { this.id_apprenant = id_apprenant; }
    public void setCours(Cours cours) { this.cours = cours; }

    // ─── Classe interne Cours ────────────────────────────────

    public static class Cours {
        private int id_cours;
        private String date;

        public int getId_cours() { return id_cours; }
        public String getDate() { return date; }
        public void setId_cours(int id_cours) { this.id_cours = id_cours; }
        public void setDate(String date) { this.date = date; }
    }
}
