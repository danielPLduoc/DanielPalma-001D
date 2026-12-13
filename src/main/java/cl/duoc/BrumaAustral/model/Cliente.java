package cl.duoc.BrumaAustral.model;

import java.util.ArrayList;
import java.util.List;

public class Cliente {
    private String nombre;
    private String rut;
    private int telefono;
    private String correoElectronico;
    private List<Pedido> pedidos;

    public Cliente(String nombre, String rut, int telefono, String correoElectronico) {
        this.setNombre(nombre);
        this.setRut(rut);
        this.setTelefono(telefono);
        this.setCorreoElectronico(correoElectronico);
        this.pedidos = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if(nombre == null || nombre.isEmpty()){
            throw  new IllegalArgumentException("El nombre del cliente es null");
        }
        else this.nombre = nombre;
    }

    public String getRut() {
        return rut;
    }



    public int getTelefono() {
        return telefono;
    }

    public void setTelefono(int telefono) {
        if(telefono < 100000000 || telefono > 999999999){
            throw  new IllegalArgumentException("El telefono del cliente es no valido");
        }
        else this.telefono = telefono;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        if(correoElectronico == null || correoElectronico.trim().isEmpty()){
            throw  new IllegalArgumentException("El correo del cliente es null");
        }
        else this.correoElectronico = correoElectronico;
    }

    public List<Pedido> getPedidos() {
        return pedidos;
    }

    public void setPedidos(List<Pedido> pedidos) {
        if(pedidos == null){
            throw  new IllegalArgumentException("La lista de pedidos del cliente es null");
        }
        this.pedidos = pedidos;
    }
    public void agregarPedido(Pedido pedido) {
        if(pedido == null){
            throw  new IllegalArgumentException("El pedido del cliente es null");
        }
        else this.pedidos.add(pedido);
    }


    public void setRut(String rut) {
        if(rut == null || rut.isEmpty()){
            throw  new IllegalArgumentException("El rut del cliente es null");
        }
        else{
            if(validarRut(rut)){
                rut = limpiarRut(rut);
                this.rut=rut;
            }
        }

    }

    // metodo para validar el rut
    public static boolean validarRut(String rut){
        //limpio rut
        rut = limpiarRut(rut);
        if(rut.length() > 9 || rut.length() < 5){
            throw  new IllegalArgumentException("El rut del cliente no es valido su tamaño es de= " + rut.length());
        }
        String numeros = "";
        try {
            int largoRut=rut.length();
            numeros = rut.substring(0,(largoRut-1));
            int numRut=Integer.parseInt(numeros);
        }
        catch (NumberFormatException e){
            throw  new IllegalArgumentException("el rut no es valido se ingreso un valor erroneo en la seccion de los " +
                    "numeros del rut =" + numeros);
        }
        return true;

    }
    public static String limpiarRut(String rut){
        rut = rut.trim();
        rut = rut.replace(".", "").toUpperCase();
        rut = rut.replace("-", "");
        return rut;
    }
}
