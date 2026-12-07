import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Prestamos } from '../../services/prestamos';
import { Prestamo, PeticionPrestamo, Prestatario } from '../../models/prestamo';
import { Libro } from '../../models/libro';

@Component({
  selector: 'app-prestamos',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './prestamos.html'
})
export class PrestamosPagina implements OnInit {

  prestamos: Prestamo[] = [];
  libros: Libro[] = [];
  prestatarios: Prestatario[] = [];

  pagina = 1;
  tamano = 10;
  total = 0;
  buscar = '';

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  codigo = '';
  idLibro = 0;

  mensaje = '';
  error = '';
  cargando = false;
  guardando = false;

  constructor(
    private prestamosService: Prestamos,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.cargarLibros();
    this.cargarPrestatarios();
    this.listar();
  }

  cargarPrestatarios() {
    this.prestamosService.listarPrestatarios().subscribe({
      next: (respuesta) => {
        this.prestatarios = respuesta;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar los estudiantes y maestros';
        this.detector.detectChanges();
      }
    });
  }

  cargarLibros() {
    this.prestamosService.listarLibrosDisponibles().subscribe({
      next: (respuesta) => {
        this.libros = respuesta;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar los libros';
        this.detector.detectChanges();
      }
    });
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.prestamosService.listar(this.buscar.trim(), this.pagina, this.tamano).subscribe({
      next: (respuesta) => {
        this.prestamos = respuesta.datos;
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
        this.error = e.error?.mensaje || 'No se pudieron cargar los préstamos';
        this.cargando = false;
        this.detector.detectChanges();
      }
    });
  }

  buscarPrestamos() {
    this.pagina = 1;
    this.listar();
  }

  limpiarBusqueda() {
    this.buscar = '';
    this.buscarPrestamos();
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

    if (!this.codigo.trim() || this.idLibro === 0) {
      this.error = 'Selecciona a quien se le presta y el libro';
      this.detector.detectChanges();
      return;
    }

    const datos: PeticionPrestamo = {
      codigo: this.codigo.trim(),
      idLibro: this.idLibro
    };

    this.guardando = true;
    this.detector.detectChanges();

    this.prestamosService.crear(datos).subscribe({
      next: (respuesta) => {
        this.guardando = false;
        this.limpiar();
        this.mensaje = respuesta.mensaje;
        this.detector.detectChanges();
        this.cargarLibros();
        this.pagina = 1;
        this.listar();
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje || 'No se pudo registrar el préstamo';
        this.detector.detectChanges();
      }
    });
  }

  limpiar() {
    this.codigo = '';
    this.idLibro = 0;
    this.detector.detectChanges();
  }
}