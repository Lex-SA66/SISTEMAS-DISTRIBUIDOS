/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica5;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 *
 * @author alexs
 */
public class ServidorWorker extends Thread {
    private final int idServidor;
    private final BarberiaServerImpl admin;

    public ServidorWorker(int idServidor, BarberiaServerImpl admin) {
        this.idServidor = idServidor;
        this.admin = admin;
    }

    @Override
    public void run() {
        try {
            while (true) {
                ClienteSolicitud solicitud = admin.obtenerSiguienteSolicitud();
                System.out.println("ServidorWorker-" + idServidor + ": Atendiendo a " + solicitud.getIdCliente() + "...");
                Thread.sleep(5000); // Simulación de carga de CPU

                String ticketOS = generarTicketNativo(solicitud.getIdCliente());

                synchronized (solicitud) {
                    solicitud.setResultado("FINALIZADO por Worker-" + idServidor + ": " + ticketOS);
                    solicitud.setCompletado(true);
                    solicitud.notifyAll(); // Despierta al hilo de red RMI en espera
                }
            }
        } catch (InterruptedException e) {
            System.out.println("ServidorWorker-" + idServidor + " interrumpido.");
        }
    }

    private String generarTicketNativo(String idCliente) {
        try {
            boolean esWindows = System.getProperty("os.name").toLowerCase().contains("win");
            String comandoBase = "Ticket generado por Kernel SO para " + idCliente + " - $150 MXN";
            String[] comando = esWindows
                    ? new String[]{"cmd", "/c", "echo " + comandoBase}
                    : new String[]{"echo", comandoBase};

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