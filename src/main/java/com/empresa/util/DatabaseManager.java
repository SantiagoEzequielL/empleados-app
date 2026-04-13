package com.empresa.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);

    /**
     * Base de datos H2 en archivo: los datos persisten entre reinicios de Tomcat.
     * El archivo se almacena en el directorio de trabajo del proceso Tomcat
     * (normalmente $CATALINA_HOME/bin/data/empleadosdb.mv.db).
     *
     * Para volver a la modalidad in-memory reemplace por:
     *   "jdbc:h2:mem:empleadosdb;DB_CLOSE_DELAY=-1"
     */
    private static final String JDBC_URL      = "jdbc:h2:file:./data/empleadosdb;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE";
    private static final String JDBC_USER     = "sa";
    private static final String JDBC_PASSWORD = "";

    private static DatabaseManager instance;

    private DatabaseManager() {
        cargarDriver();
        initDatabase();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    /**
     * Carga explícita del driver H2.
     * Necesario en contenedores como Tomcat donde el DriverManager
     * no descubre automáticamente los drivers del classpath de la aplicación.
     */
    private void cargarDriver() {
        try {
            Class.forName("org.h2.Driver");
            logger.info("Driver H2 cargado correctamente.");
        } catch (ClassNotFoundException e) {
            logger.error("No se encontró el driver H2: {}", e.getMessage(), e);
            throw new RuntimeException("Driver H2 no disponible en el classpath.", e);
        }
    }

    private void initDatabase() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS empleados (" +
                "id          INT AUTO_INCREMENT PRIMARY KEY, " +
                "nombre      VARCHAR(100) NOT NULL, " +
                "apellido    VARCHAR(100) NOT NULL, " +
                "rut         VARCHAR(20)  NOT NULL UNIQUE, " +
                "cargo       VARCHAR(100) NOT NULL, " +
                "salario_base DOUBLE      NOT NULL, " +
                "bono        DOUBLE       NOT NULL DEFAULT 0, " +
                "descuentos  DOUBLE       NOT NULL DEFAULT 0" +
                ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
            logger.info("Base de datos H2 inicializada correctamente.");
        } catch (SQLException e) {
            logger.error("Error al inicializar la base de datos: {}", e.getMessage(), e);
            throw new RuntimeException("No se pudo inicializar la base de datos.", e);
        }
    }
}
