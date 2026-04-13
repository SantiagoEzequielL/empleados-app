package com.empresa.service;

import com.empresa.dao.IEmpleadoDAO;
import com.empresa.model.Empleado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Capa de servicio: centraliza las reglas de negocio de Empleado.
 */
public class EmpleadoService {

    private static final Logger logger = LoggerFactory.getLogger(EmpleadoService.class);

    private static final double SALARIO_MINIMO  = 400_000.0;
    private static final double MAX_BONO_FACTOR = 0.50;

    private final IEmpleadoDAO empleadoDAO;

    /**
     * Constructor con inyección de dependencia.
     * @param empleadoDAO implementación del repositorio de empleados.
     */
    public EmpleadoService(IEmpleadoDAO empleadoDAO) {
        this.empleadoDAO = empleadoDAO;
    }

    public List<Empleado> listarEmpleados() throws SQLException {
        return empleadoDAO.findAll();
    }

    /**
     * Valida y persiste un nuevo empleado.
     *
     * @param empleado datos del empleado a crear.
     * @return {@link ResultadoServicio} con el empleado creado o la lista de errores.
     * @throws SQLException si ocurre un error de acceso a datos inesperado.
     */
    public ResultadoServicio<Empleado> crearEmpleado(Empleado empleado) throws SQLException {
        List<String> errores = validar(empleado);

        if (errores.isEmpty()) {
            Empleado creado = empleadoDAO.insert(empleado);
            logger.info("Empleado creado: {}", creado);
            return ResultadoServicio.exito(creado);
        }

        logger.warn("Empleado rechazado por validaciones: {}", errores);
        return ResultadoServicio.fallo(errores);
    }

    /**
     * Elimina un empleado por ID.
     * @return {@code true} si se eliminó, {@code false} si no existía.
     */
    public boolean eliminarEmpleado(int id) throws SQLException {
        boolean eliminado = empleadoDAO.deleteById(id);
        if (eliminado) {
            logger.info("Empleado con ID {} eliminado.", id);
        } else {
            logger.warn("Error al eliminar empleado con ID {}.", id);
        }
        return eliminado;
    }

    private List<String> validar(Empleado e) throws SQLException {
        List<String> errores = new ArrayList<>();

        validarCamposObligatorios(e, errores);
        validarSalario(e, errores);
        validarBono(e, errores);
        validarDescuentos(e, errores);
        validarRutUnico(e, errores);

        return errores;
    }

    private void validarCamposObligatorios(Empleado e, List<String> errores) {
        if (isBlank(e.getNombre()))    errores.add("El campo 'nombre' es obligatorio.");
        if (isBlank(e.getApellido())) errores.add("El campo 'apellido' es obligatorio.");
        if (isBlank(e.getRut()))      errores.add("El campo 'rut' es obligatorio.");
        if (isBlank(e.getCargo()))    errores.add("El campo 'cargo' es obligatorio.");
    }

    private void validarSalario(Empleado e, List<String> errores) {
        if (e.getSalarioBase() < SALARIO_MINIMO) {
            errores.add("El salario base no puede ser menor a $400.000 " +
                        "(recibido: $" + (int) e.getSalarioBase() + ").");
        }
    }

    private void validarBono(Empleado e, List<String> errores) {
        if (e.getBono() < 0) {
            errores.add("El bono no puede ser negativo.");
        } else if (e.getBono() > e.getSalarioBase() * MAX_BONO_FACTOR) {
            errores.add("El bono no puede superar el 50% del salario base " +
                        "($" + (int)(e.getSalarioBase() * MAX_BONO_FACTOR) + ").");
        }
    }

    private void validarDescuentos(Empleado e, List<String> errores) {
        if (e.getDescuentos() < 0) {
            errores.add("Los descuentos no pueden ser negativos.");
        } else if (e.getDescuentos() > e.getSalarioBase()) {
            errores.add("Los descuentos no pueden superar el salario base " +
                        "($" + (int) e.getSalarioBase() + ").");
        }
    }

    private void validarRutUnico(Empleado e, List<String> errores) throws SQLException {
        if (!isBlank(e.getRut()) && empleadoDAO.existeRut(e.getRut().trim())) {
            errores.add("El RUT/DNI '" + e.getRut() + "' ya está registrado.");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}


