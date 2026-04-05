package app.model;

/**
 * Modèle représentant une inscription d'un apprenant à une formation.
 * Correspond à la table INSCRIPTION en base :
 *   id_inscription, date, id_formation, id_apprenant
 *
 * Endpoint utilisé :
 *   GET /api/inscriptions → toutes les inscriptions (admin)
 *   GET /api/apprenant/:id/formations → formations d'un apprenant
 */
public class Inscription {

    private int id_inscription;
    private String date;        // date d'inscription, format "YYYY-MM-DD"
    private int id_formation;
    private int id_apprenant;

    // Objets inclus dans certaines réponses API (via include Sequelize)
    private Apprenant apprenant;
    private Formation formation;

    // ─── Getters ────────────────────────────────────────────

    public int getId_inscription() { return id_inscription; }
    public String getDate() { return date; }
    public int getId_formation() { return id_formation; }
    public int getId_apprenant() { return id_apprenant; }
    public Apprenant getApprenant() { return apprenant; }
    public Formation getFormation() { return formation; }

    // ─── Setters ────────────────────────────────────────────

    public void setId_inscription(int id_inscription) { this.id_inscription = id_inscription; }
    public void setDate(String date) { this.date = date; }
    public void setId_formation(int id_formation) { this.id_formation = id_formation; }
    public void setId_apprenant(int id_apprenant) { this.id_apprenant = id_apprenant; }
    public void setApprenant(Apprenant apprenant) { this.apprenant = apprenant; }
    public void setFormation(Formation formation) { this.formation = formation; }

    // ─── Classes internes (objets imbriqués dans la réponse API) ─────────────

    public static class Apprenant {
        private int id_apprenant;
        private String nom;
        private String prenom;

        public int getId_apprenant() { return id_apprenant; }
        public String getNom() { return nom; }
        public String getPrenom() { return prenom; }
        public void setId_apprenant(int id_apprenant) { this.id_apprenant = id_apprenant; }
        public void setNom(String nom) { this.nom = nom; }
        public void setPrenom(String prenom) { this.prenom = prenom; }
    }

    public static class Formation {
        private int id_formation;
        private String nom;

        public int getId_formation() { return id_formation; }
        public String getNom() { return nom; }
        public void setId_formation(int id_formation) { this.id_formation = id_formation; }
        public void setNom(String nom) { this.nom = nom; }
    }
}
