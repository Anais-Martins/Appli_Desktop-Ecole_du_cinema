package app.model;

/**
 * Modèle représentant un apprenant.
 * Correspond à la table APPRENANT en base.
 *
 * ATTENTION : ce fichier remplace app.model.Apprenant.
 * Il est dans le package "model" pour être cohérent
 * avec le reste du projet 2 (LoginController, SessionUser...).
 *
 * Endpoint utilisé :
 *   GET /api/apprenant       → liste paginée
 *   GET /api/apprenant/:id   → un apprenant
 */
public class Apprenant {

    private int id_apprenant;
    private String prenom;
    private String nom;
    private String email;
    private String telephone;
    private String info_complementaires;

    // Constructeur vide (obligatoire pour Gson)
    public Apprenant() {}

    // ─── Getters ────────────────────────────────────────────

    public int getId_apprenant() { return id_apprenant; }
    public String getPrenom() { return prenom; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getTelephone() { return telephone; }
    public String getInfo_complementaires() { return info_complementaires; }

    // ─── Setters ────────────────────────────────────────────

    public void setId_apprenant(int id_apprenant) { this.id_apprenant = id_apprenant; }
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
