package cl.duoc.BrumaAustral;

import cl.duoc.BrumaAustral.dao.ClienteDao;
import cl.duoc.BrumaAustral.dao.PedidoDao;
import cl.duoc.BrumaAustral.model.*;
import java.sql.SQLException;
import java.util.List;

public class BrumaAustralRepository {
    private final ClienteDao clienteDao;
    private final PedidoDao pedidoDao;

    public BrumaAustralRepository(ClienteDao clienteDao, PedidoDao pedidoDao) {
        this.clienteDao = clienteDao;
        this.pedidoDao = pedidoDao;
    }
// seecion de cliente
    public void registrarCliente(Cliente cliente) throws SQLException {
        if (cliente == null) {
            throw new IllegalArgumentException("el cliente no puede ser null");
        }
        if (clienteDao.buscarPorRut(Cliente.limpiarRut(cliente.getRut())) != null) {
            throw new IllegalArgumentException("ya existe un cliente con el rut= " + cliente.getRut());
        }
        clienteDao.insertar(cliente);
    }

    public Cliente buscarCliente(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("ingrese el rut del cliente");
        }
        Cliente cliente = clienteDao.buscarPorRut(Cliente.limpiarRut(rut));
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente " + rut.trim() + " no esta registrado profavor cree el cliente o seleccione uno existente");
        }
        return cliente;
    }

// seccion de pedido

    public void registrarPedido(Pedido pedido) throws SQLException {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser null");
        }
        if (pedidoDao.existeCodigo(pedido.getCodigoPedido())) {
            throw new IllegalArgumentException("Ya existe un pedido con el codigo " + pedido.getCodigoPedido());
        }
        if (clienteDao.buscarPorRut(Cliente.limpiarRut(pedido.getCliente().getRut())) == null) {
            throw new IllegalArgumentException("El cliente del pedido no esta");
        }
        pedidoDao.insertar(pedido);
    }

    public List<Pedido> listarPedidos() throws SQLException {
        return pedidoDao.listarPedidos();
    }

    public void avanzarEstado(Pedido pedido) throws SQLException {
        validarModificable(pedido, "avansar estado");
        pedido.siguienteEstado();
        pedidoDao.actualizarEstado(pedido);
    }

    public void actualizarCafes(Pedido pedido, List<Cafe> nuevosCafes) throws SQLException {
        validarModificable(pedido, "modificar los cafes");
        pedido.setListCafe(nuevosCafes);
        pedidoDao.actualizarCafes(pedido);
    }

    public void eliminarPedido(Pedido pedido) throws SQLException {
        validarModificable(pedido, "eliminar el pedido");
        pedidoDao.eliminar(pedido.getCodigoPedido());
    }
// metodo para la parte de modificar el pedido

    private void validarModificable(Pedido pedido, String accion) {
        if (pedido == null) {
            throw new IllegalArgumentException("seleccione un pedido");
        }
        if (!pedido.esModificable()) {
            throw new IllegalStateException("El pedido " + pedido.getCodigoPedido()
                    + " esta Entregado no se puede modificar" );
        }
    }
}