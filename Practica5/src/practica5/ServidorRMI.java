/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica5;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 *
 * @author alexs
 */
public class ServidorRMI {
    public static void main(String[] args) {
        try {
            System.out.println("============ SERVIDOR ============");
            BarberiaInterface objetoBarberia = new BarberiaServerImpl();
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("BarberiaService", objetoBarberia);
            
            System.out.println("SERVICIO PUBLICADO.");
            System.out.println("Escuchando peticiones en://127.0.0.1:1099/BarberiaService\n");
        } catch (Exception e) {
            System.out.println("Error en servidor: " + e.getMessage());
        }
    }
}