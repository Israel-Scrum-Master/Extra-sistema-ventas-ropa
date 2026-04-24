package com.ventas.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestión de la conexión a PostgreSQL (patrón Singleton).
 *
 * Configuración: ajusta URL, USER y PASSWORD según tu entorno local.
 */
public class DatabaseConnection {

    // ── Parámetros de conexión ────────────────────────────────
    private static final String URL      = "jdbc:mysql://localhost:3306/ventas_ropa?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER     = "root";
    private static final String PASSWORD = "fca.00";

    private static DatabaseConnection instance;
    private Connection connection;

    // ── Constructor privado (Singleton) ───────────────────────
    private DatabaseConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("[DB] Conexión establecida con PostgreSQL.");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver PostgreSQL no encontrado: " + e.getMessage());
        }
    }

    // ── Acceso global ─────────────────────────────────────────
    public static DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.getConnection().isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    // ── Cierre ────────────────────────────────────────────────
    public static void closeConnection() {
        if (instance != null) {
            try {
                if (!instance.connection.isClosed()) {
                    instance.connection.close();
                    System.out.println("[DB] Conexión cerrada.");
                }
            } catch (SQLException e) {
                System.err.println("[DB] Error al cerrar conexión: " + e.getMessage());
            }
        }
    }
}
