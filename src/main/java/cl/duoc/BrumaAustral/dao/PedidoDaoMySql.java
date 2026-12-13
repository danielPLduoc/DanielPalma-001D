package cl.duoc.BrumaAustral.dao;

import cl.duoc.BrumaAustral.config.Conexion;
import cl.duoc.BrumaAustral.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDaoMySql implements PedidoDao {

    @Override
    public void insertar(Pedido pedido) throws SQLException {
        String sql = "INSERT INTO pedido (codigo, estado, rut_cliente) VALUES (?, ?, ?)";
        try (Connection con = Conexion.getConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, pedido.getCodigoPedido());
                ps.setString(2, pedido.getEstado());
                ps.setString(3, pedido.getCliente().getRut());
                ps.executeUpdate();
                insertarCafes(con, pedido);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
    // esta es la funcion para extraer todos los pedidos de la BD mas que nada para poder rellenar las tablas de las
    // vistas asi poder guiar mejor la configuracion de los pedidos
    @Override
    public List<Pedido> listarPedidos() throws SQLException {
        List<Pedido> pedidos = new ArrayList<>();
        String sql = "SELECT p.codigo, p.estado, c.rut, c.nombre, c.telefono, c.correo "
                + "FROM pedido p JOIN cliente c ON p.rut_cliente = c.rut ORDER BY p.codigo";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("nombre"), rs.getString("rut"),
                        rs.getInt("telefono"), rs.getString("correo"));
                String codigo = rs.getString("codigo");
                List<Cafe> cafes = leerCafes(con, codigo);
                pedidos.add(new Pedido(codigo, rs.getString("estado"), cafes, cliente));
            }
        }
        return pedidos;
    }
    // este metodo la creo para saber si el codigo de un pedido ya existe, por que no puedo tener 2 pedidos con el mismo codigo
    @Override
    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM pedido WHERE codigo = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    // En este metodo actualizo el estado del pedido mas que nada para la seccion de avanzar Estado
    @Override
    public void actualizarEstado(Pedido pedido) throws SQLException {
        String sql = "UPDATE pedido SET estado = ? WHERE codigo = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pedido.getEstado());
            ps.setString(2, pedido.getCodigoPedido());
            ps.executeUpdate();
        }
    }

    // en este metodo actualiso los cafes de un pedido esta parte es mas que nada para la vista de gestion de pedidos
    @Override
    public void actualizarCafes(Pedido pedido) throws SQLException {
        try (Connection con = Conexion.getConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM cafe WHERE codigo_pedido = ?")) {
                ps.setString(1, pedido.getCodigoPedido());
                ps.executeUpdate();
                insertarCafes(con, pedido);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
    // metodo para eliminar un pedido por su codigo
    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM pedido WHERE codigo = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    // estos metodos los creo para evitar repetir codigo ademas de que se utilisa
    // la misma estructura asi que dejo mas ordenado los otros metodos de arriba

    private void insertarCafes(Connection con, Pedido pedido) throws SQLException {
        String sql = "INSERT INTO cafe (codigo_pedido, tipo, nombre, origen, intensidad, peso_gramos, "
                + "nivel_tueste, cantidad_bolsas, tipo_molienda, cantidad_cajas, compatibilidad) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Cafe cafe : pedido.getListCafe()) {
                ps.setString(1, pedido.getCodigoPedido());
                ps.setString(3, cafe.getNombreCafe());
                ps.setString(4, cafe.getOrigen());
                ps.setInt(5, cafe.getIntensidad());
                // lo específico de cada tipo parte en NULL
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);

                if (cafe instanceof CafeGrano) {
                    CafeGrano g = (CafeGrano) cafe;
                    ps.setString(2, "grano");
                    ps.setInt(6, g.getPesoEnGramos());
                    ps.setString(7, g.getNivelTueste());
                } else if (cafe instanceof CafeMolido) {
                    CafeMolido m = (CafeMolido) cafe;
                    ps.setString(2, "molido");
                    ps.setInt(8, m.getCantidadBolsas());
                    ps.setString(9, m.getTipoMolienda());
                } else if (cafe instanceof Capsula) {
                    Capsula c = (Capsula) cafe;
                    ps.setString(2, "capsula");
                    ps.setInt(10, c.getCantidadCapsulas());
                    ps.setString(11, c.getCompatibilidad());
                }
                ps.executeUpdate();
            }
        }
    }

    private List<Cafe> leerCafes(Connection con, String codigoPedido) throws SQLException {
        List<Cafe> cafes = new ArrayList<>();
        String sql = "SELECT * FROM cafe WHERE codigo_pedido = ? ORDER BY id";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tipo = rs.getString("tipo");
                    String nombre = rs.getString("nombre");
                    String origen = rs.getString("origen");
                    int intensidad = rs.getInt("intensidad");
                    if (tipo.equals("grano")) {
                        cafes.add(new CafeGrano(nombre, origen, intensidad,
                                rs.getString("nivel_tueste"), rs.getInt("peso_gramos")));
                    } else if (tipo.equals("molido")) {
                        cafes.add(new CafeMolido(nombre, origen, intensidad,
                                rs.getInt("cantidad_bolsas"), rs.getString("tipo_molienda")));
                    } else if (tipo.equals("capsula")) {
                        cafes.add(new Capsula(nombre, origen, intensidad,
                                rs.getInt("cantidad_cajas"), rs.getString("compatibilidad")));
                    }
                }
            }
        }
        return cafes;
    }
}