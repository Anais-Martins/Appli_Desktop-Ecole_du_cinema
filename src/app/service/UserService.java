package app.service;

import com.google.gson.Gson;
import app.model.LoginResponse;

import java.io.OutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class UserService {

    private final String LOGIN_URL = "https://localhost:3001/api/login";
    private final Gson gson = new Gson();

    public LoginResponse login(String username, String password) {

        try {
            URL url = new URL(LOGIN_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String json = gson.toJson(new Credentials(username, password));
            OutputStream os = conn.getOutputStream();
            os.write(json.getBytes());
            os.flush();
            os.close();

            if (conn.getResponseCode() == 200) {
                InputStreamReader reader = new InputStreamReader(conn.getInputStream());
                return gson.fromJson(reader, LoginResponse.class);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    static class Credentials {
        String username;
        String mot_de_passe;  // ⚠️ l'API Node.js attend "mot_de_passe", pas "password"

        Credentials(String u, String p) {
            username = u;
            mot_de_passe = p;
        }
    }
}
