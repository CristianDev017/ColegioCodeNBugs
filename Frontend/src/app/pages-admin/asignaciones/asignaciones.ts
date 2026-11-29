
import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import {
  Asignaciones,
  MaestroOpcion
} from '../../services/asignaciones';

import { Seccion } from '../../models/seccion';

import {
  AsignacionMaestro,
  PeticionAsignacionMaestro,
  CursoAsignacion
} from '../../models/asignacion-maestro';

@Component({
  selector: 'app-asignaciones',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './asignaciones.html'
})
export class AsignacionesPagina implements OnInit {

  asignaciones: AsignacionMaestro[] = [];
  maestros: MaestroOpcion[] = [];
  cursos: CursoAsignacion[] = [];
  secciones: Seccion[] = [];

  pagina = 1;
  tamano = 10;
  total = 0;

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  idEditar = 0;
  idEmpleado = 0;
  idCurriculoCurso = 0;
  idSeccion = 0;

  mensaje = '';
  error = '';

  cargando = false;
  guardando = false;

  constructor(
    private asignacionesService: Asignaciones,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.listar();
    this.cargarMaestros();
    this.cargarCursos();
    this.cargarSecciones();
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.asignacionesService.listar(
      this.pagina, this.tamano
    ).subscribe({
      next: (respuesta) => {
        this.asignaciones = respuesta.datos;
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
        this.cargando = false;
        this.error = e.error?.mensaje ||
          'No se pudieron cargar las asignaciones';
        this.detector.detectChanges();
      }
    });
  }

  cambiarPagina(nuevaPagina: number) {
    if (
      this.cargando ||
      nuevaPagina < 1 ||
      nuevaPagina > this.totalPaginas ||
      nuevaPagina === this.pagina
    ) {
      return;
    }

    this.pagina = nuevaPagina;
    this.listar();
  }

  cargarMaestros() {
    this.asignacionesService.listarMaestros().subscribe({
      next: (datos) => {
        this.maestros = datos;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje ||
          'No se pudieron cargar los maestros';
        this.detector.detectChanges();
      }
    });
  }

  cargarCursos() {
    this.asignacionesService.listarCursos().subscribe({
      next: (datos) => {
        this.cursos = datos;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje ||
          'No se pudieron cargar los cursos';
        this.detector.detectChanges();
      }
    });
  }

  cargarSecciones() {
    this.asignacionesService.listarSecciones().subscribe({
      next: (datos) => {
        this.secciones = datos;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje ||
          'No se pudieron cargar las secciones';
        this.detector.detectChanges();
      }
    });
  }

  seccionesDisponibles(): Seccion[] {
    const curso = this.cursos.find(
      c => c.idCurriculoCurso === this.idCurriculoCurso
    );

    if (!curso) {
      return [];
    }

    return this.secciones.filter(seccion =>
      seccion.idGrado === curso.idGrado &&
      seccion.idCiclo === curso.idCiclo &&
      (seccion.activo || seccion.idSeccion === this.idSeccion) &&
      seccion.estadoCiclo !== 'CERRADO'
    );
  }

  cambiarCurso() {
    this.idSeccion = 0;
    this.detector.detectChanges();
  }

  guardar() {
    if (this.guardando) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    if (
      this.idEmpleado <= 0 ||
      this.idCurriculoCurso <= 0 ||
      this.idSeccion <= 0
    ) {
      this.error = 'Completa todos los campos';
      this.detector.detectChanges();
      return;
    }

    const datos: PeticionAsignacionMaestro = {
      idEmpleado: this.idEmpleado,
      idCurriculoCurso: this.idCurriculoCurso,
      idSeccion: this.idSeccion
    };

    this.guardando = true;
    this.detector.detectChanges();

    if (this.idEditar === 0) {

      this.asignacionesService.crear(datos).subscribe({
        next: () => {
          this.guardando = false;
          this.limpiar();
          this.mensaje = 'Asignación creada correctamente';
          this.detector.detectChanges();
          this.listar();
        },
        error: (e) => {
          this.guardando = false;
          this.error = e.error?.mensaje ||
            'No se pudo crear la asignación';
          this.detector.detectChanges();
        }
      });

    } else {

      this.asignacionesService.editar(
        this.idEditar, datos
      ).subscribe({
        next: () => {
          this.guardando = false;
          this.limpiar();
          this.mensaje = 'Asignación actualizada correctamente';
          this.detector.detectChanges();
          this.listar();
        },
        error: (e) => {
          this.guardando = false;
          this.error = e.error?.mensaje ||
            'No se pudo actualizar la asignación';
          this.detector.detectChanges();
        }
      });
    }
  }

  seleccionar(asignacion: AsignacionMaestro) {
    if (this.guardando) {
      return;
    }

    this.idEditar = asignacion.idAsignacion;
    this.idEmpleado = asignacion.idEmpleado;
    this.idCurriculoCurso = asignacion.idCurriculoCurso;
    this.idSeccion = asignacion.idSeccion;

    this.mensaje = '';
    this.error = '';
    this.detector.detectChanges();
  }

  eliminar(asignacion: AsignacionMaestro) {
    if (this.guardando) {
      return;
    }

    if (!confirm('¿Eliminar esta asignación?')) {
      return;
    }

    this.mensaje = '';
    this.error = '';
    this.guardando = true;
    this.detector.detectChanges();

    this.asignacionesService.eliminar(
      asignacion.idAsignacion
    ).subscribe({
      next: () => {
        this.guardando = false;

        if (this.idEditar === asignacion.idAsignacion) {
          this.limpiar();
        }

        this.mensaje = 'Asignación eliminada correctamente';
        this.detector.detectChanges();
        this.listar();
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje ||
          'No se pudo eliminar la asignación';
        this.detector.detectChanges();
      }
    });
  }

  limpiar() {
    this.idEditar = 0;
    this.idEmpleado = 0;
    this.idCurriculoCurso = 0;
    this.idSeccion = 0;
    this.detector.detectChanges();
  }
}
