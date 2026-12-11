/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica2;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;

/**
 *
 * @author alexs
 */
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;

// El Recurso Compartido (La Barbería)
class Barberia {
    private Socket sillaDeEspera = null; // Como solo es 1 cliente, basta con 1 silla

    // Método para que el cliente que llega por red tome asiento
    public synchronized void entrar(Socket cliente) {
        sillaDeEspera = cliente;
        System.out.println("Un cliente entró a la barbería y se sentó.");
        notifyAll(); // Despierta al barbero
    }

    // Método para que el barbero atienda al cliente
    public synchronized Socket siguienteCliente() throws InterruptedException {
        // Mientras no haya nadie en la silla, el barbero duerme profundamente
        while (sillaDeEspera == null) {
            System.out.println("No hay clientes. El barbero se queda dormido...");
            wait(); 
        }
        
        Socket clienteAAtender = sillaDeEspera;
        sillaDeEspera = null; // Libera la silla
        return clienteAAtender;
    }
}

// El Hilo (El Barbero)
class Barbero extends Thread {
    private Barberia barberia;

    public Barbero(Barberia barberia) {
        this.barberia = barberia;
    }

    @Override
    public void run() {
        try {
            while (true) {
                // El barbero espera a que haya un cliente para atenderlo
                Socket cliente = barberia.siguienteCliente();
                System.out.println("El barbero despertó y empezó a cortar el cabello.");
                
                // Simula que el corte toma 2 segundos
                Thread.sleep(2000); 
                
                // Uso de Procesos: Llama al Sistema Operativo para imprimir el ticket
                boolean esWindows = System.getProperty("os.name").toLowerCase().contains("win");
                String[] comando = esWindows ? new String[]{"cmd", "/c", "echo Ticket Oficial del Sistema: Corte de Cabello $150 MXN"} 
                                             : new String[]{"echo", "Ticket Oficial del Sistema: Corte de Cabello $150 MXN"};
                
                Process proceso = new ProcessBuilder(comando).start();
                BufferedReader lectorTicket = new BufferedReader(new InputStreamReader(proceso.getInputStream()));
                String ticketOS = lectorTicket.readLine();
                proceso.waitFor();
                
                System.out.println("Corte terminado. Entregando el ticket generado por el SO al cliente.");
                
                // Enviar la respuesta por la red hacia el cliente
                PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true);
                salida.println("¡Quedaste excelente! Aquí tienes tu recibo -> " + ticketOS);
                
                // Despide al cliente y cierra la conexión
                cliente.close();
            }
        } catch (Exception e) {
            System.out.println("El barbero terminó su jornada laboral.");
        }
    }
}

// El Programa Principal del Servidor
public class ServidorPractica2 {
    public static void main(String[] args) {
        System.out.println("Abriendo la barbería en el puerto 5000...\n");
        
        Barberia miBarberia = new Barberia();
        Barbero barbero = new Barbero(miBarberia);
        barbero.start(); // El barbero arranca y se va a dormir al no ver clientes

        // Se abre el puerto de red para escuchar al cliente
        try (ServerSocket servidor = new ServerSocket(5000)) {
            // El servidor se queda esperando que alguien se conecte
            Socket cliente = servidor.accept();
            miBarberia.entrar(cliente);
            
        } catch (IOException e) {
            System.out.println("Ocurrió un problema en la red del servidor: " + e.getMessage());
        }
    }
}
