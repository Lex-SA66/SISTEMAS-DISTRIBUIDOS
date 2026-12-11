/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica5;

/**
 *
 * @author alexs
 */
public class ClienteSolicitud {
    private final String idCliente;
    private boolean completado = false;
    private String resultado = "";

    public ClienteSolicitud(String idCliente) { this.idCliente = idCliente; }
    public String getIdCliente() { return idCliente; }
    public boolean isCompletado() { return completado; }
    public void setCompletado(boolean completado) { this.completado = completado; }
    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }
}