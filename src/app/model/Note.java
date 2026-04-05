package app.model;

/**
 * Modèle représentant une note.
 * Correspond à la table NOTE en base :
 *   id_note, note (int), date, type_eval, id_matiere, id_apprenant
 *
 * Endpoint utilisé :
 *   GET /api/apprenant/:id/notes  → liste des notes d'un apprenant (avec matiere incluse)
 *   GET /api/formateur/:id/notes  → liste des notes données par un formateur
 */
public class Note {

    private int id_note;
    private double note;       // valeur de la note (ex: 14.5)
    private String date;       // format "YYYY-MM-DD"
    private String type_eval;  // ex: "controle", "examen", "projet"
    private int id_matiere;
    private int id_apprenant;

    // Objet matière inclus dans la réponse API (via include Sequelize)
    private Matiere matiere;

    // ─── Getters ────────────────────────────────────────────

    public int getId_note() { return id_note; }
    public double getNote() { return note; }
    public String getDate() { return date; }
    public String getType_eval() { return type_eval; }
    public int getId_matiere() { return id_matiere; }
    public int getId_apprenant() { return id_apprenant; }
    public Matiere getMatiere() { return matiere; }

    // ─── Setters ────────────────────────────────────────────

    public void setId_note(int id_note) { this.id_note = id_note; }
    public void setNote(double note) { this.note = note; }
    public void setDate(String date) { this.date = date; }
    public void setType_eval(String type_eval) { this.type_eval = type_eval; }
    public void setId_matiere(int id_matiere) { this.id_matiere = id_matiere; }
    public void setId_apprenant(int id_apprenant) { this.id_apprenant = id_apprenant; }
    public void setMatiere(Matiere matiere) { this.matiere = matiere; }

    // ─── Classe interne Matiere ──────────────────────────────
    // Représente l'objet { "id_matiere": 1, "nom": "Réalisation" }
    // inclus dans la réponse API

    public static class Matiere {
        private int id_matiere;
        private String nom;

        public int getId_matiere() { return id_matiere; }
        public String getNom() { return nom; }
        public void setId_matiere(int id_matiere) { this.id_matiere = id_matiere; }
        public void setNom(String nom) { this.nom = nom; }
    }
}
