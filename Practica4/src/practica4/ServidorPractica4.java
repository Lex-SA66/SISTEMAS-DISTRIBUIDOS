/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica4;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;
import java.util.LinkedList;
import java.util.Queue;
import java.util.List;
import java.util.ArrayList;

/**
 *
 * @author alexs
 */

class AdministradorBarberia {
    private final Queue<Socket> salaDeEspera = new LinkedList<>();
    private final List<ServidorWorker> servidoresActivos = new ArrayList<>();
    private int contadorServidores = 0;

    public synchronized void agregarCliente(Socket cliente, PrintWriter salida) {
        salaDeEspera.add(cliente);
        int enEspera = salaDeEspera.size();
        
        salida.println("SALA_ESPERA: Entraste a la sala de espera. Clientes esperando: " + enEspera);
        System.out.println("ADMIN: Nuevo cliente en cola. Total esperando: " + enEspera);

        if (enEspera > 2) {
            System.out.println("ADMIN: Demanda alta detectada. Creando un nuevo servidor...");
            crearNuevoServidor();
        }

        notifyAll();
    }

    public synchronized void crearNuevoServidor() {
        contadorServidores++;
        ServidorWorker nuevoServidor = new ServidorWorker(contadorServidores, this);
        servidoresActivos.add(nuevoServidor);
        nuevoServidor.start();
        System.out.println("ADMIN: Servidor " + contadorServidores + " creado. Servidores activos: " + servidoresActivos.size());
    }

    public synchronized Socket obtenerSiguienteCliente() throws InterruptedException {
        while (salaDeEspera.isEmpty()) {
            wait();
        }
        return salaDeEspera.poll();
    }
}

class ServidorWorker extends Thread {
    private final int idServidor;
    private final AdministradorBarberia admin;

    public ServidorWorker(int idServidor, AdministradorBarberia admin) {
        this.idServidor = idServidor;
        this.admin = admin;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Socket cliente = admin.obtenerSiguienteCliente();
                PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true);

                System.out.println("SERVIDOR " + idServidor + ": Atendiendo cliente...");
                salida.println("EN_ATENCION: El Servidor " + idServidor + " te esta atendiendo...");

                Thread.sleep(5000);

                boolean esWindows = System.getProperty("os.name").toLowerCase().contains("win");
                String[] comando = esWindows 
                        ? new String[]{"cmd", "/c", "echo Ticket procesado por Servidor " + idServidor + " - $150 MXN"} 
                        : new String[]{"echo", "Ticket procesado por Servidor " + idServidor + " - $150 MXN"};

                Process proceso = new ProcessBuilder(comando).start();
                BufferedReader lector = new BufferedReader(new InputStreamReader(proceso.getInputStream()));
                String ticketOS = lector.readLine();
                proceso.waitFor();

                salida.println("FINALIZADO: Servicio completado. " + ticketOS);
                System.out.println("SERVIDOR " + idServidor + ": Finalizado y desconectado.\n");

                cliente.close();
            }
        } catch (Exception e) {
            System.out.println("SERVIDOR " + idServidor + ": Error: " + e.getMessage());
        }
    }
}

public class ServidorPractica4 {
    public static void main(String[] args) {
        System.out.println("SERVIDOR PRINCIPAL INICIADO");
        System.out.println("Escuchando en el puerto 5000...\n");

        AdministradorBarberia admin = new AdministradorBarberia();
        admin.crearNuevoServidor(); // Arranca con 1 servidor base

        try (ServerSocket servidorRed = new ServerSocket(5000)) {
            while (true) {
                Socket socketCliente = servidorRed.accept();
                System.out.println("RED: Nueva conexion entrante.");

                new Thread(() -> {
                    try {
                        BufferedReader entrada = new BufferedReader(new InputStreamReader(socketCliente.getInputStream()));
                        PrintWriter salida = new PrintWriter(socketCliente.getOutputStream(), true);

                        String peticion = entrada.readLine();
                        if (peticion != null && peticion.equalsIgnoreCase("SOLICITAR_LUGAR")) {
                            admin.agregarCliente(socketCliente, salida);
                        } else {
                            salida.println("ERROR: Peticion invalida.");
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