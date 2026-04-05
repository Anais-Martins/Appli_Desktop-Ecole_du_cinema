package app.model;

/**
 * Modèle représentant une formation (ex: "BTS SIO", "Licence Cinéma").
 * Correspond à la table FORMATION en base :
 *   id_formation, nom, description
 *
 * Endpoint utilisé :
 *   GET /api/formations → liste de toutes les formations
 *   GET /api/formations/:id → une formation
 */
public class Formation {

    private int id_formation;
    private String nom;
    private String description;

    // ─── Getters ────────────────────────────────────────────

    public int getId_formation() { return id_formation; }
    public String getNom() { return nom; }
    public String getDescription() { return description; }

    // ─── Setters ────────────────────────────────────────────

    public void setId_formation(int id_formation) { this.id_formation = id_formation; }
    public void setNom(String nom) { this.nom = nom; }
    public void setDescription(String description) { this.description = description; }
}
