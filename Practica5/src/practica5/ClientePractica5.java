/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica5;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

/**
 *
 * @author alexs
 */
public class ClientePractica5 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String idCliente = "User-" + (System.currentTimeMillis() % 10000);

        System.out.println("============ CLIENTE ============");
        System.out.println("Sesión activa: " + idCliente);
        System.out.println("Presiona ENTER para conectar y solicitar servicio...");
        scanner.nextLine();

        try {
            System.out.println("Localizando servicio remoto...");
            Registry registry = LocateRegistry.getRegistry("127.0.0.1", 1099);
            BarberiaInterface barberiaRemota = (BarberiaInterface) registry.lookup("BarberiaService");
            
            System.out.println("Conexión establecida. Esperando atención asíncrona...");
            String respuesta = barberiaRemota.solicitarServicio(idCliente);
            
            System.out.println("\n--- TICKET RECIBIDO ---");
            System.out.println(respuesta);
        } catch (Exception e) {
            System.out.println("\nERROR: " + e.getMessage());
        } finally {
            scanner.close();
            System.out.println("Ejecución finalizada.");
        }
    }
}