/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica4;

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

public class ClientePractica4 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("CLIENTE DE LA RED");
        System.out.println("Presiona ENTER para solicitar un lugar...");
        scanner.nextLine();

        try {
            System.out.println("Conectando con el servidor (127.0.0.1:5000)...");
            Socket socket = new Socket("127.0.0.1", 5000);

            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            salida.println("SOLICITAR_LUGAR");

            String respuestaServidor;
            while ((respuestaServidor = entrada.readLine()) != null) {
                System.out.println("\nSERVIDOR: " + respuestaServidor);

                if (respuestaServidor.startsWith("FINALIZADO")) {
                    System.out.println("\nTransaccion completada con exito.");
                    break;
                }
            }

            socket.close();
            System.out.println("Conexion finalizada.");

        } catch (IOException e) {
            System.out.println("\nError: No se pudo conectar al servidor.");
        }

        scanner.close();
    }
}