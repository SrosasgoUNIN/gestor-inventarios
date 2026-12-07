
package com.inventario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Inventario {

    // Consultar todos los productos
    public List<Producto> listarProductos() {

        List<Producto> productos = new ArrayList<>();

        String sql = "SELECT * FROM Productos";

        try (Connection conexion = Conexion.conectar()) {

            if (conexion == null) return productos;

            try (PreparedStatement consulta = conexion.prepareStatement(sql);
                 ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {

                    Producto producto = new Producto(
                        resultado.getInt("id"),
                        resultado.getString("nombre"),
                        resultado.getString("descripcion"),
                        resultado.getDouble("precio"),
                        resultado.getInt("cantidad")
                    );

                    productos.add(producto);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al listar productos: " + e.getMessage());
        }

        return productos;
    }

    // Buscar un producto por ID
    public Producto buscarProducto(int id) {

        String sql = "SELECT * FROM Productos WHERE id = ?";

        try (Connection conexion = Conexion.conectar()) {

            if (conexion == null) return null;

            try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setInt(1, id);

                try (ResultSet resultado = consulta.executeQuery()) {

                    if (resultado.next()) {

                        return new Producto(
                            resultado.getInt("id"),
                            resultado.getString("nombre"),
                            resultado.getString("descripcion"),
                            resultado.getDouble("precio"),
                            resultado.getInt("cantidad")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar producto: " + e.getMessage());
        }

        return null;
    }

    // Registrar producto
    public Producto agregarProducto(
            String nombre,
            String descripcion,
            double precio,
            int cantidad) {

        String sql = "INSERT INTO Productos (nombre, descripcion, precio, cantidad) VALUES (?, ?, ?, ?)";

        try (Connection conexion = Conexion.conectar()) {

            if (conexion == null) return null;

            try (PreparedStatement consulta = conexion.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                consulta.setString(1, nombre);
                consulta.setString(2, descripcion);
                consulta.setDouble(3, precio);
                consulta.setInt(4, cantidad);

                consulta.executeUpdate();

                try (ResultSet resultado = consulta.getGeneratedKeys()) {

                    if (resultado.next()) {

                        int id = resultado.getInt(1);

                        return new Producto(
                            id, nombre, descripcion, precio, cantidad
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al agregar producto: " + e.getMessage());
        }

        return null;
    }

    // Actualizar producto
    public boolean actualizarProducto(
            int id,
            String nombre,
            String descripcion,
            double precio,
            int cantidad) {

        String sql = "UPDATE Productos SET nombre = ?, descripcion = ?, precio = ?, cantidad = ? WHERE id = ?";

        try (Connection conexion = Conexion.conectar()) {

            if (conexion == null) return false;

            try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setString(1, nombre);
                consulta.setString(2, descripcion);
                consulta.setDouble(3, precio);
                consulta.setInt(4, cantidad);
                consulta.setInt(5, id);

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al actualizar producto: " + e.getMessage());
        }

        return false;
    }

    // Eliminar producto
    public boolean eliminarProducto(int id) {

        String sql = "DELETE FROM Productos WHERE id = ?";

        try (Connection conexion = Conexion.conectar()) {

            if (conexion == null) return false;

            try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setInt(1, id);

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al eliminar producto: " + e.getMessage());
        }

        return false;
    }
}
