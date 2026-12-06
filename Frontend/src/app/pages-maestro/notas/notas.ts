import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Notas } from '../../services/notas';
import { Ponderaciones } from '../../services/ponderaciones';
import { MisCursos } from '../../services/mis-cursos';
import { NotaAlumno, RegistroNota } from '../../models/nota';
import { Ponderacion } from '../../models/ponderacion';
import { CursoDocente } from '../../models/curso-docente';

@Component({
  selector: 'app-notas-maestro',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './notas.html'
})
export class NotasPagina implements OnInit {

  cursos: CursoDocente[] = [];
  idAsignacion = 0;

  actividades: Ponderacion[] = [];
  idPonderacion = 0;

  alumnos: NotaAlumno[] = [];
  valores: { [idInscripcion: number]: number | null } = {};

  pagina = 1;
  tamano = 50;
  total = 0;
  buscar = '';

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  mensaje = '';
  error = '';
  cargando = false;
  guardando = false;

  constructor(
    private notasService: Notas,
    private ponderacionesService: Ponderaciones,
    private misCursosService: MisCursos,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.cargarCursos();
  }

  // Punteo de la actividad elegida, es el maximo que se puede poner
  get punteo(): number {
    const actividad = this.actividades.find(a => a.idPonderacion === this.idPonderacion);
    return actividad ? actividad.punteo : 0;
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
    this.actividades = [];
    this.idPonderacion = 0;
    this.limpiarLista();

    if (this.idAsignacion > 0) {
      this.ponderacionesService.listar(this.idAsignacion, 1, 50).subscribe({
        next: (respuesta) => {
          this.actividades = respuesta.datos;
          this.detector.detectChanges();
        },
        error: (e) => {
          this.error = e.error?.mensaje || 'No se pudieron cargar las actividades';
          this.detector.detectChanges();
        }
      });
    }
    this.detector.detectChanges();
  }

  cambioActividad() {
    this.mensaje = '';
    this.error = '';
    this.buscar = '';
    this.limpiarLista();

    if (this.idPonderacion > 0) {
      this.listar();
    }
    this.detector.detectChanges();
  }

  limpiarLista() {
    this.pagina = 1;
    this.alumnos = [];
    this.valores = {};
    this.total = 0;
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.notasService.listar(
      this.idPonderacion, this.buscar.trim(), this.pagina, this.tamano
    ).subscribe({
      next: (respuesta) => {
        this.alumnos = respuesta.datos;
        this.total = respuesta.total;
        this.cargando = false;

        this.valores = {};
        for (const alumno of respuesta.datos) {
          this.valores[alumno.idInscripcion] = alumno.valor;
        }

        if (this.pagina > this.totalPaginas) {
          this.pagina = this.totalPaginas;
          this.listar();
          return;
        }
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar las notas';
        this.cargando = false;
        this.detector.detectChanges();
      }
    });
  }

  buscarAlumnos() {
    this.pagina = 1;
    this.listar();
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

  // Se guardan los estudiantes de esta pagina que tengan una nota escrita
  guardar() {
    if (this.guardando) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    const registros: RegistroNota[] = [];

    for (const alumno of this.alumnos) {
      const valor = this.valores[alumno.idInscripcion];

      if (valor === null || valor === undefined) {
        continue;
      }

      if (valor < 0 || valor > this.punteo) {
        this.error = 'Las notas deben estar entre 0 y ' + this.punteo;
        this.detector.detectChanges();
        return;
      }

      registros.push({ idInscripcion: alumno.idInscripcion, valor });
    }

    if (registros.length === 0) {
      this.error = 'Escribe la nota de al menos un estudiante';
      this.detector.detectChanges();
      return;
    }

    this.guardando = true;
    this.detector.detectChanges();

    this.notasService.guardar(this.idPonderacion, registros).subscribe({
      next: (respuesta) => {
        this.guardando = false;
        this.mensaje = respuesta.mensaje;
        this.detector.detectChanges();
        this.listar();
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje || 'No se pudieron guardar las notas';
        this.detector.detectChanges();
      }
    });
  }
}