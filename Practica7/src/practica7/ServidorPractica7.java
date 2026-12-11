/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica7;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 *
 * @author alexs
 */

public class ServidorPractica7 {
    public static void main(String[] args) {
        try {
            System.out.println("------------ SERVIDOR DE LA BARBERIA ------------");
            AdministradorBarberia admin = new AdministradorBarberia();
            
            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
            server.createContext("/api/barberia", new BarberiaHandler(admin));
            server.setExecutor(Executors.newCachedThreadPool());
            server.start();
            
            System.out.println("API REST de la Barberia Desplegada.");
            System.out.println("Endpoint expuesto en: http://127.0.0.1:8080/api/barberia\n");
            
        } catch (IOException e) {
            System.out.println("Error al iniciar el servidor HTTP: " + e.getMessage());
        }
    }

    static class BarberiaHandler implements HttpHandler {
        private final AdministradorBarberia admin;
        private static int contadorClientesGenerales = 1;

        public BarberiaHandler(AdministradorBarberia admin) {
            this.admin = admin;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Configuración CORS para la PWA
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                enviarRespuesta(exchange, 405, "{\n  \"error\": \"Metodo no permitido. Use POST.\"\n}");
                return;
            }

            String idCliente = "Cliente-" + contadorClientesGenerales++;

            try {
                ClienteSolicitud resultado = admin.procesarPeticionWeb(idCliente);

                if (resultado.isRechazado()) {
                    String json = "{\n  \"status\": \"error\",\n  \"mensaje\": \"La barberia esta llena por el momento. Regrese mas tarde.\"\n}";
                    enviarRespuesta(exchange, 503, json);
                } else {
                    String json = "{\n" +
                                  "  \"status\": \"exito\",\n" +
                                  "  \"cliente\": \"" + idCliente + "\",\n" +
                                  "  \"servicio\": \"Corte de cabello clasico\",\n" +
                                  "  \"costo\": \"$150 MXN\",\n" +
                                  "  \"ticket\": \"" + resultado.getResultado() + "\"\n" +
                                  "}";
                    enviarRespuesta(exchange, 200, json);
                }
            } catch (InterruptedException e) {
                enviarRespuesta(exchange, 500, "{\n  \"error\": \"Fallo interno del servidor.\"\n}");
            }
        }

        private void enviarRespuesta(HttpExchange exchange, int statusCode, String jsonResponse) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            byte[] bytes = jsonResponse.getBytes();
            exchange.sendResponseHeaders(statusCode, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }
}