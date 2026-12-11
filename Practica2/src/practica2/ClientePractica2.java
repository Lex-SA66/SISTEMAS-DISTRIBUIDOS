/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica2;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;
import java.io.IOException;

/**
 *
 * @author alexs
 */
public class ClientePractica2 {
    public static void main(String[] args) {
        System.out.println("El cliente va en camino a la barbería...\n");

        try {
            // El cliente se conecta a la barbería (al servidor) a través de la red
            Socket socket = new Socket("127.0.0.1", 5000);
            
            // Prepara el canal para escuchar lo que el servidor le conteste
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            System.out.println("El cliente entró a la barbería y está esperando su turno.");
            
            // La ejecución se pausa aquí hasta que el barbero termine el corte y envíe el ticket
            String respuestaDelServidor = entrada.readLine();
            
            System.out.println("El barbero ha respondido:");
            System.out.println(respuestaDelServidor);
            
            // El cliente sale de la barbería
            socket.close();
            System.out.println("\nEl cliente regresó a su casa satisfecho.");
            
        } catch (IOException e) {
            System.out.println("No se pudo conectar a la barbería. Parece que está cerrada.");
        }
    }
}
