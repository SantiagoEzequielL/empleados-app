package com.empresa.dao;

import com.empresa.model.Empleado;
import com.empresa.util.DatabaseManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC + H2 del contrato {@link IEmpleadoDAO}.
 * Para cambiar la BD basta con crear otra implementación de la interfaz.
 */
public class EmpleadoDAO implements IEmpleadoDAO {

    private static final Logger logger = LoggerFactory.getLogger(EmpleadoDAO.class);

    private Connection getConnection() throws SQLException {
        return DatabaseManager.getInstance().getConnection();
    }

    public List<Empleado> findAll() throws SQLException {
        List<Empleado> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, rut, cargo, salario_base, bono, descuentos FROM empleados ORDER BY id";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        }
        logger.info("findAll() -> {} empleados encontrados.", lista.size());
        return lista;
    }

    public Empleado insert(Empleado empleado) throws SQLException {
        String sql = "INSERT INTO empleados (nombre, apellido, rut, cargo, salario_base, bono, descuentos) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getApellido());
            ps.setString(3, empleado.getRut());
            ps.setString(4, empleado.getCargo());
            ps.setDouble(5, empleado.getSalarioBase());
            ps.setDouble(6, empleado.getBono());
            ps.setDouble(7, empleado.getDescuentos());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    empleado.setId(keys.getInt(1));
                }
            }
        }
        logger.info("insert() -> Empleado insertado con ID {}.", empleado.getId());
        return empleado;
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM empleados WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            logger.info("deleteById({}) -> {} fila(s) eliminada(s).", id, rows);
            return rows > 0;
        }
    }

    public boolean existeRut(String rut) throws SQLException {
        String sql = "SELECT COUNT(*) FROM empleados WHERE rut = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Empleado mapRow(ResultSet rs) throws SQLException {
        return new Empleado(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getString("rut"),
                rs.getString("cargo"),
                rs.getDouble("salario_base"),
                rs.getDouble("bono"),
                rs.getDouble("descuentos")
        );
    }
}

