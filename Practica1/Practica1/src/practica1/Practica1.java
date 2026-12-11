/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package practica1;

/**
 *
 * @author alexs
 */
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.LinkedList;
import java.util.Queue;

/**
 * Clase MonitorCola: Actúa como el recurso compartido (Monitor de Sincronización).
 * Gestiona el acceso concurrente a la cola de peticiones mediante exclusión mutua.
 */
class MonitorCola {
    private final int CAPACIDAD_MAXIMA = 3;
    private Queue<Integer> colaPeticiones = new LinkedList<>();

    /**
     * Registra una nueva petición. El modificador 'synchronized' garantiza 
     * que solo un hilo pueda ejecutar este bloque a la vez (exclusión mutua).
     */
    public synchronized void encolarPeticion(int idPeticion) {
        if (colaPeticiones.size() < CAPACIDAD_MAXIMA) {
            colaPeticiones.add(idPeticion);
            System.out.println("Peticion " + idPeticion + " encolada. Ocupacion: " + colaPeticiones.size() + "/" + CAPACIDAD_MAXIMA);
            // Libera a los hilos que estén en estado 'wait()' esperando recursos
            notifyAll(); 
        } else {
            System.out.println("Capacidad maxima alcanzada. Peticion " + idPeticion + " rechazada (Drop).");
        }
    }

    /**
     * Extrae una petición para su procesamiento.
     */
    public synchronized int extraerPeticion() throws InterruptedException {
        // Mientras la cola esté vacía, el hilo trabajador entra en estado de suspensión.
        // Se usa 'while' y no 'if' para evitar despertares espurios (spurious wakeups).
        while (colaPeticiones.isEmpty()) {
            System.out.println("[WORKER] Hilo suspendido. Cola vacia.");
            wait(); // Libera el monitor y suspende el hilo hasta recibir un notifyAll()
        }
        
        int idPeticion = colaPeticiones.poll();
        System.out.println("Procesando peticion ID: " + idPeticion);
        return idPeticion;
    }
}

/**
 * Clase HiloTrabajador: Representa un demonio o proceso en segundo plano 
 * que consume y resuelve las peticiones de la cola continuamente.
 */
class HiloTrabajador extends Thread {
    private MonitorCola monitor;

    public HiloTrabajador(MonitorCola monitor) {
        this.monitor = monitor;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                int id = monitor.extraerPeticion();
                // Simulación de carga de CPU por procesamiento (1.5 segundos)
                Thread.sleep(1500); 
                System.out.println("Peticion " + id + " finalizada con exito.");
            }
        } catch (InterruptedException e) {
            System.out.println("Señal de interrupcion recibida. Hilo finalizado.");
        }
    }
}

/**
 * Clase HiloPeticion: Representa un hilo de ejecución independiente 
 * que intenta inyectar datos en el monitor.
 */
class HiloPeticion extends Thread {
    private int id;
    private MonitorCola monitor;

    public HiloPeticion(int id, MonitorCola monitor) {
        this.id = id;
        this.monitor = monitor;
    }

    @Override
    public void run() {
        monitor.encolarPeticion(id);
    }
}

/**
 * Clase Principal: Orquesta la ejecución de Hilos y posteriormente de un Proceso OS.
 */
public class Practica1 {
    public static void main(String[] args) {
        System.out.println("--- INICIO DE FASE DE EJECUCION MULTIHILO ---");

        MonitorCola monitor = new MonitorCola();
        HiloTrabajador trabajador = new HiloTrabajador(monitor);
        
        trabajador.start(); // Inicia el hilo consumidor

        try {
            // Generación concurrente de 6 peticiones con un retardo de 500ms entre ellas.
            // Dado que el trabajador toma 1500ms, la cola se saturará.
            for (int i = 1; i <= 6; i++) {
                HiloPeticion peticion = new HiloPeticion(i, monitor);
                peticion.start();
                Thread.sleep(500); 
            }

            // Tiempo de espera para permitir el vaciado de la cola residual
            Thread.sleep(5000); 

            // Finalización controlada del hilo trabajador
            trabajador.interrupt();
            trabajador.join();

        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n--- INICIO DE FASE DE PROCESAMIENTO NATIVO (OS) ---");

        // Ejecución de un comando a nivel de Sistema Operativo.
        // A diferencia de un Thread, esto crea un PID (Process ID) aislado.
        try {
            boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
            String[] comando = isWindows ? new String[]{"cmd", "/c", "systeminfo | findstr /C:\"OS\""} 
                                         : new String[]{"uname", "-a"};

            ProcessBuilder constructorProceso = new ProcessBuilder(comando);
            Process procesoNativo = constructorProceso.start();

            // Captura del flujo de salida estándar (stdout) del proceso nativo
            BufferedReader lectorSalida = new BufferedReader(new InputStreamReader(procesoNativo.getInputStream()));
            String linea;
            
            while ((linea = lectorSalida.readLine()) != null) {
                System.out.println("[OS STDOUT] " + linea);
            }

            int exitCode = procesoNativo.waitFor();
            System.out.println("Proceso nativo finalizado (Exit Code: " + exitCode + ").");

        } catch (Exception e) {
            System.out.println("Fallo en la ejecucion del proceso nativo: " + e.getMessage());
        }
    }
}
