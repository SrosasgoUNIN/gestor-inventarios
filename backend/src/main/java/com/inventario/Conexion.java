
package com.inventario;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    public static Connection conectar() {

        String url = "jdbc:sqlserver://localhost:1433;"
                   + "databaseName=GestorInventario;"
                   + "encrypt=true;"
                   + "trustServerCertificate=true;"
                   + "integratedSecurity=true;";

        try {

            Connection conexion = DriverManager.getConnection(url);

            System.out.println("Conexión exitosa a SQL Server");

            return conexion;

        } catch (SQLException e) {

            System.out.println("Error de conexión: " + e.getMessage());

            return null;
        }
    }
}
