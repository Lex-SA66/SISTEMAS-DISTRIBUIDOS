/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica7;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.LinkedList;
import java.util.Queue;
import java.util.List;
import java.util.ArrayList;

/**
 *
 * @author alexs
 */

class ClienteSolicitud {
    private final String idCliente;
    private boolean completado = false;
    private String resultado = "";
    private boolean rechazado = false;

    public ClienteSolicitud(String idCliente) { this.idCliente = idCliente; }
    public String getIdCliente() { return idCliente; }
    public boolean isCompletado() { return completado; }
    public void setCompletado(boolean completado) { this.completado = completado; }
    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }
    public boolean isRechazado() { return rechazado; }
    public void setRechazado(boolean rechazado) { this.rechazado = rechazado; }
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
                ClienteSolicitud solicitud = admin.obtenerSiguienteSolicitud();
                System.out.println("[BARBERO-" + idServidor + "] Cortando el cabello al " + solicitud.getIdCliente() + "...");
                Thread.sleep(5000); // Simulando el tiempo del corte

                String ticketOS = generarTicketNativo(solicitud.getIdCliente());

                synchronized (solicitud) {
                    solicitud.setResultado(ticketOS);
                    solicitud.setCompletado(true);
                    solicitud.notifyAll();
                }
            }
        } catch (InterruptedException e) {
            System.out.println("[BARBERO-" + idServidor + "] Terminó su turno.");
        }
    }

    private String generarTicketNativo(String idCliente) {
        try {
            boolean esWindows = System.getProperty("os.name").toLowerCase().contains("win");
            String comandoBase = "Corte finalizado de forma exitosa para el " + idCliente;
            String[] comando = esWindows ? new String[]{"cmd", "/c", "echo " + comandoBase} : new String[]{"echo", comandoBase};
            Process proceso = new ProcessBuilder(comando).start();
            BufferedReader lector = new BufferedReader(new InputStreamReader(proceso.getInputStream()));
            String resultado = lector.readLine();
            proceso.waitFor();
            return resultado;
        } catch (Exception e) {
            return "Error nativo al generar ticket: " + e.getMessage();
        }
    }
}

public class AdministradorBarberia {
    private final int CAPACIDAD_MAXIMA = 3;
    private final Queue<ClienteSolicitud> salaDeEspera = new LinkedList<>();
    private final List<ServidorWorker> servidoresActivos = new ArrayList<>();
    private int contadorServidores = 0;
    private final Object monitorColas = new Object();

    public AdministradorBarberia() {
        crearNuevoServidor();
    }

    private void crearNuevoServidor() {
        contadorServidores++;
        ServidorWorker nuevoServidor = new ServidorWorker(contadorServidores, this);
        servidoresActivos.add(nuevoServidor);
        nuevoServidor.start();
        System.out.println("[RECEPCION] Barbero-" + contadorServidores + " contratado y listo. Barberos en turno: " + servidoresActivos.size());
    }

    public ClienteSolicitud obtenerSiguienteSolicitud() throws InterruptedException {
        synchronized (monitorColas) {
            while (salaDeEspera.isEmpty()) {
                monitorColas.wait();
            }
            return salaDeEspera.poll();
        }
    }

    public ClienteSolicitud procesarPeticionWeb(String idCliente) throws InterruptedException {
        ClienteSolicitud solicitud = new ClienteSolicitud(idCliente);

        synchronized (monitorColas) {
            if (salaDeEspera.size() >= CAPACIDAD_MAXIMA) {
                System.out.println("[RECEPCION] Barberia llena. Pidiendo al " + idCliente + " que regrese mas tarde.");
                solicitud.setRechazado(true);
                return solicitud;
            }

            salaDeEspera.add(solicitud);
            int enEspera = salaDeEspera.size();
            System.out.println("[RECEPCION] " + idCliente + " tomo asiento. Sillas ocupadas: " + enEspera + "/" + CAPACIDAD_MAXIMA);
            
            if (enEspera > 2) {
                System.out.println("[RECEPCION] ¡Alta demanda de cortes! Llamando a un barbero de respaldo...");
                crearNuevoServidor();
            }
            monitorColas.notifyAll();
        }

        synchronized (solicitud) {
            while (!solicitud.isCompletado()) {
                solicitud.wait();
            }
        }
        return solicitud;
    }
}