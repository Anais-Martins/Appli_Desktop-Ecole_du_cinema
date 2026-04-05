package app.util;

import javax.net.ssl.*;
import java.security.cert.X509Certificate;

/**
 * Désactive la vérification SSL pour les certificats auto-signés.
 * À appeler UNE SEULE FOIS au démarrage de l'application (dans Main.java).
 *
 * ⚠️ Uniquement pour le développement en local — jamais en production.
 */
public class SSLUtil {

    public static void disableSSLVerification() throws Exception {

        // TrustManager qui accepte tous les certificats sans vérification
        TrustManager[] trustAllCerts = new TrustManager[]{
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() { return null; }
                public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                public void checkServerTrusted(X509Certificate[] certs, String authType) {}
            }
        };

        // Initialiser le contexte SSL avec ce TrustManager
        SSLContext sc = SSLContext.getInstance("TLS");
        sc.init(null, trustAllCerts, new java.security.SecureRandom());
        HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

        // Désactiver la vérification du nom d'hôte
        HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
    }
}
