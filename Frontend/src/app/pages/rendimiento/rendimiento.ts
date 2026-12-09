import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Rendimiento } from '../../services/rendimiento';
import {
  FilaRendimiento, FiltrosRendimiento, ResumenRendimiento
} from '../../models/rendimiento';

@Component({
  selector: 'app-rendimiento',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './rendimiento.html'
})
export class RendimientoPagina implements OnInit {

  filas: FilaRendimiento[] = [];
  resumen: ResumenRendimiento | null = null;
  filtros: FiltrosRendimiento = { ciclos: [], grados: [], secciones: [], cursos: [] };

  idCiclo = 0;
  idGrado = 0;
  idSeccion = 0;
  idCurso = 0;

  pagina = 1;
  tamano = 10;
  total = 0;

  error = '';
  cargando = false;
  exportando = false;

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  // Las secciones se limitan al grado y ciclo elegidos
  get seccionesFiltradas() {
    return this.filtros.secciones.filter(s =>
      (this.idGrado === 0 || s.idGrado === this.idGrado) &&
      (this.idCiclo === 0 || s.anio === this.anioCiclo)
    );
  }

  get anioCiclo(): number {
    const ciclo = this.filtros.ciclos.find(c => c.idCiclo === this.idCiclo);
    return ciclo ? ciclo.anio : 0;
  }

  constructor(
    private rendimientoService: Rendimiento,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.rendimientoService.filtros().subscribe({
      next: (respuesta) => {
        this.filtros = respuesta;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar los filtros';
        this.detector.detectChanges();
      }
    });

    this.listar();
  }

  listar() {
    this.cargando = true;
    this.error = '';
    this.detector.detectChanges();

    this.rendimientoService.listar(
      this.idCiclo, this.idGrado, this.idSeccion, this.idCurso, this.pagina, this.tamano
    ).subscribe({
      next: (respuesta) => {
        this.filas = respuesta.datos;
        this.total = respuesta.total;
        this.resumen = respuesta.resumen;
        this.cargando = false;

        if (this.pagina > this.totalPaginas) {
          this.pagina = this.totalPaginas;
          this.listar();
          return;
        }
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudo cargar el reporte';
        this.cargando = false;
        this.detector.detectChanges();
      }
    });
  }

  cambiarGrado() {
    this.idSeccion = 0;
  }

  consultar() {
    this.pagina = 1;
    this.listar();
  }

  limpiar() {
    this.idCiclo = 0;
    this.idGrado = 0;
    this.idSeccion = 0;
    this.idCurso = 0;
    this.consultar();
  }

  cambiarTamano() {
    this.pagina = 1;
    this.listar();
  }

  cambiarPagina(nuevaPagina: number) {
    if (this.cargando || nuevaPagina < 1 || nuevaPagina > this.totalPaginas ||
        nuevaPagina === this.pagina) {
      return;
    }
    this.pagina = nuevaPagina;
    this.listar();
  }

  exportarPdf() {
    if (this.exportando) {
      return;
    }

    this.error = '';
    this.exportando = true;
    this.detector.detectChanges();

    this.rendimientoService.pdf(
      this.idCiclo, this.idGrado, this.idSeccion, this.idCurso
    ).subscribe({
      next: (archivo) => {
        const url = window.URL.createObjectURL(archivo);
        const enlace = document.createElement('a');

        enlace.href = url;
        enlace.download = 'rendimiento_academico.pdf';
        enlace.click();
        window.URL.revokeObjectURL(url);

        this.exportando = false;
        this.detector.detectChanges();
      },
      error: () => {
        this.error = 'No se pudo generar el PDF';
        this.exportando = false;
        this.detector.detectChanges();
      }
    });
  }
}
