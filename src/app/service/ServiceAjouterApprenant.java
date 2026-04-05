package app.service;

import java.net.URI;      //adresse web (URL) à laquelle on envoie la requête HTTP.
import java.net.http.HttpClient;  //classe Java standard pour envoyer des requêtes HTTP et recevoir des réponses.
import java.net.http.HttpRequest; //la requête HTTP à envoyer
import java.net.http.HttpResponse;  //la réponse HTTP reçue du serveur.

import com.fasterxml.jackson.databind.ObjectMapper;

import app.model.Apprenant;

public class ServiceAjouterApprenant {

    private static final String URL_API = "http://localhost:3001/api/apprenant";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ServiceAjouterApprenant() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    
    public void AjouterApprenant(Apprenant apprenant) throws Exception {
 
        // Convertir l'objet en JSON
        String json = objectMapper.writeValueAsString(apprenant);
 
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_API))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
 
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
 
        System.out.println("Réponse serveur : " + response.body());
    }
}

