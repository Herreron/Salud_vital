package com.saludvital.util;

import java.sql.Connection;
import java.sql.SQLException;

// Utilidades para manejo seguro de transacciones JDBC sin ocultar las consultas SQL manuales
public class JdbcUtil {

    private JdbcUtil() {
    }

    public static void rollbackQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.rollback();
        } catch (SQLException ignored) {
            // Se conserva la excepción original de la transacción
        }
    }

    public static void restoreAutoCommitQuietly(Connection conn, boolean previousAutoCommit) {
        if (conn == null) {
            return;
        }
        try {
            conn.setAutoCommit(previousAutoCommit);
        } catch (SQLException ignored) {
            // Se evita enmascarar errores previos al cerrar la transacción
        }
    }
}
