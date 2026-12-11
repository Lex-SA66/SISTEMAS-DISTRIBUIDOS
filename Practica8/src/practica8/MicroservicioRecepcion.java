/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica8;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.Executors;

/**
 *
 * @author alexs
 */

public class MicroservicioRecepcion {
    public static void main(String[] args) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
            server.createContext("/api/barberia", new GatewayHandler());
            server.setExecutor(Executors.newCachedThreadPool());
            server.start();
            System.out.println("[GATEWAY] Microservicio de Recepcion iniciado en http://127.0.0.1:8080");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class GatewayHandler implements HttpHandler {
        private static int contadorClientes = 1;
        private final HttpClient httpClient = HttpClient.newHttpClient();

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Configuración CORS
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String idCliente = "Cliente-" + contadorClientes++;
            System.out.println("[GATEWAY] Recibiendo peticion de la PWA para: " + idCliente);

            try {
                // 1. Consultar al Microservicio Sala de Espera (Puerto 8081)
                HttpRequest reqIngreso = HttpRequest.newBuilder(URI.create("http://127.0.0.1:8081/ingresar")).POST(HttpRequest.BodyPublishers.noBody()).build();
                HttpResponse<String> resIngreso = httpClient.send(reqIngreso, HttpResponse.BodyHandlers.ofString());

                if (resIngreso.statusCode() == 503) {
                    System.out.println("[GATEWAY] Sala llena. Rechazando a " + idCliente);
                    String json = "{\n  \"status\": \"error\",\n  \"mensaje\": \"La barberia esta llena por el momento. Regrese mas tarde.\"\n}";
                    enviarRespuesta(exchange, 503, json);
                    return;
                }

                // 2. Enviar al Microservicio Barbero (Puerto 8082)
                System.out.println("[GATEWAY] Trasladando a " + idCliente + " al Microservicio Barbero...");
                HttpRequest reqCortar = HttpRequest.newBuilder(URI.create("http://127.0.0.1:8082/cortar?id=" + idCliente)).POST(HttpRequest.BodyPublishers.noBody()).build();
                HttpResponse<String> resCortar = httpClient.send(reqCortar, HttpResponse.BodyHandlers.ofString());
                String ticketOS = resCortar.body();

                // 3. Notificar Salida a la Sala de Espera (Puerto 8081)
                HttpRequest reqSalir = HttpRequest.newBuilder(URI.create("http://127.0.0.1:8081/salir")).POST(HttpRequest.BodyPublishers.noBody()).build();
                httpClient.send(reqSalir, HttpResponse.BodyHandlers.discarding());

                // 4. Responder a la PWA
                System.out.println("[GATEWAY] Transaccion completada para " + idCliente + ". Enviando JSON a PWA.");
                String json = "{\n" +
                              "  \"status\": \"exito\",\n" +
                              "  \"cliente\": \"" + idCliente + "\",\n" +
                              "  \"servicio\": \"Corte Microservicios\",\n" +
                              "  \"costo\": \"$150 MXN\",\n" +
                              "  \"ticket\": \"" + ticketOS + "\"\n" +
                              "}";
                enviarRespuesta(exchange, 200, json);

            } catch (InterruptedException e) {
                enviarRespuesta(exchange, 500, "{\"error\": \"Error de orquestacion\"}");
            }
        }

        private void enviarRespuesta(HttpExchange exchange, int statusCode, String json) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            byte[] bytes = json.getBytes();
            exchange.sendResponseHeaders(statusCode, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }
}