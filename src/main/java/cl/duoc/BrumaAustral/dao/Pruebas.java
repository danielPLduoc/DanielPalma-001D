package cl.duoc.BrumaAustral.dao;

import cl.duoc.BrumaAustral.model.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Pruebas {

    private static void verificar(String descripcion, boolean condicion) {
        System.out.println((condicion ? "funciona  " : "no funca  ") + descripcion);
    }

    private static Pedido buscarPedido(PedidoDao dao, String codigo) throws SQLException {
        for (Pedido p : dao.listarPedidos()) {
            if (p.getCodigoPedido().equals(codigo)) {
                return p;
            }
        }
        return null;
    }

    public static void main(String[] args) {
        ClienteDao clienteDao = new ClienteDaoMySql();
        PedidoDao pedidoDao = new PedidoDaoMySql();
        String codigo = "CAF-6767";
        String rut = "12345678-9";


        try {
            // limpio las tablas por si las moscas
            if (pedidoDao.existeCodigo(codigo)) {
                pedidoDao.eliminar(codigo);
            }

            System.out.println("--o-------> pruebas con el cliente <----------o--");
            if (clienteDao.buscarPorRut(rut) == null) {
                clienteDao.insertar(new Cliente("juanito", rut, 912345678, "juanito@duoc.cl"));
            }

            Cliente cliente = clienteDao.buscarPorRut(rut);
            System.out.println("Nombre del cliente: [" + (cliente != null ? cliente.getNombre() : "ES NULL") + "]");
            verificar("buscarPorRut encuentra al cliente" + (cliente != null) + (cliente.getNombre().equals("juanito")),
                    cliente != null && cliente.getNombre().equals("juanito"));
            verificar("buscarPorRut devuelve null si no existe", clienteDao.buscarPorRut("00000000-0") == null);

            System.out.println("--o-------> Pedido: insertar y listar <----------o--");
            verificar("existeCodigo es false antes de insertar", !pedidoDao.existeCodigo(codigo));
            List<Cafe> cafes = new ArrayList<>();
            //"Colombia","Brasil","Etiopía","Perú","Guatemala"
            cafes.add(new CafeGrano("ness Cafe", "Brasil", 7, "oscuro", 500));
            cafes.add(new CafeMolido("cafe Gold", "Perú", 5, 2, "espresso"));
            cafes.add(new Capsula("cafe eco", "Colombia", 4, 3, "Nespresso"));
            //System.out.println("--o-------> creo los cafes <----------o--");
            Pedido pedido = new Pedido(codigo, cafes, cliente);
            //System.out.println("--o-------> creo el pedido <----------o--");
            verificar("valorTotal en memoria = 55500", pedido.valorTotal() == 55500);
            pedidoDao.insertar(pedido);
            verificar("existeCodigo es true después de insertar", pedidoDao.existeCodigo(codigo));

            Pedido leido = buscarPedido(pedidoDao, codigo);
            verificar("listar trae el pedido", leido != null);
            verificar("estado inicial = Recibido", leido.getEstado().equals("Recibido"));
            verificar("cliente asociado correcto", leido.getCliente().getRut().equals(rut));
            verificar("trae los 3 cafés", leido.getListCafe().size() == 3);
            verificar("valorTotal en la BD = 55500", leido.valorTotal() == 55500);
            for (Cafe c : leido.getListCafe()) {
                System.out.println("tipo de cafe= " + c.getClass().getSimpleName() + " - nombre del cafe=  "
                        + c.getNombreCafe() + " - valor del cafe= $" + c.valorCalculado());
            }

            System.out.println("--o-------> Avanzar estado <----------o--");
            leido.siguienteEstado();
            pedidoDao.actualizarEstado(leido);
            verificar("estado guardado = En preparación",
                    buscarPedido(pedidoDao, codigo).getEstado().equals("En preparación"));

            System.out.println("--o-------> Actualizar cafés <----------o--");
            List<Cafe> soloGrano = new ArrayList<>();
            soloGrano.add(new CafeGrano("ness Cafe", "Brasil", 7, "oscuro", 500));
            leido.setListCafe(soloGrano);
            pedidoDao.actualizarCafes(leido);
            Pedido recargado = buscarPedido(pedidoDao, codigo);
            verificar("ahora tiene 1 café", recargado.getListCafe().size() == 1);
            // (32 * 500)+1500 = 17500
            verificar("valorTotal = 17500", recargado.valorTotal() == 17500);

            System.out.println("--o-------> comprovamos el avance de los estados <----------o--");
            recargado.siguienteEstado();   // Listo
            recargado.siguienteEstado();   // Entregado
            pedidoDao.actualizarEstado(recargado);
            Pedido entregado = buscarPedido(pedidoDao, codigo);
            verificar("estado guardado = Entregado", entregado.getEstado().equals("Entregado"));
            verificar("no se puede modificar", !entregado.esModificable());
            try {
                entregado.setListCafe(soloGrano);
                verificar("setListCafe debía rechazarse", false);
            } catch (RuntimeException e) {
                verificar("setListCafe rechazado: " + e.getMessage(), true);
            }
            try {
                entregado.siguienteEstado();
                verificar("siguienteEstado no se rechazo", false);
            } catch (RuntimeException e) {
                verificar("siguienteEstado rechazado: " + e.getMessage(), true);
            }

            System.out.println("--o-------> Código repetido <----------o--");
            try {
                pedidoDao.insertar(new Pedido(codigo, soloGrano, cliente));
                verificar("no se rechaso", false);
            } catch (SQLException e) {
                verificar("se rechasa el codigo repetido", true);
            }

            System.out.println("--o-------> Eliminar <----------o--");
            pedidoDao.eliminar(codigo);
            verificar("compruebo que se elimino", !pedidoDao.existeCodigo(codigo));
            verificar("el pedido ya no aparece", buscarPedido(pedidoDao, codigo) == null);

        } catch (Exception e) {
            System.out.println("ERROR INESPERADO: " + e.getMessage());
            e.printStackTrace();
        }
    }
}