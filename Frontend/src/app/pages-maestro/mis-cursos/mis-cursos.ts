import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { MisCursos } from '../../services/mis-cursos';
import { AlumnoSeccion, CursoDocente } from '../../models/curso-docente';

@Component({
  selector: 'app-mis-cursos',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './mis-cursos.html'
})
export class MisCursosPagina implements OnInit {

  cursos: CursoDocente[] = [];
  pagina = 1;
  tamano = 10;
  total = 0;

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  // Nomina del curso seleccionado
  cursoNomina: CursoDocente | null = null;
  alumnos: AlumnoSeccion[] = [];
  paginaAlumnos = 1;
  tamanoAlumnos = 10;
  totalAlumnos = 0;
  buscar = '';

  get totalPaginasAlumnos(): number {
    return Math.max(1, Math.ceil(this.totalAlumnos / this.tamanoAlumnos));
  }

  error = '';
  cargando = false;
  cargandoAlumnos = false;

  constructor(
    private misCursosService: MisCursos,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.listar();
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.misCursosService.listar(this.pagina, this.tamano).subscribe({
      next: (respuesta) => {
        this.cursos = respuesta.datos;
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
        this.error = e.error?.mensaje || 'No se pudieron cargar los cursos';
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

  verNomina(curso: CursoDocente) {
    this.error = '';
    this.cursoNomina = curso;
    this.buscar = '';
    this.paginaAlumnos = 1;
    this.listarAlumnos();
  }

  listarAlumnos() {
    if (!this.cursoNomina) {
      return;
    }

    this.cargandoAlumnos = true;
    this.detector.detectChanges();

    this.misCursosService.listarAlumnos(
      this.cursoNomina.idAsignacion, this.buscar.trim(),
      this.paginaAlumnos, this.tamanoAlumnos
    ).subscribe({
      next: (respuesta) => {
        this.alumnos = respuesta.datos;
        this.totalAlumnos = respuesta.total;
        this.cargandoAlumnos = false;

        if (this.paginaAlumnos > this.totalPaginasAlumnos) {
          this.paginaAlumnos = this.totalPaginasAlumnos;
          this.listarAlumnos();
          return;
        }
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudo cargar la nómina';
        this.cargandoAlumnos = false;
        this.detector.detectChanges();
      }
    });
  }

  buscarAlumnos() {
    this.paginaAlumnos = 1;
    this.listarAlumnos();
  }

  limpiarBusqueda() {
    this.buscar = '';
    this.buscarAlumnos();
  }

  cambiarPaginaAlumnos(nuevaPagina: number) {
    if (this.cargandoAlumnos || nuevaPagina < 1 ||
        nuevaPagina > this.totalPaginasAlumnos ||
        nuevaPagina === this.paginaAlumnos) {
      return;
    }
    this.paginaAlumnos = nuevaPagina;
    this.listarAlumnos();
  }

  cerrarNomina() {
    this.cursoNomina = null;
    this.alumnos = [];
    this.detector.detectChanges();
  }
}