package com.saludvital.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Gestiona la conexión JDBC hacia PostgreSQL mediante variables de entorno o archivo local
public class DatabaseConnection {

    private static final String PROPERTIES_PATH = "config/db.properties";

    private static final String ENV_HOST = "DB_HOST";
    private static final String ENV_PORT = "DB_PORT";
    private static final String ENV_NAME = "DB_NAME";
    private static final String ENV_USER = "DB_USER";
    private static final String ENV_PASSWORD = "DB_PASSWORD";

    private static final String PROP_HOST = "db.host";
    private static final String PROP_PORT = "db.port";
    private static final String PROP_NAME = "db.name";
    private static final String PROP_USER = "db.user";
    private static final String PROP_PASSWORD = "db.password";

    private DatabaseConnection() {
    }

    // Abre y devuelve una conexión JDBC activa hacia PostgreSQL
    public static Connection getConnection() throws SQLException {
        String host = readEnvTrimmed(ENV_HOST);
        String port = readEnvTrimmed(ENV_PORT);
        String name = readEnvTrimmed(ENV_NAME);
        String user = readEnvTrimmed(ENV_USER);
        String password = readEnvRaw(ENV_PASSWORD);

        boolean missingAny = isBlank(host)
                || isBlank(port)
                || isBlank(name)
                || isBlank(user)
                || isEmptyRaw(password);

        if (missingAny) {
            Properties props = loadPropertiesFile();
            if (isBlank(host)) {
                host = readPropTrimmed(props, PROP_HOST);
            }
            if (isBlank(port)) {
                port = readPropTrimmed(props, PROP_PORT);
            }
            if (isBlank(name)) {
                name = readPropTrimmed(props, PROP_NAME);
            }
            if (isBlank(user)) {
                user = readPropTrimmed(props, PROP_USER);
            }
            if (isEmptyRaw(password)) {
                password = props.getProperty(PROP_PASSWORD);
            }
        }

        validateRequired(host, ENV_HOST + " / " + PROP_HOST);
        validateRequired(port, ENV_PORT + " / " + PROP_PORT);
        validateRequired(name, ENV_NAME + " / " + PROP_NAME);
        validateRequired(user, ENV_USER + " / " + PROP_USER);
        if (isEmptyRaw(password)) {
            throw new SQLException("Falta configurar la credencial de base de datos: "
                    + ENV_PASSWORD + " / " + PROP_PASSWORD);
        }

        String url = "jdbc:postgresql://" + host + ":" + port + "/" + name;
        return DriverManager.getConnection(url, user, password);
    }

    // Verifica que la conexión JDBC abra y cierre correctamente sin ejecutar SQL
    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            if (connection != null && !connection.isClosed()) {
                return true;
            }
            System.err.println("No se pudo establecer una conexión abierta con PostgreSQL.");
            return false;
        } catch (SQLException e) {
            System.err.println("Error al conectar con PostgreSQL: " + e.getMessage());
            return false;
        }
    }

    private static Properties loadPropertiesFile() throws SQLException {
        File file = new File(PROPERTIES_PATH);
        if (!file.exists() || !file.isFile()) {
            throw new SQLException("Faltan variables de entorno de base de datos y no se encontró el archivo '"
                    + PROPERTIES_PATH + "'. Copia 'config/db.properties.example' a '"
                    + PROPERTIES_PATH + "' con tus credenciales locales.");
        }

        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream(file)) {
            properties.load(input);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer el archivo de configuración '"
                    + PROPERTIES_PATH + "': " + e.getMessage(), e);
        }
        return properties;
    }

    private static String readEnvTrimmed(String key) {
        String value = System.getenv(key);
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed;
    }

    private static String readEnvRaw(String key) {
        String value = System.getenv(key);
        if (value == null || value.isEmpty()) {
            return null;
        }
        return value;
    }

    private static String readPropTrimmed(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed;
    }

    private static void validateRequired(String value, String label) throws SQLException {
        if (isBlank(value)) {
            throw new SQLException("Falta configurar el parámetro de base de datos: " + label);
        }
    }

    private static boolean isBlank(String value) {
        if (value == null) {
            return true;
        }
        return value.trim().isEmpty();
    }

    private static boolean isEmptyRaw(String value) {
        if (value == null) {
            return true;
        }
        return value.isEmpty();
    }
}
