
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Curriculos } from '../../services/curriculos';

import {
  Curriculo,
  CursoCurriculo,
  OpcionGradoCurriculo,
  PeticionCurriculo
} from '../../models/curriculo';

@Component({
  selector: 'app-curriculos',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './curriculos.html'
})
export class CurriculosPagina implements OnInit {

  curriculos: Curriculo[] = [];
  opciones: OpcionGradoCurriculo[] = [];
  cursosDisponibles: CursoCurriculo[] = [];
  cursosAsignados: CursoCurriculo[] = [];

  pagina = 1;
  tamano = 10;
  total = 0;

  paginaCursos = 1;
  tamanoCursos = 10;
  totalCursos = 0;

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  get totalPaginasCursos(): number {
    return Math.max(1, Math.ceil(this.totalCursos / this.tamanoCursos));
  }

  idCiclo = 0;
  idGrado = 0;
  idCurriculo = 0;
  idCurso = 0;

  seleccionado: Curriculo | null = null;

  mensaje = '';
  error = '';

  cargando = false;
  cargandoCursos = false;
  guardando = false;

  private solicitudCursos = 0;

  constructor(
    private curriculosService: Curriculos,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.listarCurriculos();
    this.cargarOpciones();
    this.cargarCursosDisponibles();
  }

  listarCurriculos() {
    this.cargando = true;
    this.detector.detectChanges();

    this.curriculosService.listar(this.pagina, this.tamano).subscribe({
      next: (respuesta) => {
        this.curriculos = respuesta.datos;
        this.total = respuesta.total;
        this.cargando = false;

        if (this.pagina > this.totalPaginas) {
          this.pagina = this.totalPaginas;
          this.listarCurriculos();
          return;
        }

        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje ||
          'Error al consultar los curriculos';
        this.cargando = false;
        this.detector.detectChanges();
      }
    });
  }

  cambiarPagina(nuevaPagina: number) {
    if (this.cargando ||
        nuevaPagina < 1 ||
        nuevaPagina > this.totalPaginas ||
        nuevaPagina === this.pagina) {
      return;
    }

    this.pagina = nuevaPagina;
    this.listarCurriculos();
  }

  cargarOpciones() {
    this.curriculosService.listarOpciones().subscribe({
      next: (datos) => {
        this.opciones = datos;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje ||
          'Error al consultar los grados';
        this.detector.detectChanges();
      }
    });
  }

  cargarCursosDisponibles() {
    this.curriculosService.listarCursosDisponibles().subscribe({
      next: (datos) => {
        this.cursosDisponibles = datos;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje ||
          'Error al consultar los cursos';
        this.detector.detectChanges();
      }
    });
  }

  ciclosDisponibles(): OpcionGradoCurriculo[] {
    const ciclos: OpcionGradoCurriculo[] = [];

    for (const opcion of this.opciones) {
      if (!ciclos.some(c => c.idCiclo === opcion.idCiclo)) {
        ciclos.push(opcion);
      }
    }

    return ciclos.sort((a, b) => b.anio - a.anio);
  }

  gradosDisponibles(): OpcionGradoCurriculo[] {
    return this.opciones.filter(
      opcion => opcion.idCiclo === this.idCiclo
    );
  }

  cambiarCiclo() {
    this.idGrado = 0;
    this.detector.detectChanges();
  }

  crearCurriculo() {
    if (this.guardando) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    if (this.idCiclo <= 0 || this.idGrado <= 0) {
      this.error = 'Selecciona un ciclo y un grado';
      this.detector.detectChanges();
      return;
    }

    const opcion = this.opciones.find(o =>
      o.idCiclo === this.idCiclo &&
      o.idGrado === this.idGrado
    );

    if (!opcion) {
      this.error = 'El grado no esta habilitado para ese ciclo';
      this.detector.detectChanges();
      return;
    }

    const datos: PeticionCurriculo = {
      idCiclo: this.idCiclo,
      idGrado: this.idGrado
    };

    this.guardando = true;
    this.detector.detectChanges();

    this.curriculosService.crear(datos).subscribe({
      next: () => {
        this.guardando = false;
        this.idCiclo = 0;
        this.idGrado = 0;
        this.mensaje = 'Curriculo creado correctamente';
        this.detector.detectChanges();
        this.listarCurriculos();
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje ||
          'No se pudo crear el curriculo';
        this.detector.detectChanges();
      }
    });
  }

