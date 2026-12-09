import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Mora } from '../../services/mora';
import { Prestamo } from '../../models/prestamo';

@Component({
  selector: 'app-mora',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './mora.html'
})
export class MoraPagina implements OnInit {

  filas: Prestamo[] = [];
  totalRecargos = 0;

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
    private moraService: Mora,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.listar();
  }

  listar() {
    this.cargando = true;
    this.error = '';
    this.detector.detectChanges();

    this.moraService.listar(this.pagina, this.tamano).subscribe({
      next: (respuesta) => {
        this.filas = respuesta.datos;
        this.total = respuesta.total;
        this.totalRecargos = respuesta.totalRecargos;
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

    this.moraService.pdf().subscribe({
      next: (archivo) => {
        const url = window.URL.createObjectURL(archivo);
        const enlace = document.createElement('a');

        enlace.href = url;
        enlace.download = 'prestamos_en_mora.pdf';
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
