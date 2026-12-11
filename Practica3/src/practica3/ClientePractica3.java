/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica3;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.io.IOException;
import java.util.Scanner;

/**
 *
 * @author alexs
 */

public class ClientePractica3 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=================================================");
        System.out.println("           CLIENTE DE LA BARBERIA               ");
        System.out.println("=================================================");
        System.out.println("Presiona ENTER para solicitar un lugar en la barbería...");
        scanner.nextLine();

        try {
            System.out.println("Conectando con el servidor (127.0.0.1:5000)...");
            Socket socket = new Socket("127.0.0.1", 5000);

            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            // Enviar petición explícita al servidor
            salida.println("SOLICITAR_LUGAR");

            // Bucle de escucha para recibir estados del servidor en tiempo real
            String respuestaServidor;
            while ((respuestaServidor = entrada.readLine()) != null) {
                System.out.println("\nSERVIDOR: " + respuestaServidor);

                if (respuestaServidor.startsWith("SALA_LLENA")) {
                    System.out.println("\nINFO: No hay espacio disponible actualmente. Intenta nuevamente más tarde.");
                    break;
                } else if (respuestaServidor.startsWith("FINALIZADO")) {
                    System.out.println("\nINFO: Transacción completada con éxito. ¡Gracias por su visita!");
                    break;
                }
            }

            socket.close();
            System.out.println("Conexión finalizada.");

        } catch (IOException e) {
            System.out.println("\nError: No se pudo conectar al servidor. Verifica que ServidorPractica3 esté en ejecución.");
        }

        scanner.close();
    }
}