
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ProductoService } from './services/producto';
import { Producto } from './models/producto';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {

  productos: Producto[] = [];

  mostrarFormulario = false;
  editando = false;
  productoId = 0;
  idBusqueda = 0;

  nuevoProducto: Producto = {
    id: 0,
    nombre: '',
    descripcion: '',
    precio: 0,
    cantidad: 0
  };

  constructor(
    private productoService: ProductoService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.cargarProductos();
  }

  // Consultar todos los productos
  cargarProductos(): void {
    this.productoService.listar().subscribe({
      next: (datos) => {
        this.productos = datos;
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Error al consultar productos:', error);
      }
    });
  }

  // Buscar producto por ID
  buscarProducto(): void {

    if (this.idBusqueda <= 0) {
      alert('Ingresa un ID válido');
      return;
    }

    this.productoService.buscar(this.idBusqueda).subscribe({
      next: (producto) => {
        if (producto) {
          this.productos = [producto];
        } else {
          this.productos = [];
          alert('Producto no encontrado');
        }

        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Error al buscar producto:', error);
        this.productos = [];
        this.cdr.markForCheck();
        alert('No se pudo realizar la búsqueda');
      }
    });
  }

  // Mostrar formulario
  nuevoRegistro(): void {
    this.limpiarFormulario();
    this.editando = false;
    this.mostrarFormulario = true;
  }

  // Registrar producto
  agregarProducto(): void {
    this.productoService.agregar(this.nuevoProducto).subscribe({
      next: () => {
        alert('Producto registrado correctamente');
        this.limpiarFormulario();
        this.mostrarFormulario = false;
        this.cargarProductos();
      },
      error: (error) => {
        console.error('Error al registrar producto:', error);
      }
    });
  }

  // Cargar producto para editar
  editarProducto(producto: Producto): void {
    this.editando = true;
    this.productoId = producto.id;
    this.nuevoProducto = { ...producto };
    this.mostrarFormulario = true;
  }

  // Actualizar producto
  actualizarProducto(): void {
    this.productoService.actualizar(
      this.productoId,
      this.nuevoProducto
    ).subscribe({
      next: () => {
        alert('Producto actualizado correctamente');
        this.limpiarFormulario();
        this.editando = false;
        this.mostrarFormulario = false;
        this.cargarProductos();
      },
      error: (error) => {
        console.error('Error al actualizar producto:', error);
      }
    });
  }

  // Eliminar producto
  eliminarProducto(id: number): void {
    const confirmar = confirm('¿Deseas eliminar este producto?');

    if (!confirmar) {
      return;
    }

    this.productoService.eliminar(id).subscribe({
      next: () => {
        alert('Producto eliminado correctamente');
        this.cargarProductos();
      },
      error: (error) => {
        console.error('Error al eliminar producto:', error);
      }
    });
  }

  // Limpiar formulario
  limpiarFormulario(): void {
    this.nuevoProducto = {
      id: 0,
      nombre: '',
      descripcion: '',
      precio: 0,
      cantidad: 0
    };

    this.productoId = 0;
  }
}
