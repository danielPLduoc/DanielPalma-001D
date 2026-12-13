package cl.duoc.BrumaAustral.dao;

import cl.duoc.BrumaAustral.model.Cliente;
import java.sql.SQLException;

public interface ClienteDao {
    void insertar(Cliente cliente) throws SQLException;

    Cliente buscarPorRut(String rut) throws SQLException;   // devuelve null si no existe

}