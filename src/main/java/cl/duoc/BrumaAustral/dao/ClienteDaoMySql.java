package cl.duoc.BrumaAustral.dao;

import cl.duoc.BrumaAustral.config.Conexion;
import cl.duoc.BrumaAustral.model.Cliente;
import java.sql.*;

public class ClienteDaoMySql implements ClienteDao {

    @Override
    public void insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre, telefono, correo) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setInt(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreoElectronico());
            ps.executeUpdate();
        }
    }
    // creo el metodo de buscar por rut esto me sirve para encontrar un cliente por su rut
    // este esta pensado para la seccion de crear pedido, ademas puede servir para otras cosas
    @Override
    public Cliente buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre, telefono, correo FROM cliente WHERE rut = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(rs.getString("nombre"), rs.getString("rut"),
                            rs.getInt("telefono"), rs.getString("correo"));
                }
                return null;
            }
        }
    }
}