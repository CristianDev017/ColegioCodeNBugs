import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Reportes } from '../../services/reportes';
import { EstudianteFiltro, FilaPago, ResumenPagos } from '../../models/reporte';

@Component({
  selector: 'app-historial-pagos',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './historial-pagos.html'
})
export class HistorialPagosPagina implements OnInit {

  filas: FilaPago[] = [];
  estudiantes: EstudianteFiltro[] = [];
  resumen: ResumenPagos | null = null;

  idEstudiante = 0;
  desde = '';
  hasta = '';
  concepto = '';

  pagina = 1;
  tamano = 10;
  total = 0;

  error = '';
  cargando = false;
  exportando = false;

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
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
    this.reportesService.filtrosPagos().subscribe({
      next: (respuesta) => {
        this.estudiantes = respuesta.estudiantes;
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

    this.reportesService.pagos(
      this.idEstudiante, this.desde, this.hasta, this.concepto, this.pagina, this.tamano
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

  consultar() {
    if (this.desde && this.hasta && this.desde > this.hasta) {
      this.error = 'La fecha inicial no puede ser mayor que la fecha final';
      this.detector.detectChanges();
      return;
    }

    this.pagina = 1;
    this.listar();
  }

  limpiar() {
    this.idEstudiante = 0;
    this.desde = '';
    this.hasta = '';
    this.concepto = '';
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

    if (this.desde && this.hasta && this.desde > this.hasta) {
      this.error = 'La fecha inicial no puede ser mayor que la fecha final';
      this.detector.detectChanges();
      return;
    }

    this.error = '';
    this.exportando = true;
    this.detector.detectChanges();

    this.reportesService.pagosPdf(
      this.idEstudiante, this.desde, this.hasta, this.concepto
    ).subscribe({
      next: (archivo) => {
        const url = window.URL.createObjectURL(archivo);
        const enlace = document.createElement('a');

        enlace.href = url;
        enlace.download = 'historial_pagos.pdf';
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