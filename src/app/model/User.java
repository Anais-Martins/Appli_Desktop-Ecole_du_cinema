package app.model;

/**
 * Modèle représentant l'utilisateur connecté.
 * Correspond à la réponse JSON du endpoint POST /api/login :
 * {
 *   "success": true,
 *   "token": "...",
 *   "user": {
 *     "id_user": 1,
 *     "username": "admin",
 *     "role": "admin",       // "admin" | "formateur" | "apprenant"
 *     "id_apprenant": null,  // rempli si role == "apprenant"
 *     "id_formateur": null   // rempli si role == "formateur"
 *   }
 * }
 */
public class User {

    private int id_user;
    private String username;
    private String role;

    // Rempli par l'API seulement si role == "apprenant"
    private Integer id_apprenant;

    // Rempli par l'API seulement si role == "formateur"
    private Integer id_formateur;

    // ─── Getters ────────────────────────────────────────────

    public int getId_user() {
        return id_user;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    /**
     * Retourne l'id_apprenant si l'utilisateur est un apprenant, sinon null.
     */
    public Integer getId_apprenant() {
        return id_apprenant;
    }

    /**
     * Retourne l'id_formateur si l'utilisateur est un formateur, sinon null.
     */
    public Integer getId_formateur() {
        return id_formateur;
    }

    // ─── Helpers ────────────────────────────────────────────

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }

    public boolean isFormateur() {
        return "formateur".equalsIgnoreCase(role);
    }

    public boolean isApprenant() {
        return "apprenant".equalsIgnoreCase(role);
    }
}
