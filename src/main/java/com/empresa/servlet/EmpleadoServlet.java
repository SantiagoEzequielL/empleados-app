package com.empresa.servlet;

import com.empresa.dao.EmpleadoDAO;
import com.empresa.model.Empleado;
import com.empresa.service.EmpleadoService;
import com.empresa.service.ResultadoServicio;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador HTTP para el recurso /api/empleados.
 * Mapeo de URL definido en web.xml: /api/empleados/*
 *
 */
public class EmpleadoServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(EmpleadoServlet.class);

    private EmpleadoService empleadoService;
    private final Gson gson = new Gson();

    @Override
    public void init() throws ServletException {
        this.empleadoService = new EmpleadoService(new EmpleadoDAO());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        logger.info("GET /api/empleados");
        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        try {
            List<Empleado> empleados = empleadoService.listarEmpleados();
            writeJson(resp, HttpServletResponse.SC_OK, gson.toJsonTree(empleados));
        } catch (SQLException e) {
            logger.error("Error al listar empleados: {}", e.getMessage(), e);
            writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error al obtener los empleados.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        logger.info("POST /api/empleados");
        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        Empleado empleado = parseBody(req, resp);
        if (empleado == null) return;

        try {
            ResultadoServicio<Empleado> resultado = empleadoService.crearEmpleado(empleado);

            if (resultado.isExitoso()) {
                writeJson(resp, HttpServletResponse.SC_CREATED,
                        gson.toJsonTree(resultado.getValor()));
            } else {
                writeValidationErrors(resp, resultado.getErrores());
            }
        } catch (SQLException e) {
            logger.error("Error al crear empleado: {}", e.getMessage(), e);
            writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error al guardar el empleado.");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        Integer id = parseId(req, resp);
        if (id == null) return;

        logger.info("DELETE /api/empleados/{}", id);

        try {
            boolean eliminado = empleadoService.eliminarEmpleado(id);
            if (eliminado) {
                JsonObject body = new JsonObject();
                body.addProperty("mensaje", "Empleado con ID " + id + " eliminado correctamente.");
                writeJson(resp, HttpServletResponse.SC_OK, body);
            } else {
                writeError(resp, HttpServletResponse.SC_NOT_FOUND,
                        "No se pudó eliminar empleado con ID " + id + ".");
            }
        } catch (SQLException e) {
            logger.error("Error al eliminar empleado {}: {}", id, e.getMessage(), e);
            writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error al eliminar el empleado.");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    /** Parsea el body JSON de la petición como {@link Empleado}. */
    private Empleado parseBody(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = req.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            Empleado empleado = gson.fromJson(sb.toString(), Empleado.class);
            if (empleado == null) {
                writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "El cuerpo de la solicitud no puede estar vacío.");
                return null;
            }
            return empleado;
        } catch (Exception e) {
            logger.warn("Body JSON inválido: {}", e.getMessage());
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Cuerpo JSON inválido o malformado.");
            return null;
        }
    }

    /** Extrae y valida el {id} del path info. */
    private Integer parseId(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Debe proporcionar el ID del empleado en la URL.");
            return null;
        }
        try {
            return Integer.parseInt(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "El ID proporcionado no es válido.");
            return null;
        }
    }

    private void setCorsHeaders(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
    }

    private void writeJson(HttpServletResponse resp, int status,
                           com.google.gson.JsonElement body) throws IOException {
        resp.setStatus(status);
        try (PrintWriter out = resp.getWriter()) {
            out.print(gson.toJson(body));
            out.flush();
        }
    }

    private void writeError(HttpServletResponse resp, int status, String mensaje) throws IOException {
        JsonObject err = new JsonObject();
        err.addProperty("error", mensaje);
        writeJson(resp, status, err);
    }

    private void writeValidationErrors(HttpServletResponse resp,
                                       List<String> errores) throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty("mensaje", "Datos inválidos. Se encontraron errores de validación.");
        JsonArray arr = new JsonArray();
        errores.forEach(arr::add);
        body.add("errores", arr);
        writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, body);
    }
}
