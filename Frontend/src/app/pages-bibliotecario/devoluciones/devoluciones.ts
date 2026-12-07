import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Prestamos } from '../../services/prestamos';
import { Prestamo, Multa } from '../../models/prestamo';

@Component({
  selector: 'app-devoluciones',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './devoluciones.html'
})
export class DevolucionesPagina implements OnInit {

  prestamos: Prestamo[] = [];
  multas: Multa[] = [];

  pagina = 1;
  tamano = 10;
  total = 0;

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  mensaje = '';
  error = '';
  cargando = false;
  devolviendo = 0;
  pagando = 0;

  diasPrestamo = 0;
  multaPorDia = 0;
  guardandoConfig = false;

  constructor(
    private prestamosService: Prestamos,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.cargarConfiguracion();
    this.listar();
    this.listarMultas();
  }

  cargarConfiguracion() {
    this.prestamosService.obtenerConfiguracion().subscribe({
      next: (respuesta) => {
        this.diasPrestamo = respuesta.diasPrestamo;
        this.multaPorDia = respuesta.multaPorDia;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudo cargar la configuración';
        this.detector.detectChanges();
      }
    });
  }

  guardarConfiguracion() {
    if (this.guardandoConfig) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    if (!this.diasPrestamo || this.diasPrestamo < 1 || this.multaPorDia === null ||
        this.multaPorDia < 0) {
      this.error = 'Ingresa los días de préstamo y la multa por día';
      this.detector.detectChanges();
      return;
    }

    this.guardandoConfig = true;
    this.detector.detectChanges();

    this.prestamosService.guardarConfiguracion({
      diasPrestamo: this.diasPrestamo,
      multaPorDia: this.multaPorDia
    }).subscribe({
      next: (respuesta) => {
        this.guardandoConfig = false;
        this.mensaje = respuesta.mensaje;
        this.listar();
        this.detector.detectChanges();
      },
      error: (e) => {
        this.guardandoConfig = false;
        this.error = e.error?.mensaje || 'No se pudo guardar la configuración';
        this.detector.detectChanges();
      }
    });
  }

  listarMultas() {
    this.prestamosService.listarMultasPendientes().subscribe({
      next: (respuesta) => {
        this.multas = respuesta;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar las multas';
        this.detector.detectChanges();
      }
    });
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.prestamosService.listar('', this.pagina, this.tamano, 'ACTIVO').subscribe({
      next: (respuesta) => {
        this.prestamos = respuesta.datos;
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
        this.error = e.error?.mensaje || 'No se pudieron cargar los préstamos';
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

  devolver(prestamo: Prestamo) {
    if (this.devolviendo !== 0) {
      return;
    }

    if (!confirm('¿Registrar la devolución de ' + prestamo.libro + '?')) {
      return;
    }

    this.mensaje = '';
    this.error = '';
    this.devolviendo = prestamo.idPrestamo;
    this.detector.detectChanges();

    this.prestamosService.devolver(prestamo.idPrestamo).subscribe({
      next: (respuesta) => {
        this.devolviendo = 0;
        this.mensaje = respuesta.mensaje;
        this.listar();
        this.listarMultas();
      },
      error: (e) => {
        this.devolviendo = 0;
        this.error = e.error?.mensaje || 'No se pudo registrar la devolución';
        this.detector.detectChanges();
      }
    });
  }

  pagarMulta(multa: Multa) {
    if (this.pagando !== 0) {
      return;
    }

    if (!confirm('¿Registrar el pago de Q' + multa.monto + ' de ' + multa.prestatario + '?')) {
      return;
    }

    this.mensaje = '';
    this.error = '';
    this.pagando = multa.idMulta;
    this.detector.detectChanges();

    this.prestamosService.pagarMulta(multa.idMulta).subscribe({
      next: (respuesta) => {
        this.pagando = 0;
        this.mensaje = respuesta.mensaje;
        this.listarMultas();
      },
      error: (e) => {
        this.pagando = 0;
        this.error = e.error?.mensaje || 'No se pudo registrar el pago';
        this.detector.detectChanges();
      }
    });
  }
}