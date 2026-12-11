package cl.duoc.BrumaAustral.model;

import java.util.List;

public class Pedido {
    private String codigoPedido;
    private String estado;
    private List<Cafe> listCafe;
    private Cliente cliente;

    public Pedido(String codigoPedido, List<Cafe> listCafe, Cliente cliente) {
        this.codigoPedido = codigoPedido(codigoPedido);
        this.estado="Recibido";
        this.setListCafe(listCafe);
        this.setCliente(cliente);
    }
    public String getCodigoPedido() {
        return codigoPedido;
    }

    private final String codigoPedido(String codigoPedido) {
        if (codigoPedido == null ||  codigoPedido.isEmpty() || !codigoPedido.startsWith("CAF-")
                || !(codigoPedido.length()==8) || !codigoPedido.matches("CAF-\\d{4}")) {
            throw  new IllegalArgumentException("El codigo no debe de estar vacio y debe tener " +
                    "la estructura CAF-XXXX donde X representa un numero");
        }
        else {
            this.codigoPedido = codigoPedido;
        }
        return codigoPedido;
    }

    public String getEstado() {
        return estado;
    }

    public void siguienteEstado() {
        if (getEstado() == null) {
            this.estado = "Recibido";
        }
        else {
            if (getEstado().equals("Recibido")) {
                this.estado = "En preparación";
            }
            else {
                if (getEstado().equals("En preparación")){
                    this.estado = "Listo";
                }
                else {
                    if (getEstado().equals("Listo")){
                        this.estado = "Entregado";
                    }
                }
            }
        }
    }

    public List<Cafe> getListCafe() {
        return listCafe;
    }

    public void setListCafe(List<Cafe> listCafe) {
        if (listCafe == null) {
            throw   new IllegalArgumentException("La lista esta vacia");
        }
        this.listCafe = listCafe;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw  new IllegalArgumentException("La cliente esta vacia");
        }
        this.cliente = cliente;
    }
}
