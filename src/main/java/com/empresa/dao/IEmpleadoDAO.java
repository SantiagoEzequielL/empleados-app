package com.empresa.dao;

import com.empresa.model.Empleado;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato de acceso a datos para Empleado.
 */
public interface IEmpleadoDAO {

    /** Retorna todos los empleados ordenados por ID. */
    List<Empleado> findAll() throws SQLException;

    /** Inserta un nuevo empleado y retorna el objeto con su ID generado. */
    Empleado insert(Empleado empleado) throws SQLException;

    /**
     * Elimina un empleado por su ID.
     * @return {@code true} si se eliminó el registro, {@code false} si no existía.
     */
    boolean deleteById(int id) throws SQLException;

    /** Verifica si ya existe un empleado registrado con el RUT/DNI dado. */
    boolean existeRut(String rut) throws SQLException;
}

