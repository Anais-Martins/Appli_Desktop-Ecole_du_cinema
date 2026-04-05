package app.service;

import java.net.URI;      //adresse web (URL) à laquelle on envoie la requête HTTP.
import java.net.http.HttpClient;  //classe Java standard pour envoyer des requêtes HTTP et recevoir des réponses.
import java.net.http.HttpRequest; //la requête HTTP à envoyer
import java.net.http.HttpResponse;  //la réponse HTTP reçue du serveur.
import java.util.List;   // List en Java, pour stocker la liste des formateurs


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.model.Formateur;

public class ServiceAfficherFormateur {

    private static final String URL_API = "http://localhost:3001/api/formateur";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ServiceAfficherFormateur() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public List<Formateur> getAllFormateurs() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(URL_API))
            .GET()
            .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // Lire le JSON à partir du corps de la réponse
        JsonNode rootNode = objectMapper.readTree(response.body());
 
        // Extraire le tableau "formateurs"
        JsonNode formateursNode = rootNode.get("formateur");
 
        // Convertir en List<Formateur>
        return objectMapper.convertValue(formateursNode, new TypeReference<List<Formateur>>() {});

        // Convertir le JSON en List<Formateur>
        //List<Formateur> formateurs = objectMapper.readValue(response.body(), new TypeReference<List<Formateur>>() {});

       // return formateurs;
    }
}

