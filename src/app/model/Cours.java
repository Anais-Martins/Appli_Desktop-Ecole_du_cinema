package app.model;

/**
 * Modèle représentant un cours.
 * Correspond à la table COURS en base :
 *   id_cours, date, horaire_debut, horaire_fin, id_matiere
 *
 * Endpoints utilisés :
 *   GET /api/formateur/:id/cours  → cours d'un formateur (avec matiere incluse)
 */
public class Cours {

    private int    id_cours;
    private String date;           // "YYYY-MM-DD"
    private String horaire_debut;  // "HH:MM:SS"
    private String horaire_fin;    // "HH:MM:SS"
    private int    id_matiere;

    // Objet matière inclus dans la réponse API (via include Sequelize)
    private MatiereRef matiere;

    // ─── Getters ────────────────────────────────────────────

    public int    getId_cours()      { return id_cours; }
    public String getDate()          { return date; }
    public String getHoraire_debut() { return horaire_debut; }
    public String getHoraire_fin()   { return horaire_fin; }
    public int    getId_matiere()    { return id_matiere; }
    public MatiereRef getMatiere()   { return matiere; }

    // ─── Setters ────────────────────────────────────────────

    public void setId_cours(int id_cours)           { this.id_cours = id_cours; }
    public void setDate(String date)                 { this.date = date; }
    public void setHoraire_debut(String h)           { this.horaire_debut = h; }
    public void setHoraire_fin(String h)             { this.horaire_fin = h; }
    public void setId_matiere(int id_matiere)        { this.id_matiere = id_matiere; }
    public void setMatiere(MatiereRef matiere)       { this.matiere = matiere; }

    // ─── Helper ─────────────────────────────────────────────

    /**
     * Retourne l'horaire formaté "08:00 – 10:00".
     */
    public String getHoraireFormate() {
        String debut = horaire_debut != null && horaire_debut.length() >= 5
            ? horaire_debut.substring(0, 5) : horaire_debut;
        String fin = horaire_fin != null && horaire_fin.length() >= 5
            ? horaire_fin.substring(0, 5) : horaire_fin;
        return debut + " – " + fin;
    }

    /**
     * Retourne la date courte "DD/MM/YYYY" depuis "YYYY-MM-DDTHH:MM:SSZ".
     */
    public String getDateCourte() {
        if (date == null || date.length() < 10) return date;
        String d = date.substring(0, 10); // "YYYY-MM-DD"
        String[] parts = d.split("-");
        if (parts.length == 3) return parts[2] + "/" + parts[1] + "/" + parts[0];
        return d;
    }

    // ─── Classe interne MatiereRef ───────────────────────────

    public static class MatiereRef {
        private int    id_matiere;
        private String nom;

        public int    getId_matiere() { return id_matiere; }
        public String getNom()        { return nom; }
        public void   setId_matiere(int id_matiere) { this.id_matiere = id_matiere; }
        public void   setNom(String nom) { this.nom = nom; }
    }
}
