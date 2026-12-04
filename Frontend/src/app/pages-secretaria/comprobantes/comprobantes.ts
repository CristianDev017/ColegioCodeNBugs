import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Comprobantes } from '../../services/comprobantes';
import { Comprobante } from '../../models/comprobante';

@Component({
  selector: 'app-comprobantes',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './comprobantes.html'
})
export class ComprobantesPagina implements OnInit {

  pagos: Comprobante[] = [];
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

  comprobante: Comprobante | null = null;

  mensaje = '';
  error = '';
  cargando = false;
  guardando = false;

  constructor(
    private comprobantesService: Comprobantes,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.listar();
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.comprobantesService.listar(this.buscar.trim(), this.pagina, this.tamano).subscribe({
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

  detalle(pago: Comprobante): string {
    if (pago.concepto === 'MENSUALIDAD' && pago.mes) {
      return 'Mensualidad - ' + this.meses[pago.mes - 1];
    }

    if (pago.concepto === 'ACTIVIDAD') {
      return 'Actividad - ' + pago.actividad;
    }

    return 'Inscripción';
  }

  fechaHora(fecha: string | null): string {
    return (fecha || '').substring(0, 16);
  }

  generar(pago: Comprobante) {
    if (this.guardando) {
      return;
    }

    this.mensaje = '';
    this.error = '';
    this.guardando = true;
    this.detector.detectChanges();

    this.comprobantesService.generar(pago.idPago).subscribe({
      next: (respuesta) => {
        this.guardando = false;
        this.mensaje = 'Comprobante generado: ' + respuesta.numero;
        this.detector.detectChanges();
        this.listar();
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje || 'No se pudo generar el comprobante';
        this.detector.detectChanges();
      }
    });
  }

  ver(pago: Comprobante) {
    this.mensaje = '';
    this.error = '';

    this.comprobantesService.buscarPorPago(pago.idPago).subscribe({
      next: (respuesta) => {
        this.comprobante = respuesta;
        this.detector.detectChanges();
        window.scrollTo({ top: 0, behavior: 'smooth' });
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudo cargar el comprobante';
        this.detector.detectChanges();
      }
    });
  }

  cerrar() {
    this.comprobante = null;
    this.detector.detectChanges();
  }

  // Abre otra ventana solo con el comprobante para imprimirlo
  imprimir() {
    const c = this.comprobante;

    if (!c) {
      return;
    }

    const ventana = window.open('', '_blank', 'width=700,height=600');

    if (!ventana) {
      this.error = 'El navegador bloqueó la ventana de impresión';
      this.detector.detectChanges();
      return;
    }

    ventana.document.write(
      '<html><head><title>Comprobante ' + this.limpiarHtml(c.numero) + '</title></head>' +
      '<body style="font-family: Arial, sans-serif; padding: 30px">' +
      '<h2>Comprobante de pago</h2>' +
      '<p><b>No.:</b> ' + this.limpiarHtml(c.numero) + '</p>' +
      '<p><b>Fecha de emisión:</b> ' + this.fechaHora(c.fechaEmision) + '</p>' +
      '<hr>' +
      '<p><b>Carné:</b> ' + this.limpiarHtml(c.carnet) + '</p>' +
      '<p><b>Estudiante:</b> ' + this.limpiarHtml(c.estudiante) + '</p>' +
      '<p><b>Ciclo escolar:</b> ' + c.anio + '</p>' +
      '<p><b>Concepto:</b> ' + this.limpiarHtml(this.detalle(c)) + '</p>' +
      '<p><b>Fecha de pago:</b> ' + c.fechaPago + '</p>' +
      '<h3>Monto: Q' + Number(c.monto).toFixed(2) + '</h3>' +
      '</body></html>'
    );

    ventana.document.close();
    ventana.focus();
    ventana.print();
  }

  limpiarHtml(texto: string | null): string {
    return (texto || '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;');
  }
}