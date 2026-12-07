
package com.inventario;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;

public class Servidor {

    private static Inventario inventario = new Inventario();

    public static void iniciar() throws IOException {

        HttpServer servidor = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        servidor.createContext(
            "/api/productos",
            Servidor::manejarSolicitudes
        );

        servidor.start();

        System.out.println(
            "Servidor iniciado en http://localhost:8080"
        );
    }

    private static void manejarSolicitudes(HttpExchange intercambio)
            throws IOException {

        intercambio.getResponseHeaders().add(
            "Access-Control-Allow-Origin", "http://localhost:4200"
        );

        intercambio.getResponseHeaders().add(
            "Access-Control-Allow-Methods",
            "GET, POST, PUT, DELETE, OPTIONS"
        );

        intercambio.getResponseHeaders().add(
            "Access-Control-Allow-Headers", "Content-Type"
        );

        String metodo = intercambio.getRequestMethod();
        String ruta = intercambio.getRequestURI().getPath();

        if (metodo.equals("OPTIONS")) {
            intercambio.sendResponseHeaders(204, -1);
            intercambio.close();
            return;
        }

        String respuesta = "";

        try {


// CONSULTAR PRODUCTOS
if (metodo.equals("GET")) {

    // Buscar un producto por ID
    if (!ruta.equals("/api/productos")) {

        int id = Integer.parseInt(
            ruta.substring(ruta.lastIndexOf("/") + 1)
        );

        Producto producto = inventario.buscarProducto(id);

        if (producto != null) {

            respuesta = "{";
            respuesta += "\"id\":" + producto.getId() + ",";
            respuesta += "\"nombre\":\"" + producto.getNombre() + "\",";
            respuesta += "\"descripcion\":\"" + producto.getDescripcion() + "\",";
            respuesta += "\"precio\":" + producto.getPrecio() + ",";
            respuesta += "\"cantidad\":" + producto.getCantidad();
            respuesta += "}";

        } else {
            respuesta = "null";
        }

    } else {

        // Consultar todos los productos
        respuesta = "[";

        var productos = inventario.listarProductos();

        for (int i = 0; i < productos.size(); i++) {

            Producto producto = productos.get(i);

            respuesta += "{";
            respuesta += "\"id\":" + producto.getId() + ",";
            respuesta += "\"nombre\":\"" + producto.getNombre() + "\",";
            respuesta += "\"descripcion\":\"" + producto.getDescripcion() + "\",";
            respuesta += "\"precio\":" + producto.getPrecio() + ",";
            respuesta += "\"cantidad\":" + producto.getCantidad();
            respuesta += "}";

            if (i < productos.size() - 1) {
                respuesta += ",";
            }
        }

        respuesta += "]";
    }

            // REGISTRAR PRODUCTO
            } else if (metodo.equals("POST")) {

                String datos = leerCuerpo(intercambio);

                String nombre = datos.split("\"nombre\"\\s*:\\s*\"")[1]
                    .split("\"")[0];

                String descripcion = datos.split("\"descripcion\"\\s*:\\s*\"")[1]
                    .split("\"")[0];

                double precio = Double.parseDouble(
                    datos.split("\"precio\"\\s*:\\s*")[1]
                    .split("[,}]")[0].trim()
                );

                int cantidad = Integer.parseInt(
                    datos.split("\"cantidad\"\\s*:\\s*")[1]
                    .split("[,}]")[0].trim()
                );

                Producto producto = inventario.agregarProducto(
                    nombre,
                    descripcion,
                    precio,
                    cantidad
                );

                respuesta = "{";
                respuesta += "\"id\":" + producto.getId() + ",";
                respuesta += "\"nombre\":\"" + producto.getNombre() + "\",";
                respuesta += "\"descripcion\":\"" + producto.getDescripcion() + "\",";
                respuesta += "\"precio\":" + producto.getPrecio() + ",";
                respuesta += "\"cantidad\":" + producto.getCantidad();
                respuesta += "}";

            // ACTUALIZAR PRODUCTO
            } else if (metodo.equals("PUT")) {

                int id = Integer.parseInt(
                    ruta.substring(ruta.lastIndexOf("/") + 1)
                );

                String datos = leerCuerpo(intercambio);

                String nombre = datos.split("\"nombre\"\\s*:\\s*\"")[1]
                    .split("\"")[0];

                String descripcion = datos.split("\"descripcion\"\\s*:\\s*\"")[1]
                    .split("\"")[0];

                double precio = Double.parseDouble(
                    datos.split("\"precio\"\\s*:\\s*")[1]
                    .split("[,}]")[0].trim()
                );

                int cantidad = Integer.parseInt(
                    datos.split("\"cantidad\"\\s*:\\s*")[1]
                    .split("[,}]")[0].trim()
                );

                boolean actualizado = inventario.actualizarProducto(
                    id,
                    nombre,
                    descripcion,
                    precio,
                    cantidad
                );

                if (actualizado) {
                    respuesta = "Producto actualizado correctamente";
                } else {
                    respuesta = "Producto no encontrado";
                }

            // ELIMINAR PRODUCTO
            } else if (metodo.equals("DELETE")) {

                int id = Integer.parseInt(
                    ruta.substring(ruta.lastIndexOf("/") + 1)
                );

                boolean eliminado = inventario.eliminarProducto(id);

                if (eliminado) {
                    respuesta = "Producto eliminado correctamente";
                } else {
                    respuesta = "Producto no encontrado";
                }

            } else {

                respuesta = "Método no implementado";
            }

            enviarRespuesta(intercambio, 200, respuesta);

        } catch (Exception e) {

            e.printStackTrace();

            enviarRespuesta(
                intercambio,
                400,
                "Error al procesar la solicitud"
            );
        }
    }

    // ENVIAR RESPUESTA
    private static void enviarRespuesta(
            HttpExchange intercambio,
            int codigo,
            String respuesta) throws IOException {

        byte[] datos = respuesta.getBytes(StandardCharsets.UTF_8);

        intercambio.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8"
        );

        intercambio.sendResponseHeaders(codigo, datos.length);

        intercambio.getResponseBody().write(datos);

        intercambio.close();
    }

    // LEER DATOS RECIBIDOS
    private static String leerCuerpo(HttpExchange intercambio)
            throws IOException {

        InputStream entrada = intercambio.getRequestBody();

        return new String(
            entrada.readAllBytes(),
            StandardCharsets.UTF_8
        );
    }
}
