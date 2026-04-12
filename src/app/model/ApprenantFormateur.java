package app.model;

/**
 * Modèle représentant un apprenant tel que renvoyé par
 *   GET /api/formateur/:id/apprenants
 *
 * Réponse JSON attendue :
 * {
 *   "id_apprenant": 3,
 *   "prenom": "Alice",
 *   "nom": "Martin",
 *   "email": "alice@email.com",
 *   "formation": { "id_formation": 1, "nom": "Réalisation" },
 *   "avis": { "id_avis": 2, "contenu": "Très bonne formation !" }  // null si pas d'avis
 * }
 */
public class ApprenantFormateur {

    private int    id_apprenant;
    private String prenom;
    private String nom;
    private String email;

    private FormationRef formation;
    private AvisRef      avis;

    // ─── Getters ────────────────────────────────────────────

    public int    getId_apprenant() { return id_apprenant; }
    public String getPrenom()       { return prenom; }
    public String getNom()          { return nom; }
    public String getEmail()        { return email; }
    public FormationRef getFormation() { return formation; }
    public AvisRef      getAvis()      { return avis; }

    // ─── Helpers ────────────────────────────────────────────

    public String getNomComplet() { return prenom + " " + nom; }
    public boolean hasAvis()      { return avis != null; }

    // ─── Classes internes ────────────────────────────────────

    public static class FormationRef {
        private int    id_formation;
        private String nom;

        public int    getId_formation() { return id_formation; }
        public String getNom()          { return nom; }
        public void   setId_formation(int id_formation) { this.id_formation = id_formation; }
        public void   setNom(String nom) { this.nom = nom; }
    }

    public static class AvisRef {
        private int    id_avis;
        private String contenu;

        public int    getId_avis() { return id_avis; }
        public String getContenu() { return contenu; }
        public void   setId_avis(int id_avis) { this.id_avis = id_avis; }
        public void   setContenu(String contenu) { this.contenu = contenu; }
    }
}
