import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Asistencia } from '../../services/asistencia';
import { MisCursos } from '../../services/mis-cursos';
import { AsistenciaAlumno, HistorialAsistencia, RegistroAsistencia } from '../../models/asistencia';
import { CursoDocente } from '../../models/curso-docente';

@Component({
  selector: 'app-asistencia',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './asistencia.html'
})
export class AsistenciaPagina implements OnInit {

  cursos: CursoDocente[] = [];
  idAsignacion = 0;

  alumnos: AsistenciaAlumno[] = [];
  estados: { [idInscripcion: number]: string } = {};
  fecha = '';

  pagina = 1;
  tamano = 50;
  total = 0;
  buscar = '';

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  historial: HistorialAsistencia[] = [];
  paginaHistorial = 1;
  tamanoHistorial = 20;
  totalHistorial = 0;

  get totalPaginasHistorial(): number {
    return Math.max(1, Math.ceil(this.totalHistorial / this.tamanoHistorial));
  }

  mensaje = '';
  error = '';
  cargando = false;
  guardando = false;

  constructor(
    private asistenciaService: Asistencia,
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
    this.buscar = '';
    this.alumnos = [];
    this.total = 0;
    this.historial = [];
    this.totalHistorial = 0;
    this.paginaHistorial = 1;

    if (this.idAsignacion > 0) {
      this.listar();
      this.listarHistorial();
    }
    this.detector.detectChanges();
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.asistenciaService.listar(
      this.idAsignacion, this.buscar.trim(), this.pagina, this.tamano
    ).subscribe({
      next: (respuesta) => {
        this.alumnos = respuesta.datos;
        this.total = respuesta.total;
        this.fecha = respuesta.fecha;
        this.cargando = false;

        this.estados = {};
        for (const alumno of respuesta.datos) {
          if (!alumno.estado) {
            this.estados[alumno.idInscripcion] = '';
          }
        }

        if (this.pagina > this.totalPaginas) {
          this.pagina = this.totalPaginas;
          this.listar();
          return;
        }
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudo cargar la asistencia';
        this.cargando = false;
        this.detector.detectChanges();
      }
    });
  }

  listarHistorial() {
    this.asistenciaService.historial(
      this.idAsignacion, this.buscar.trim(), this.paginaHistorial, this.tamanoHistorial
    ).subscribe({
      next: (respuesta) => {
        this.historial = respuesta.datos;
        this.totalHistorial = respuesta.total;

        if (this.paginaHistorial > this.totalPaginasHistorial) {
          this.paginaHistorial = this.totalPaginasHistorial;
          this.listarHistorial();
          return;
        }
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudo cargar el historial';
        this.detector.detectChanges();
      }
    });
  }

  cambiarPaginaHistorial(nuevaPagina: number) {
    if (nuevaPagina < 1 || nuevaPagina > this.totalPaginasHistorial ||
        nuevaPagina === this.paginaHistorial) {
      return;
    }
    this.paginaHistorial = nuevaPagina;
    this.listarHistorial();
  }

  // El boton solo sale si en esta pagina queda alguien sin asistencia de hoy
  hayPendientes(): boolean {
    return this.alumnos.some(a => !a.estado);
  }

  textoEstado(estado: string): string {
    if (estado === 'PRESENTE') {
      return 'Presente';
    }
    if (estado === 'AUSENTE') {
      return 'Ausente';
    }
    return 'Tardanza';
  }

  buscarAlumnos() {
    this.pagina = 1;
    this.paginaHistorial = 1;
    this.listar();
    this.listarHistorial();
  }

  limpiarBusqueda() {
    this.buscar = '';
    this.buscarAlumnos();
  }

  cambiarPagina(nuevaPagina: number) {
    if (this.cargando || nuevaPagina < 1 || nuevaPagina > this.totalPaginas ||
        nuevaPagina === this.pagina) {
      return;
    }
    this.pagina = nuevaPagina;
    this.listar();
  }

  // Se guardan los estudiantes de esta pagina que tengan un estado elegido
  guardar() {
    if (this.guardando) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    const registros: RegistroAsistencia[] = [];

    for (const alumno of this.alumnos) {
      const estado = this.estados[alumno.idInscripcion];

      if (!alumno.estado && estado) {
        registros.push({ idInscripcion: alumno.idInscripcion, estado });
      }
    }

    if (registros.length === 0) {
      this.error = 'Selecciona la asistencia de al menos un estudiante';
      this.detector.detectChanges();
      return;
    }

    this.guardando = true;
    this.detector.detectChanges();

    this.asistenciaService.guardar(this.idAsignacion, registros).subscribe({
      next: (respuesta) => {
        this.guardando = false;
        this.mensaje = respuesta.mensaje;
        this.detector.detectChanges();
        this.listar();
        this.listarHistorial();
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje || 'No se pudo guardar la asistencia';
        this.detector.detectChanges();
      }
    });
  }
}