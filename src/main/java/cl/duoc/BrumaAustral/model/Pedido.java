package cl.duoc.BrumaAustral.model;

import java.util.ArrayList;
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
        // en el controlador voy a manejar para que al momento de crear el pedido
        //este le envie el cliente ya creado por lo que un cliente creado no deberia de tener problemas
        this.setCliente(cliente);
    }
    public String getCodigoPedido() {
        return codigoPedido;
    }
    //sobre carga de mi constructor para que en caso de que necesite instanciar mi objeto este pueda aceptar estado
    public Pedido(String codigoPedido, String estado, List<Cafe> listCafe, Cliente cliente) {
        this.codigoPedido = codigoPedido;
        if (estado == null || !List.of("Recibido", "En preparación", "Listo", "Entregado").contains(estado)) {
            throw new IllegalArgumentException("El estado del pedido es invalido");
        }
        this.estado = estado;
        this.setListCafe(listCafe);
        this.setCliente(cliente);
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
                    else  {
                        if (getEstado().equals("Entregado")){
                            throw  new IllegalArgumentException("El estado Entregado no se puede modificar");
                        }
                    }
                }
            }
        }
    }

    public List<Cafe> getListCafe() {
        return this.listCafe;
    }

    public void setListCafe(List<Cafe> listCafe) {
        if (listCafe == null || listCafe.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un cafe");
        }
        if (!esModificable()) {
            throw new IllegalStateException("El pedido esta Entregado y no se puede modificar");
        }
        //dejo la lista pasada como una copia asi si se hacen cambios en esa lista no afecta a la instacia del objeto
        this.listCafe = new ArrayList<>(listCafe);
    }
    public int valorTotal() {
        int total = 0;
        for (Cafe cafe : listCafe) {
            total += cafe.valorCalculado();
        }
        return total;
    }
    public boolean esModificable() {
        if (!getEstado().equals("Entregado")) {
            return true;
        }
        else {
            return false;
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null || !esModificable()) {
            throw new IllegalArgumentException("El cliente ingresado no puede ser null");
        }
        this.cliente = cliente;
    }
}
