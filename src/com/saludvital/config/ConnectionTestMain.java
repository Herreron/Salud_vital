package com.saludvital.config;

// Clase ejecutable para probar la conexión JDBC hacia PostgreSQL desde consola
public class ConnectionTestMain {

    public static void main(String[] args) {
        System.out.println("Probando conexión JDBC con PostgreSQL...");
        boolean connected = DatabaseConnection.testConnection();
        if (connected) {
            System.out.println("Conexión exitosa con PostgreSQL.");
        } else {
            System.err.println("La prueba de conexión con PostgreSQL falló.");
        }
    }
}
