/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica3;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;
import java.util.LinkedList;
import java.util.Queue;

/**
 *
 * @author alexs
 */

// 1. RECURSO COMPARTIDO: Monitor de Sincronización (Barbería)
class Barberia {
    private final int limiteSillas;
    private final Queue<Socket> sillasDeEspera = new LinkedList<>();

    public Barberia(int limiteSillas) {
        this.limiteSillas = limiteSillas;
    }

    // Método sincronizado para recibir solicitudes de lugar
    public synchronized boolean solicitarLugar(Socket socketCliente, PrintWriter salida) {
        if (sillasDeEspera.size() < limiteSillas) {
            sillasDeEspera.add(socketCliente);
            int posicion = sillasDeEspera.size();
            
            // Informar al cliente que está en espera y debe aguardar
            salida.println("LUGAR_ASIGNADO: Entraste a la sala de espera. Posición " 
                    + posicion + " de " + limiteSillas + ". Espera a que se atienda a los clientes anteriores...");
            
            System.out.println("BARBERIA: Cliente ingresado a sala de espera. Ocupación: " 
                    + sillasDeEspera.size() + "/" + limiteSillas);
            
            notifyAll(); // Despierta al barbero si está dormido
            return true;
        } else {
            // Rechazo por falta de espacio en la sala
            salida.println("SALA_LLENA: La sala esta llena (" + limiteSillas + "/" + limiteSillas 
                    + "). Debes esperar a que se atienda a los que ya estaban antes.");
            
            System.out.println("BARBERIA: Cliente rechazado por sala llena.");
            return false;
        }
    }

    // Método sincronizado para que el Barbero obtenga el siguiente cliente
    public synchronized Socket siguienteCliente() throws InterruptedException {
        while (sillasDeEspera.isEmpty()) {
            System.out.println("BARBERO: No hay clientes en espera. El barbero se queda dormido (wait)...");
            wait();
        }
        return sillasDeEspera.poll();
    }
}

// 2. HILO TRABAJADOR: Barbero que procesa las solicitudes
class Barbero extends Thread {
    private final Barberia barberia;

    public Barbero(Barberia barberia) {
        this.barberia = barberia;
    }

    @Override
    public void run() {
        try {
            while (true) {
                // Obtener cliente de la cola (o dormirse si no hay)
                Socket cliente = barberia.siguienteCliente();
                PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true);

                System.out.println("BARBERO: Despertó y comenzó a atender a un cliente...");
                salida.println("EN_ATENCION: El barbero te esta atendiendo en este momento...");

                // Simular tiempo de atención
                Thread.sleep(5000);

                // Ejecutar proceso nativo del sistema operativo para generar el ticket
                boolean esWindows = System.getProperty("os.name").toLowerCase().contains("win");
                String[] comando = esWindows 
                        ? new String[]{"cmd", "/c", "echo Ticket de cobro procesado por Kernel SO: $150 MXN"} 
                        : new String[]{"echo", "Ticket de cobro procesado por Kernel SO: $150 MXN"};

                Process proceso = new ProcessBuilder(comando).start();
                BufferedReader lectorTicket = new BufferedReader(new InputStreamReader(proceso.getInputStream()));
                String ticketOS = lectorTicket.readLine();
                proceso.waitFor();

                // Notificar finalización y entregar ticket al cliente
                salida.println("FINALIZADO: Servicio completado con éxito. " + ticketOS);
                System.out.println("BARBERO: Servicio finalizado. Socket cerrado.\n");

                cliente.close();
            }
        } catch (Exception e) {
            System.out.println("BARBERO: Error en la ejecución: " + e.getMessage());
        }
    }
}

// 3. SERVIDOR PRINCIPAL
public class ServidorPractica3 {
    private static final int SILLAS_ESPERA = 3; // Límite N de la sala de espera

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("  SERVIDOR BARBERIA INICIADO (Capacidad: " + SILLAS_ESPERA + " sillas)");
        System.out.println("  Escuchando en el puerto 5000...");
        System.out.println("=================================================\n");

        Barberia barberia = new Barberia(SILLAS_ESPERA);
        Barbero barbero = new Barbero(barberia);
        barbero.start();

        try (ServerSocket servidor = new ServerSocket(5000)) {
            while (true) {
                Socket socketCliente = servidor.accept();
                System.out.println("RED: Nueva conexión entrante detectada.");

                // Manejar la solicitud en un hilo independiente
                new Thread(() -> {
                    try {
                        BufferedReader entrada = new BufferedReader(new InputStreamReader(socketCliente.getInputStream()));
                        PrintWriter salida = new PrintWriter(socketCliente.getOutputStream(), true);

                        String peticion = entrada.readLine();
                        if (peticion != null && peticion.equalsIgnoreCase("SOLICITAR_LUGAR")) {
                            boolean aceptado = barberia.solicitarLugar(socketCliente, salida);
                            if (!aceptado) {
                                socketCliente.close();
                            }
                        } else {
                            salida.println("ERROR: Petición inválida.");
                            socketCliente.close();
                        }
                    } catch (IOException e) {
                        System.out.println("RED: Error procesando cliente: " + e.getMessage());
                    }
                }).start();
            }
        } catch (IOException e) {
            System.out.println("RED: Error fatal en el servidor: " + e.getMessage());
        }
    }
}