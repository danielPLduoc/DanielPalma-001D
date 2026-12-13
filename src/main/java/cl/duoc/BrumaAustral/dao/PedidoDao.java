package cl.duoc.BrumaAustral.dao;

import cl.duoc.BrumaAustral.model.Pedido;
import java.sql.SQLException;
import java.util.List;

public interface PedidoDao {
    void insertar(Pedido pedido) throws SQLException;
    List<Pedido> listarPedidos() throws SQLException;
    boolean existeCodigo(String codigo) throws SQLException;
    void actualizarEstado(Pedido pedido) throws SQLException;
    void actualizarCafes(Pedido pedido) throws SQLException;
    void eliminar(String codigo) throws SQLException;
}