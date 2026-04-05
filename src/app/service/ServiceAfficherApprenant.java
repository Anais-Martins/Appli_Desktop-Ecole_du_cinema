package app.service;

import java.net.URI;      //adresse web (URL) à laquelle on envoie la requête HTTP.
import java.net.http.HttpClient;  //classe Java standard pour envoyer des requêtes HTTP et recevoir des réponses.
import java.net.http.HttpRequest; //la requête HTTP à envoyer
import java.net.http.HttpResponse;  //la réponse HTTP reçue du serveur.
import java.util.List;   // List en Java, pour stocker la liste des formateurs


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.model.Apprenant;

public class ServiceAfficherApprenant {

    private static final String URL_API = "http://localhost:3001/api/apprenant";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ServiceAfficherApprenant() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public List<Apprenant> getAllApprenants() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(URL_API))
            .GET()
            .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // Lire le JSON à partir du corps de la réponse
        JsonNode rootNode = objectMapper.readTree(response.body());
 
        // Extraire le tableau "apprenants"
        JsonNode apprenantsNode = rootNode.get("apprenants");
 
        // Convertir en List<Apprenant>
        return objectMapper.convertValue(apprenantsNode, new TypeReference<List<Apprenant>>() {});

        // Convertir le JSON en List<Apprenant>
        //List<Apprenant> apprenants = objectMapper.readValue(response.body(), new TypeReference<List<Apprenant>>() {});

       // return apprenants;
    }
}

