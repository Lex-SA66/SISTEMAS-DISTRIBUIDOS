/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica5;

import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;
import java.util.LinkedList;
import java.util.Queue;
import java.util.List;
import java.util.ArrayList;

/**
 *
 * @author alexs
 */
public class BarberiaServerImpl extends UnicastRemoteObject implements BarberiaInterface {
    
    private final Queue<ClienteSolicitud> salaDeEspera = new LinkedList<>();
    private final List<ServidorWorker> servidoresActivos = new ArrayList<>();
    private int contadorServidores = 0;
    private final Object monitorColas = new Object();

    public BarberiaServerImpl() throws RemoteException {
        super();
        crearNuevoServidor(); 
    }

    private void crearNuevoServidor() {
        contadorServidores++;
        ServidorWorker nuevoServidor = new ServidorWorker(contadorServidores, this);
        servidoresActivos.add(nuevoServidor);
        nuevoServidor.start();
        System.out.println("ADMIN: ServidorWorker-" + contadorServidores + " creado. Total activos: " + servidoresActivos.size());
    }

    public ClienteSolicitud obtenerSiguienteSolicitud() throws InterruptedException {
        synchronized (monitorColas) {
            while (salaDeEspera.isEmpty()) {
                monitorColas.wait();
            }
            return salaDeEspera.poll();
        }
    }

    @Override
    public String solicitarServicio(String idCliente) throws RemoteException {
        ClienteSolicitud nuevaSolicitud = new ClienteSolicitud(idCliente);

        // 1. Auto-Escalado
        synchronized (monitorColas) {
            salaDeEspera.add(nuevaSolicitud);
            int enEspera = salaDeEspera.size();
            System.out.println("ADMIN: " + idCliente + " encolado. Clientes esperando: " + enEspera);
            
            if (enEspera > 2) {
                System.out.println("ADMIN: Alerta de demanda...");
                crearNuevoServidor();
            }
            monitorColas.notifyAll();
        }

        // 2. Espera Transaccional Asíncrona
        synchronized (nuevaSolicitud) {
            while (!nuevaSolicitud.isCompletado()) {
                try {
                    nuevaSolicitud.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RemoteException("Fallo en sincronización.", e);
                }
            }
        }
        return nuevaSolicitud.getResultado();
    }
}