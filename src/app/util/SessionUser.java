package app.util;

import app.model.User;

/**
 * Classe utilitaire statique qui stocke l'utilisateur connecté
 * et son token JWT pour toute la durée de la session.
 */
public class SessionUser {

    private static User currentUser;
    private static String token;

    // ─── User ────────────────────────────────────────────────

    public static void setUser(User user) {
        currentUser = user;
    }

    public static User getUser() {
        return currentUser;
    }

    // ─── Token JWT ───────────────────────────────────────────

    public static void setToken(String t) {
        token = t;
    }

    public static String getToken() {
        return token;
    }

    // ─── Helpers rapides ─────────────────────────────────────

    public static String getRole() {
        return currentUser != null ? currentUser.getRole() : null;
    }

    public static String getUsername() {
        return currentUser != null ? currentUser.getUsername() : null;
    }

    /**
     * Retourne l'id_apprenant si l'utilisateur connecté est un apprenant.
     */
    public static Integer getIdApprenant() {
        return currentUser != null ? currentUser.getId_apprenant() : null;
    }

    /**
     * Retourne l'id_formateur si l'utilisateur connecté est un formateur.
     */
    public static Integer getIdFormateur() {
        return currentUser != null ? currentUser.getId_formateur() : null;
    }

    /**
     * Vide la session (déconnexion).
     */
    public static void clear() {
        currentUser = null;
        token = null;
    }
}