  seleccionarCurriculo(curriculo: Curriculo) {
    if (this.guardando) {
      return;
    }

    this.seleccionado = curriculo;
    this.idCurriculo = curriculo.idCurriculo;
    this.idCurso = 0;
    this.paginaCursos = 1;
    this.totalCursos = 0;
    this.cursosAsignados = [];
    this.mensaje = '';
    this.error = '';

    this.cargarCursosAsignados();
  }

  cargarCursosAsignados() {
    if (this.idCurriculo <= 0) {
      return;
    }

    const idActual = this.idCurriculo;
    const solicitudActual = ++this.solicitudCursos;

    this.cargandoCursos = true;
    this.detector.detectChanges();

    this.curriculosService.listarCursos(
      idActual,
      this.paginaCursos,
      this.tamanoCursos
    ).subscribe({
      next: (respuesta) => {
        if (this.idCurriculo !== idActual ||
            solicitudActual !== this.solicitudCursos) {
          return;
        }

        this.cursosAsignados = respuesta.datos;
        this.totalCursos = respuesta.total;
        this.cargandoCursos = false;

        if (this.paginaCursos > this.totalPaginasCursos) {
          this.paginaCursos = this.totalPaginasCursos;
          this.cargarCursosAsignados();
          return;
        }

        this.detector.detectChanges();
      },
      error: (e) => {
        if (this.idCurriculo !== idActual ||
            solicitudActual !== this.solicitudCursos) {
          return;
        }

        this.cargandoCursos = false;
        this.error = e.error?.mensaje ||
          'Error al consultar los cursos asignados';
        this.detector.detectChanges();
      }
    });
  }

  cambiarPaginaCursos(nuevaPagina: number) {
    if (this.cargandoCursos ||
        nuevaPagina < 1 ||
        nuevaPagina > this.totalPaginasCursos ||
        nuevaPagina === this.paginaCursos) {
      return;
    }

    this.paginaCursos = nuevaPagina;
    this.cargarCursosAsignados();
  }

  curriculoSeleccionado(): Curriculo | null {
    return this.seleccionado;
  }

  cursosParaAgregar(): CursoCurriculo[] {
    return this.cursosDisponibles.filter(curso =>
      curso.activo &&
      !this.cursosAsignados.some(
        asignado => asignado.idCurso === curso.idCurso
      )
    );
  }

  agregarCurso() {
    if (this.guardando || this.cargandoCursos) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    if (this.idCurriculo <= 0 || this.idCurso <= 0) {
      this.error = 'Selecciona un curso';
      this.detector.detectChanges();
      return;
    }

    const idCurriculoActual = this.idCurriculo;

    this.guardando = true;
    this.detector.detectChanges();

    this.curriculosService.agregarCurso(
      idCurriculoActual, this.idCurso
    ).subscribe({
      next: () => {
        this.guardando = false;
        this.idCurso = 0;
        this.mensaje = 'Curso agregado correctamente';
        this.detector.detectChanges();

        if (this.idCurriculo === idCurriculoActual) {
          this.cargarCursosAsignados();
        }
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje ||
          'No se pudo agregar el curso';
        this.detector.detectChanges();
      }
    });
  }

  quitarCurso(curso: CursoCurriculo) {
    if (this.guardando || this.cargandoCursos) {
      return;
    }

    if (!confirm('¿Quitar ' + curso.nombre + ' de este curriculo?')) {
      return;
    }

    const idCurriculoActual = this.idCurriculo;

    this.mensaje = '';
    this.error = '';
    this.guardando = true;
    this.detector.detectChanges();

    this.curriculosService.quitarCurso(
      idCurriculoActual, curso.idCurso
    ).subscribe({
      next: () => {
        this.guardando = false;
        this.mensaje = 'Curso retirado correctamente';
        this.detector.detectChanges();

        if (this.idCurriculo === idCurriculoActual) {
          this.cargarCursosAsignados();
        }
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje ||
          'No se pudo quitar el curso';
        this.detector.detectChanges();
      }
    });
  }
}
