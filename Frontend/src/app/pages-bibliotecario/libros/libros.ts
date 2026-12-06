import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Libros } from '../../services/libros';
import { Libro, PeticionLibro } from '../../models/libro';

@Component({
  selector: 'app-libros',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './libros.html'
})
export class LibrosPagina implements OnInit {

  libros: Libro[] = [];

  pagina = 1;
  tamano = 10;
  total = 0;
  buscar = '';

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  idEditar = 0;
  titulo = '';
  autor = '';
  editorial = '';
  cantidadTotal: number | null = null;

  mensaje = '';
  error = '';
  cargando = false;
  guardando = false;

  constructor(
    private librosService: Libros,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.listar();
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.librosService.listar(this.buscar.trim(), this.pagina, this.tamano).subscribe({
      next: (respuesta) => {
        this.libros = respuesta.datos;
        this.total = respuesta.total;
        this.cargando = false;

        if (this.pagina > this.totalPaginas) {
          this.pagina = this.totalPaginas;
          this.listar();
          return;
        }
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar los libros';
        this.cargando = false;
        this.detector.detectChanges();
      }
    });
  }

  buscarLibros() {
    this.pagina = 1;
    this.listar();
  }

  limpiarBusqueda() {
    this.buscar = '';
    this.buscarLibros();
  }

  cambiarPagina(nuevaPagina: number) {
    if (this.cargando || nuevaPagina < 1 || nuevaPagina > this.totalPaginas ||
        nuevaPagina === this.pagina) {
      return;
    }
    this.pagina = nuevaPagina;
    this.listar();
  }

  guardar() {
    if (this.guardando) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    if (!this.titulo.trim() || !this.autor.trim() || !this.editorial.trim() ||
        this.cantidadTotal === null || this.cantidadTotal < 1) {

      this.error = 'Completa los datos del libro correctamente';
      this.detector.detectChanges();
      return;
    }

    const datos: PeticionLibro = {
      titulo: this.titulo.trim(),
      autor: this.autor.trim(),
      editorial: this.editorial.trim(),
      cantidadTotal: this.cantidadTotal
    };

    this.guardando = true;
    this.detector.detectChanges();

    if (this.idEditar === 0) {

      this.librosService.crear(datos).subscribe({
        next: (respuesta) => {
          this.guardando = false;
          this.limpiar();
          this.mensaje = respuesta.mensaje;
          this.detector.detectChanges();
          this.listar();
        },
        error: (e) => {
          this.guardando = false;
          this.error = e.error?.mensaje || 'No se pudo registrar el libro';
          this.detector.detectChanges();
        }
      });

    } else {

      this.librosService.editar(this.idEditar, datos).subscribe({
        next: (respuesta) => {
          this.guardando = false;
          this.limpiar();
          this.mensaje = respuesta.mensaje;
          this.detector.detectChanges();
          this.listar();
        },
        error: (e) => {
          this.guardando = false;
          this.error = e.error?.mensaje || 'No se pudo actualizar el libro';
          this.detector.detectChanges();
        }
      });
    }
  }

  seleccionar(libro: Libro) {
    if (this.guardando) {
      return;
    }

    this.idEditar = libro.idLibro;
    this.titulo = libro.titulo;
    this.autor = libro.autor;
    this.editorial = libro.editorial;
    this.cantidadTotal = libro.cantidadTotal;

    this.mensaje = '';
    this.error = '';
    this.detector.detectChanges();
  }

  cambiarEstado(libro: Libro) {
    if (this.guardando) {
      return;
    }

    const activo = !libro.activo;
    const accion = activo ? 'activar' : 'desactivar';

    if (!confirm('¿Quieres ' + accion + ' el libro ' + libro.titulo + '?')) {
      return;
    }

    this.mensaje = '';
    this.error = '';
    this.guardando = true;
    this.detector.detectChanges();

    this.librosService.cambiarEstado(libro.idLibro, activo).subscribe({
      next: (respuesta) => {
        this.guardando = false;
        this.mensaje = respuesta.mensaje;
        this.detector.detectChanges();
        this.listar();
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje || 'No se pudo cambiar el estado';
        this.detector.detectChanges();
      }
    });
  }

  limpiar() {
    this.idEditar = 0;
    this.titulo = '';
    this.autor = '';
    this.editorial = '';
    this.cantidadTotal = null;
    this.detector.detectChanges();
  }
}