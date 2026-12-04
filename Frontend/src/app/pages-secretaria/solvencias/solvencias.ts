import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Solvencias } from '../../services/solvencias';
import { EstadoCuenta, Solvencia } from '../../models/solvencia';

@Component({
  selector: 'app-solvencias',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './solvencias.html'
})
export class SolvenciasPagina implements OnInit {

  cuentas: EstadoCuenta[] = [];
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

  cuenta: EstadoCuenta | null = null;
  solvencia: Solvencia | null = null;

  mensaje = '';
  error = '';
  cargando = false;
  guardando = false;

  constructor(
    private solvenciasService: Solvencias,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.listar();
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.solvenciasService.listar(this.buscar.trim(), this.pagina, this.tamano).subscribe({
      next: (respuesta) => {
        this.cuentas = respuesta.datos;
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
        this.error = e.error?.mensaje || 'No se pudieron cargar los estados de cuenta';
        this.cargando = false;
        this.detector.detectChanges();
      }
    });
  }

  buscarCuentas() {
    this.pagina = 1;
    this.listar();
  }

  limpiarBusqueda() {
    this.buscar = '';
    this.buscarCuentas();
  }

  cambiarPagina(nuevaPagina: number) {
    if (this.cargando || nuevaPagina < 1 || nuevaPagina > this.totalPaginas ||
        nuevaPagina === this.pagina) {
      return;
    }
    this.pagina = nuevaPagina;
    this.listar();
  }

  estado(cuenta: EstadoCuenta): string {
    if (cuenta.sinTarifa) {
      return 'Sin tarifa';
    }
    return cuenta.solvente ? 'Solvente' : 'Moroso';
  }

  nombreMes(mes: number): string {
    return this.meses[mes - 1];
  }

  fechaHora(fecha: string | null): string {
    return (fecha || '').substring(0, 16);
  }

  verCuenta(cuenta: EstadoCuenta) {
    this.mensaje = '';
    this.error = '';
    this.solvencia = null;
    this.cuenta = cuenta;
    this.detector.detectChanges();
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  cerrarCuenta() {
    this.cuenta = null;
    this.detector.detectChanges();
  }

  verSolvencia(cuenta: EstadoCuenta) {
    if (!cuenta.idSolvencia) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    this.solvenciasService.buscarConstancia(cuenta.idSolvencia).subscribe({
      next: (respuesta) => {
        this.cuenta = null;
        this.solvencia = respuesta;
        this.detector.detectChanges();
        window.scrollTo({ top: 0, behavior: 'smooth' });
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudo cargar la solvencia';
        this.detector.detectChanges();
      }
    });
  }

  generar(cuenta: EstadoCuenta) {
    if (this.guardando) {
      return;
    }

    this.mensaje = '';
    this.error = '';
    this.guardando = true;
    this.detector.detectChanges();

    this.solvenciasService.generar(cuenta.idInscripcion).subscribe({
      next: (respuesta) => {
        this.guardando = false;
        this.cuenta = null;
        this.solvencia = respuesta.solvencia;
        this.mensaje = respuesta.mensaje;
        this.detector.detectChanges();
        window.scrollTo({ top: 0, behavior: 'smooth' });
        this.listar();
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje || 'No se pudo generar la solvencia';
        this.detector.detectChanges();
        // Si hubo un cambio en los pagos se refresca la tabla
        this.listar();
      }
    });
  }

  cerrarSolvencia() {
    this.solvencia = null;
    this.mensaje = '';
    this.detector.detectChanges();
  }

  // Abre otra ventana solo con la constancia para imprimirla
  imprimir() {
    const s = this.solvencia;

    if (!s) {
      return;
    }

    const ventana = window.open('', '_blank', 'width=700,height=600');

    if (!ventana) {
      this.error = 'El navegador bloqueó la ventana de impresión';
      this.detector.detectChanges();
      return;
    }

    ventana.document.write(
      '<html><head><title>Solvencia ' + s.idSolvencia + '</title></head>' +
      '<body style="font-family: Arial, sans-serif; padding: 30px">' +
      '<h2>Constancia de solvencia</h2>' +
      '<p><b>No.:</b> ' + s.idSolvencia + '</p>' +
      '<p><b>Fecha de emisión:</b> ' + this.fechaHora(s.fechaEmision) + '</p>' +
      '<hr>' +
      '<p>Se hace constar que el estudiante <b>' + this.limpiarHtml(s.estudiante) + '</b>, ' +
      'con carné <b>' + this.limpiarHtml(s.carnet) + '</b>, ' +
      'inscrito en ' + this.limpiarHtml(s.grado) + ' sección ' + this.limpiarHtml(s.seccion) +
      ' del ciclo escolar ' + s.anio + ', se encuentra solvente con el colegio.</p>' +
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