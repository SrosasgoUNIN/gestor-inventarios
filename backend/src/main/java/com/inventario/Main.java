
// package com.inventario;

// public class Main {

//     public static void main(String[] args) {

//         try {
//             Servidor.iniciar();
//         } catch (Exception e) {
//             System.out.println("Error al iniciar el servidor: " + e.getMessage());
//         }
//     }
// }
package com.inventario;

public class Main {
    public static void main(String[] args) {
        try {
            Servidor.iniciar();
        } catch (Exception e) {
            System.out.println("Error al iniciar el servidor: " + e.getMessage());
        }
    }
}