package app.model;

/**
 * Modèle représentant un formateur.
 * Correspond à la table FORMATEUR en base.
 *
 * ATTENTION : ce fichier remplace app.model.Formateur.
 * Il est dans le package "model" pour être cohérent
 * avec le reste du projet 2.
 *
 * Endpoint utilisé :
 *   GET /api/formateur       → liste paginée
 *   GET /api/formateur/:id   → un formateur
 */
public class Formateur {

    private int id_formateur;
    private String prenom;
    private String nom;
    private String email;
    private String telephone;
    private String info_complementaires;

    // Constructeur vide (obligatoire pour Gson)
    public Formateur() {}

    // ─── Getters ────────────────────────────────────────────

    public int getId_formateur() { return id_formateur; }
    public String getPrenom() { return prenom; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getTelephone() { return telephone; }
    public String getInfo_complementaires() { return info_complementaires; }

    // ─── Setters ────────────────────────────────────────────

    public void setId_formateur(int id_formateur) { this.id_formateur = id_formateur; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setNom(String nom) { this.nom = nom; }
    public void setEmail(String email) { this.email = email; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setInfo_complementaires(String info_complementaires) {
        this.info_complementaires = info_complementaires;
    }

    // ─── Helper ─────────────────────────────────────────────

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
