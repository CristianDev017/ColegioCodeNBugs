import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Ponderaciones } from '../../services/ponderaciones';
import { MisCursos } from '../../services/mis-cursos';
import { Ponderacion, PeticionPonderacion } from '../../models/ponderacion';
import { CursoDocente } from '../../models/curso-docente';

@Component({
  selector: 'app-actividades-maestro',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './actividades.html'
})
export class ActividadesMaestroPagina implements OnInit {

  cursos: CursoDocente[] = [];
  idAsignacion = 0;

  actividades: Ponderacion[] = [];
  totalAsignado = 0;

  pagina = 1;
  tamano = 10;
  total = 0;

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  idEditar = 0;
  nombre = '';
  porcentaje: number | null = null;
  notaMaxima: number | null = null;

  mensaje = '';
  error = '';
  cargando = false;
  guardando = false;

  constructor(
    private ponderacionesService: Ponderaciones,
    private misCursosService: MisCursos,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.cargarCursos();
  }

  cargarCursos() {
    this.misCursosService.listar(1, 50).subscribe({
      next: (respuesta) => {
        this.cursos = respuesta.datos;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar los cursos';
        this.detector.detectChanges();
      }
    });
  }

  cambioCurso() {
    this.mensaje = '';
    this.error = '';
    this.pagina = 1;
    this.actividades = [];
    this.total = 0;
    this.totalAsignado = 0;
    this.limpiar();

    if (this.idAsignacion > 0) {
      this.listar();
    }
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.ponderacionesService.listar(
      this.idAsignacion, this.pagina, this.tamano
    ).subscribe({
      next: (respuesta) => {
        this.actividades = respuesta.datos;
        this.total = respuesta.total;
        this.totalAsignado = respuesta.totalAsignado;
        this.cargando = false;

        if (this.pagina > this.totalPaginas) {
          this.pagina = this.totalPaginas;
          this.listar();
          return;
        }
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar las actividades';
        this.cargando = false;
        this.detector.detectChanges();
      }
    });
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

    if (!this.nombre.trim() ||
        this.porcentaje === null || this.notaMaxima === null ||
        this.porcentaje <= 0 || this.porcentaje > 100 ||
        this.notaMaxima <= 0) {

      this.error = 'Completa los datos de la actividad correctamente';
      this.detector.detectChanges();
      return;
    }

    const datos: PeticionPonderacion = {
      idAsignacion: this.idAsignacion,
      nombre: this.nombre.trim(),
      porcentaje: this.porcentaje,
      notaMaxima: this.notaMaxima
    };

    this.guardando = true;
    this.detector.detectChanges();

    if (this.idEditar === 0) {

      this.ponderacionesService.crear(datos).subscribe({
        next: (respuesta) => {
          this.guardando = false;
          this.limpiar();
          this.mensaje = respuesta.mensaje;
          this.detector.detectChanges();
          this.listar();
        },
        error: (e) => {
          this.guardando = false;
          this.error = e.error?.mensaje || 'No se pudo crear la actividad';
          this.detector.detectChanges();
        }
      });

    } else {

      this.ponderacionesService.editar(this.idEditar, datos).subscribe({
        next: (respuesta) => {
          this.guardando = false;
          this.limpiar();
          this.mensaje = respuesta.mensaje;
          this.detector.detectChanges();
          this.listar();
        },
        error: (e) => {
          this.guardando = false;
          this.error = e.error?.mensaje || 'No se pudo actualizar la actividad';
          this.detector.detectChanges();
        }
      });
    }
  }

  seleccionar(actividad: Ponderacion) {
    if (this.guardando) {
      return;
    }

    this.idEditar = actividad.idPonderacion;
    this.nombre = actividad.nombre;
    this.porcentaje = actividad.porcentaje;
    this.notaMaxima = actividad.notaMaxima;

    this.mensaje = '';
    this.error = '';
    this.detector.detectChanges();
  }

  eliminar(actividad: Ponderacion) {
    if (this.guardando) {
      return;
    }

    if (!confirm('¿Quieres eliminar la actividad ' + actividad.nombre + '?')) {
      return;
    }

    this.mensaje = '';
    this.error = '';
    this.guardando = true;
    this.detector.detectChanges();

    this.ponderacionesService.eliminar(actividad.idPonderacion).subscribe({
      next: (respuesta) => {
        this.guardando = false;
        if (this.idEditar === actividad.idPonderacion) {
          this.limpiar();
        }
        this.mensaje = respuesta.mensaje;
        this.detector.detectChanges();
        this.listar();
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje || 'No se pudo eliminar la actividad';
        this.detector.detectChanges();
      }
    });
  }

  limpiar() {
    this.idEditar = 0;
    this.nombre = '';
    this.porcentaje = null;
    this.notaMaxima = null;
    this.detector.detectChanges();
  }
}