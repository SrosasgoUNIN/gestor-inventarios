
export interface Producto {
  id: number;
  nombre: string;
  descripcion: string;
  precio: number;
  cantidad: number;
}

//Producto define qué información tiene cada producto. 
//Así Angular sabe que recibirá un ID, nombre, descripción, precio y cantidad.