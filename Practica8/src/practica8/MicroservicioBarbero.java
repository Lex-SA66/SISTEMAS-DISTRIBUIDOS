/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica8;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 *
 * @author alexs
 */

public class MicroservicioBarbero {
    public static void main(String[] args) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(8082), 0);
            server.createContext("/cortar", new BarberoHandler());
            // El ThreadPool maneja la concurrencia y el auto-escalado automáticamente
            server.setExecutor(Executors.newCachedThreadPool());
            server.start();
            System.out.println("[BARBERO] Microservicio Worker iniciado en http://127.0.0.1:8082");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class BarberoHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            String idCliente = (query != null && query.contains("id=")) ? query.split("id=")[1] : "Desconocido";

            System.out.println("[BARBERO] Hilo asignado. Cortando cabello a " + idCliente + "...");
            
            try {
                Thread.sleep(5000); // Simulación de carga
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            String ticketOS = generarTicketNativo(idCliente);
            System.out.println("[BARBERO] Corte finalizado para " + idCliente);

            byte[] response = ticketOS.getBytes();
            exchange.sendResponseHeaders(200, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        }

        private String generarTicketNativo(String idCliente) {
            try {
                boolean esWindows = System.getProperty("os.name").toLowerCase().contains("win");
                String cmdBase = "Ticket (Microservicios + OS Kernel) para " + idCliente;
                String[] comando = esWindows ? new String[]{"cmd", "/c", "echo " + cmdBase} : new String[]{"echo", cmdBase};
                Process proceso = new ProcessBuilder(comando).start();
                BufferedReader lector = new BufferedReader(new InputStreamReader(proceso.getInputStream()));
                String resultado = lector.readLine();
                proceso.waitFor();
                return resultado;
            } catch (Exception e) {
                return "Error nativo: " + e.getMessage();
            }
        }
    }
}