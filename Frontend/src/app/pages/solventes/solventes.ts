import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Reportes } from '../../services/reportes';
import { FilaSolvente, GradoFiltro, SeccionFiltro } from '../../models/reporte';

@Component({
  selector: 'app-solventes',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './solventes.html'
})
export class SolventesPagina implements OnInit {

  filas: FilaSolvente[] = [];
  grados: GradoFiltro[] = [];
  secciones: SeccionFiltro[] = [];

  idGrado = 0;
  idSeccion = 0;

  pagina = 1;
  tamano = 10;
  total = 0;

  error = '';
  cargando = false;
  exportando = false;

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  get seccionesFiltradas(): SeccionFiltro[] {
    if (this.idGrado === 0) {
      return this.secciones;
    }
    return this.secciones.filter((s) => s.idGrado === this.idGrado);
  }

  constructor(
    private reportesService: Reportes,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.cargarFiltros();
    this.listar();
  }

  cargarFiltros() {
    this.reportesService.filtrosSolventes().subscribe({
      next: (respuesta) => {
        this.grados = respuesta.grados;
        this.secciones = respuesta.secciones;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar los filtros';
        this.detector.detectChanges();
      }
    });
  }

  listar() {
    this.cargando = true;
    this.error = '';
    this.detector.detectChanges();

    this.reportesService.solventes(
      this.idGrado, this.idSeccion, this.pagina, this.tamano
    ).subscribe({
      next: (respuesta) => {
        this.filas = respuesta.datos;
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
    this.idGrado = 0;
    this.idSeccion = 0;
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

    this.reportesService.solventesPdf(this.idGrado, this.idSeccion).subscribe({
      next: (archivo) => {
        const url = window.URL.createObjectURL(archivo);
        const enlace = document.createElement('a');

        enlace.href = url;
        enlace.download = 'solventes_morosos.pdf';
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