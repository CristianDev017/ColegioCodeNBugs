import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Inscripciones } from '../../services/inscripciones';
import { Inscripcion, OpcionEstudiante, OpcionSeccionInscripcion } from '../../models/inscripcion';

@Component({
  selector: 'app-inscripciones',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './inscripciones.html'
})
export class InscripcionesPagina implements OnInit {

  inscripciones: Inscripcion[] = [];
  secciones: OpcionSeccionInscripcion[] = [];
  pagina = 1;
  tamano = 10;
  total = 0;
  buscar = '';

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  idEditar = 0;
  anioEditar = 0;
  idSeccionActual = 0;
  estudianteEditar = '';

  estudiantes: OpcionEstudiante[] = [];
  carnet = '';
  idSeccion = 0;

  mensaje = '';
  error = '';
  cargando = false;
  guardando = false;

  constructor(
    private inscripcionesService: Inscripciones,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.cargarSecciones();
    this.cargarEstudiantes();
    this.listar();
  }

  // Al cambiar de seccion solo se muestran las del mismo ciclo
  get seccionesDisponibles(): OpcionSeccionInscripcion[] {
    if (this.idEditar === 0) {
      return this.secciones;
    }

    return this.secciones.filter(
      (s) => s.anio === this.anioEditar && s.idSeccion !== this.idSeccionActual
    );
  }

  cargarSecciones() {
    this.inscripcionesService.listarSecciones().subscribe({
      next: (respuesta) => {
        this.secciones = respuesta;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar las secciones';
        this.detector.detectChanges();
      }
    });
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.inscripcionesService.listar(this.buscar.trim(), this.pagina, this.tamano).subscribe({
      next: (respuesta) => {
        this.inscripciones = respuesta.datos;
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
        this.error = e.error?.mensaje || 'No se pudieron cargar las inscripciones';
        this.cargando = false;
        this.detector.detectChanges();
      }
    });
  }

  // La lista depende de la seccion, no salen los ya inscritos en ese ciclo
  cargarEstudiantes() {
    this.inscripcionesService.listarEstudiantes('', this.idSeccion).subscribe({
      next: (respuesta) => {
        this.estudiantes = respuesta;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar los estudiantes';
        this.detector.detectChanges();
      }
    });
  }

  cambioSeccion() {
    this.carnet = '';

    if (this.idEditar === 0) {
      this.cargarEstudiantes();
    }
  }

  buscarInscripciones() {
    this.pagina = 1;
    this.listar();
  }

  limpiarBusqueda() {
    this.buscar = '';
    this.buscarInscripciones();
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

    if (this.idEditar === 0 && !this.carnet) {
      this.error = 'Selecciona un estudiante';
      this.detector.detectChanges();
      return;
    }

    if (!this.idSeccion) {
      this.error = 'Selecciona una sección';
      this.detector.detectChanges();
      return;
    }

    this.guardando = true;
    this.detector.detectChanges();

    if (this.idEditar === 0) {
      this.inscripcionesService.crear({
        carnet: this.carnet,
        idSeccion: this.idSeccion
      }).subscribe({
        next: () => {
          this.guardando = false;
          this.limpiar();
          this.mensaje = 'Estudiante inscrito correctamente';
          this.detector.detectChanges();
          this.cargarSecciones();
          this.cargarEstudiantes();
          this.listar();
        },
        error: (e) => {
          this.guardando = false;
          this.error = e.error?.mensaje || 'No se pudo inscribir al estudiante';
          this.detector.detectChanges();
        }
      });
    } else {
      this.inscripcionesService.cambiarSeccion(this.idEditar, this.idSeccion).subscribe({
        next: () => {
          this.guardando = false;
          this.limpiar();
          this.mensaje = 'Sección actualizada correctamente';
          this.detector.detectChanges();
          this.cargarSecciones();
          this.listar();
        },
        error: (e) => {
          this.guardando = false;
          this.error = e.error?.mensaje || 'No se pudo cambiar la sección';
          this.detector.detectChanges();
        }
      });
    }
  }

  seleccionar(inscripcion: Inscripcion) {
    this.mensaje = '';
    this.error = '';

    this.idEditar = inscripcion.idInscripcion;
    this.anioEditar = inscripcion.anio;
    this.idSeccionActual = inscripcion.idSeccion;
    this.estudianteEditar = inscripcion.carnet + ' - ' + inscripcion.estudiante;
    this.idSeccion = 0;
    this.carnet = '';

    this.detector.detectChanges();
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  cambiarEstado(inscripcion: Inscripcion, nuevoEstado: string) {
    if (this.guardando) {
      return;
    }

    const accion = nuevoEstado === 'ACTIVA' ? 'reactivar' : 'retirar';

    if (!confirm(
      '¿Quieres ' + accion + ' la inscripción de ' + inscripcion.estudiante + '?'
    )) {
      return;
    }

    this.mensaje = '';
    this.error = '';
    this.guardando = true;
    this.detector.detectChanges();

    this.inscripcionesService.cambiarEstado(
      inscripcion.idInscripcion, nuevoEstado
    ).subscribe({
      next: () => {
        this.guardando = false;
        this.mensaje = 'Estado actualizado correctamente';
        this.detector.detectChanges();
        this.cargarSecciones();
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
    this.anioEditar = 0;
    this.idSeccionActual = 0;
    this.estudianteEditar = '';
    this.carnet = '';
    this.idSeccion = 0;

    this.detector.detectChanges();
  }
}