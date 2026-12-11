/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica5;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 *
 * @author alexs
 */
public interface BarberiaInterface extends Remote {
    String solicitarServicio(String idCliente) throws RemoteException;
}