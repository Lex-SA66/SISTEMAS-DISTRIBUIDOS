/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica8;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 *
 * @author alexs
 */

public class MicroservicioSalaEspera {
    private static int ocupacionActual = 0;
    private static final int CAPACIDAD_MAXIMA = 3;
    private static final Object lock = new Object();

    public static void main(String[] args) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);
            server.createContext("/ingresar", new IngresoHandler());
            server.createContext("/salir", new SalidaHandler());
            server.setExecutor(Executors.newCachedThreadPool());
            server.start();
            System.out.println("[SALA ESPERA] Microservicio iniciado en http://127.0.0.1:8081");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class IngresoHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            synchronized (lock) {
                if (ocupacionActual >= CAPACIDAD_MAXIMA) {
                    System.out.println("[SALA ESPERA] Limite alcanzado (3/3). Retornando 503.");
                    exchange.sendResponseHeaders(503, -1);
                } else {
                    ocupacionActual++;
                    System.out.println("[SALA ESPERA] Cliente ingresado. Ocupacion: " + ocupacionActual + "/3");
                    exchange.sendResponseHeaders(200, -1);
                }
            }
        }
    }

    static class SalidaHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            synchronized (lock) {
                if (ocupacionActual > 0) ocupacionActual--;
                System.out.println("[SALA ESPERA] Cliente salio. Ocupacion liberada: " + ocupacionActual + "/3");
                exchange.sendResponseHeaders(200, -1);
            }
        }
    }
}