import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Pagos } from '../../services/pagos';
import { OpcionActividad, OpcionInscripcionPago, Pago } from '../../models/pago';

@Component({
  selector: 'app-pagos',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './pagos.html'
})
export class PagosPagina implements OnInit {

  pagos: Pago[] = [];
  inscripciones: OpcionInscripcionPago[] = [];
  actividades: OpcionActividad[] = [];
  pagina = 1;
  tamano = 10;
  total = 0;
  buscar = '';

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  meses = [
    'Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio',
    'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre'
  ];

  idInscripcion = 0;
  concepto = '';
  mes = 0;
  idActividad = 0;

  mensaje = '';
  error = '';
  cargando = false;
  guardando = false;

  constructor(
    private pagosService: Pagos,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.cargarInscripciones();
    this.cargarActividades();
    this.listar();
  }

  cargarInscripciones() {
    this.pagosService.listarInscripciones().subscribe({
      next: (respuesta) => {
        this.inscripciones = respuesta;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar las inscripciones';
        this.detector.detectChanges();
      }
    });
  }

  cargarActividades() {
    this.pagosService.listarActividades().subscribe({
      next: (respuesta) => {
        this.actividades = respuesta;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar las actividades';
        this.detector.detectChanges();
      }
    });
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.pagosService.listar(this.buscar.trim(), this.pagina, this.tamano).subscribe({
      next: (respuesta) => {
        this.pagos = respuesta.datos;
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
        this.error = e.error?.mensaje || 'No se pudieron cargar los pagos';
        this.cargando = false;
        this.detector.detectChanges();
      }
    });
  }

  buscarPagos() {
    this.pagina = 1;
    this.listar();
  }

  limpiarBusqueda() {
    this.buscar = '';
    this.buscarPagos();
  }

  cambiarPagina(nuevaPagina: number) {
    if (this.cargando || nuevaPagina < 1 || nuevaPagina > this.totalPaginas ||
        nuevaPagina === this.pagina) {
      return;
    }
    this.pagina = nuevaPagina;
    this.listar();
  }

  // Al cambiar el concepto se limpian el mes y la actividad
  cambioConcepto() {
    this.mes = 0;
    this.idActividad = 0;
  }

  detalle(pago: Pago): string {
    if (pago.concepto === 'MENSUALIDAD' && pago.mes) {
      return 'Mensualidad - ' + this.meses[pago.mes - 1];
    }

    if (pago.concepto === 'ACTIVIDAD') {
      return 'Actividad - ' + pago.actividad;
    }

    return 'Inscripción';
  }

  registrar() {
    if (this.guardando) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    if (!this.idInscripcion) {
      this.error = 'Selecciona el estudiante';
      this.detector.detectChanges();
      return;
    }

    if (!this.concepto) {
      this.error = 'Selecciona el concepto del pago';
      this.detector.detectChanges();
      return;
    }

    if (this.concepto === 'MENSUALIDAD' && !this.mes) {
      this.error = 'Selecciona el mes';
      this.detector.detectChanges();
      return;
    }

    if (this.concepto === 'ACTIVIDAD' && !this.idActividad) {
      this.error = 'Selecciona la actividad';
      this.detector.detectChanges();
      return;
    }

    this.guardando = true;
    this.detector.detectChanges();

    this.pagosService.registrar({
      idInscripcion: this.idInscripcion,
      concepto: this.concepto,
      mes: this.concepto === 'MENSUALIDAD' ? this.mes : null,
      idActividad: this.concepto === 'ACTIVIDAD' ? this.idActividad : null
    }).subscribe({
      next: (respuesta) => {
        this.guardando = false;
        this.limpiar();
        this.mensaje = 'Pago registrado correctamente. Monto: Q' +
          Number(respuesta.monto).toFixed(2);
        this.detector.detectChanges();
        this.pagina = 1;
        this.listar();
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje || 'No se pudo registrar el pago';
        this.detector.detectChanges();
      }
    });
  }

  limpiar() {
    this.idInscripcion = 0;
    this.concepto = '';
    this.mes = 0;
    this.idActividad = 0;

    this.detector.detectChanges();
  }
}