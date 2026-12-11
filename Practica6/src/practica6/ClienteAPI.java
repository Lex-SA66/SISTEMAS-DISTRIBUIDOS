/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica6;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 *
 * @author alexs
 */

public class ClienteAPI {
    public static void main(String[] args) {
        System.out.println("------------ CLIENTE ------------");
        System.out.println("Solicitando un corte de cabello por la aplicacion web...\n");

        try {
            HttpClient client = HttpClient.newHttpClient();
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://127.0.0.1:8080/api/barberia"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("--- RESPUESTA DE LA BARBERIA (JSON) ---");
            System.out.println("Codigo HTTP: " + response.statusCode() + "\n");
            System.out.println(response.body());
            System.out.println("\n-----------------------------------------------");

        } catch (Exception e) {
            System.out.println("Error de red HTTP: " + e.getMessage());
        }
    }
}